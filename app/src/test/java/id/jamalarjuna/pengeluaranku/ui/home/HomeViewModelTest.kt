package id.jamalarjuna.pengeluaranku.ui.home

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import id.jamalarjuna.pengeluaranku.data.local.CatatinDatabase
import id.jamalarjuna.pengeluaranku.data.repository.TransactionRepositoryImpl
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.ParsedReceipt
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.domain.repository.ReceiptOcrReader
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.nio.file.Files
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class HomeViewModelTest {

    private lateinit var database: CatatinDatabase
    private lateinit var repository: TransactionRepository
    private lateinit var scope: CoroutineScope
    private val zone = ZoneId.of("Asia/Jakarta")
    private val today = LocalDate.of(2026, 12, 13)
    private val month = YearMonth.of(2026, 12)

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<CatatinDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        repository = TransactionRepositoryImpl(database.transactionDao())
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        scope.cancel()
        database.close()
    }

    @Test
    fun saveTransaction_rejectsEmptyAndZeroAmountWithClearError() = runBlocking {
        val viewModel = createViewModel()
        awaitReady(viewModel)

        viewModel.openAddForm()
        viewModel.saveTransaction()
        assertEquals("Isi nominal lebih dari 0.", viewModel.uiState.value.form?.amountError)

        viewModel.onAmountInputChanged("0")
        viewModel.saveTransaction()
        assertEquals("Isi nominal lebih dari 0.", viewModel.uiState.value.form?.amountError)

        val ready = awaitReady(viewModel)
        assertTrue(ready.groups.isEmpty())
    }

    @Test
    fun crudFlow_insertUpdateAndDeleteUpdatesSummaryAndGroups() = runBlocking {
        val viewModel = createViewModel()
        awaitReady(viewModel)

        // Insert expense
        viewModel.openAddForm()
        viewModel.onAmountInputChanged("25000")
        viewModel.onTypeSelected(TransactionType.EXPENSE)
        viewModel.onCategorySelected("Makan")
        viewModel.onMerchantChanged("Warung Padang")
        viewModel.saveTransaction()

        val afterInsert = awaitReady(viewModel) { it.groups.size == 1 }
        assertNull(viewModel.uiState.value.form)
        assertEquals(25_000L, afterInsert.summary.totalExpense)
        assertEquals(0L, afterInsert.summary.totalIncome)
        assertEquals(listOf(CategoryExpenseItem("Makan", 25_000L)), afterInsert.categoryExpenses)
        val inserted = afterInsert.groups.single().items.single()
        assertEquals("Warung Padang", inserted.merchant)

        // Update expense
        viewModel.openEditForm(inserted)
        viewModel.onAmountInputChanged("40000")
        viewModel.onCategorySelected("Belanja")
        viewModel.onMerchantChanged("Pasar Baru")
        viewModel.saveTransaction()

        val afterUpdate = awaitReady(viewModel) { it.summary.totalExpense == 40_000L }
        assertEquals(listOf(CategoryExpenseItem("Belanja", 40_000L)), afterUpdate.categoryExpenses)
        val updated = afterUpdate.groups.single().items.single()
        assertEquals("Pasar Baru", updated.merchant)

        // Delete with confirmation
        viewModel.openEditForm(updated)
        viewModel.requestDeleteConfirmation()
        assertTrue(viewModel.uiState.value.form?.showDeleteConfirmation == true)
        viewModel.confirmDeleteTransaction()

        val afterDelete = awaitReady(viewModel) { it.groups.isEmpty() }
        assertEquals(0L, afterDelete.summary.totalExpense)
        assertTrue(afterDelete.categoryExpenses.isEmpty())
    }

    @Test
    fun switchMonth_filtersTransactionsBySelectedMonth() = runBlocking {
        val viewModel = createViewModel()
        awaitReady(viewModel)

        viewModel.openAddForm()
        viewModel.onAmountInputChanged("50000")
        viewModel.onDateSelected(LocalDate.of(2026, 12, 10))
        viewModel.saveTransaction()
        awaitReady(viewModel) { it.summary.totalExpense == 50_000L }

        viewModel.selectPreviousMonth()
        assertEquals("November 2026", viewModel.uiState.value.monthLabel)
        val novReady = awaitReady(viewModel) { it.groups.isEmpty() }
        assertEquals(0L, novReady.summary.totalExpense)

        viewModel.selectNextMonth()
        assertEquals("Desember 2026", viewModel.uiState.value.monthLabel)
        val decReady = awaitReady(viewModel) { it.summary.totalExpense == 50_000L }
        assertEquals(1, decReady.groups.size)
    }

    @Test
    fun observeFailure_exposesErrorStateAndRetryRecovers() = runBlocking {
        var shouldFail = true
        val flakyRepo = object : TransactionRepository by repository {
            override fun observeConfirmedInRange(startMillis: Long, endMillisExclusive: Long): Flow<List<Transaction>> =
                if (shouldFail) flow { throw IllegalStateException("DB read error") }
                else repository.observeConfirmedInRange(startMillis, endMillisExclusive)
        }
        val viewModel = HomeViewModel.forTest(flakyRepo, zone, { today }, month, scope)

        val errorState = withTimeout(2_000L) {
            viewModel.uiState.first { it.content is HomeContentState.Error }.content as HomeContentState.Error
        }
        assertNotNull(errorState.message)

        shouldFail = false
        viewModel.retry()
        val recovered = awaitReady(viewModel)
        assertEquals(0L, recovered.summary.totalExpense)
    }

    @Test
    fun summaryCalculation_countsIncomeExcludesTransferAndSortsCategoriesDescending() = runBlocking {
        val viewModel = createViewModel()
        awaitReady(viewModel)

        viewModel.openAddForm()
        viewModel.onAmountInputChanged("15000")
        viewModel.onTypeSelected(TransactionType.EXPENSE)
        viewModel.onCategorySelected("Transportasi")
        viewModel.saveTransaction()

        viewModel.openAddForm()
        viewModel.onAmountInputChanged("80000")
        viewModel.onTypeSelected(TransactionType.EXPENSE)
        viewModel.onCategorySelected("Makan")
        viewModel.saveTransaction()

        viewModel.openAddForm()
        viewModel.onAmountInputChanged("500000")
        viewModel.onTypeSelected(TransactionType.INCOME)
        viewModel.onCategorySelected("Lainnya")
        viewModel.saveTransaction()

        viewModel.openAddForm()
        viewModel.onAmountInputChanged("200000")
        viewModel.onTypeSelected(TransactionType.TRANSFER)
        viewModel.onCategorySelected("Lainnya")
        viewModel.saveTransaction()

        val ready = awaitReady(viewModel) {
            it.groups.sumOf { g -> g.items.size } == 4
        }
        assertEquals(95_000L, ready.summary.totalExpense)
        assertEquals(500_000L, ready.summary.totalIncome)
        assertEquals(
            listOf(
                CategoryExpenseItem("Makan", 80_000L),
                CategoryExpenseItem("Transportasi", 15_000L),
            ),
            ready.categoryExpenses,
        )
    }

    @Test
    fun editDateToDifferentMonth_movesTransactionAndSwitchesSelectedMonth() = runBlocking {
        val viewModel = createViewModel()
        awaitReady(viewModel)

        viewModel.openAddForm()
        viewModel.onAmountInputChanged("30000")
        viewModel.onDateSelected(LocalDate.of(2026, 12, 5))
        viewModel.saveTransaction()
        val inserted = awaitReady(viewModel) { it.groups.size == 1 }.groups.single().items.single()

        viewModel.openEditForm(inserted)
        viewModel.onDateSelected(LocalDate.of(2026, 11, 20))
        viewModel.saveTransaction()

        val switchedState = withTimeout(2_000L) {
            viewModel.uiState.first {
                it.form == null && it.selectedMonth == YearMonth.of(2026, 11)
            }
        }
        assertEquals("November 2026", switchedState.monthLabel)
        val novReady = awaitReady(viewModel) { it.summary.totalExpense == 30_000L }
        assertEquals(1, novReady.groups.size)
    }

    @Test
    fun dismissDeleteConfirmation_keepsTransactionIntact() = runBlocking {
        val viewModel = createViewModel()
        awaitReady(viewModel)

        viewModel.openAddForm()
        viewModel.onAmountInputChanged("12000")
        viewModel.saveTransaction()
        val inserted = awaitReady(viewModel) { it.groups.size == 1 }.groups.single().items.single()

        viewModel.openEditForm(inserted)
        viewModel.requestDeleteConfirmation()
        assertTrue(viewModel.uiState.value.form?.showDeleteConfirmation == true)
        viewModel.dismissDeleteConfirmation()
        assertTrue(viewModel.uiState.value.form?.showDeleteConfirmation == false)
        viewModel.dismissForm()

        val ready = awaitReady(viewModel)
        assertEquals(12_000L, ready.summary.totalExpense)
        assertEquals(1, ready.groups.single().items.size)
    }

    @Test
    fun fileBackedDatabase_persistsTransactionAcrossReopen() = runBlocking {
        val tempDir = Files.createTempDirectory("catatin-m2-persist").toFile()
        val dbFile = tempDir.resolve("catatin.db")
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val firstDb = Room.databaseBuilder<CatatinDatabase>(name = dbFile.absolutePath)
                .setDriver(BundledSQLiteDriver())
                .build()
            try {
                val firstVm = HomeViewModel.forTest(
                    repository = TransactionRepositoryImpl(firstDb.transactionDao()),
                    zoneId = zone,
                    todayProvider = { today },
                    initialMonth = month,
                    scope = firstScope,
                )
                awaitReady(firstVm)
                firstVm.openAddForm()
                firstVm.onAmountInputChanged("75000")
                firstVm.onCategorySelected("Belanja")
                firstVm.onMerchantChanged("Minimarket")
                firstVm.saveTransaction()
                awaitReady(firstVm) { it.summary.totalExpense == 75_000L }
            } finally {
                firstScope.cancel()
                firstDb.close()
            }

            val secondDb = Room.databaseBuilder<CatatinDatabase>(name = dbFile.absolutePath)
                .setDriver(BundledSQLiteDriver())
                .build()
            try {
                val secondVm = HomeViewModel.forTest(
                    repository = TransactionRepositoryImpl(secondDb.transactionDao()),
                    zoneId = zone,
                    todayProvider = { today },
                    initialMonth = month,
                    scope = secondScope,
                )
                val reopened = awaitReady(secondVm) { it.summary.totalExpense == 75_000L }
                val persisted = reopened.groups.single().items.single()
                assertEquals(75_000L, persisted.amount)
                assertEquals("Belanja", persisted.category)
                assertEquals("Minimarket", persisted.merchant)
            } finally {
                secondScope.cancel()
                secondDb.close()
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun receiptOcr_completeResultPrefillsFormAndSavesWithOcrSource() = runBlocking {
        val fakeOcr = object : ReceiptOcrReader {
            override suspend fun readReceipt(imageUri: String): ParsedReceipt = ParsedReceipt(
                totalAmount = 64_500L,
                date = LocalDate.of(2026, 12, 14),
                merchant = "WARUNG CONTOH",
            )
        }
        val viewModel = HomeViewModel.forTest(repository, zone, { today }, month, scope, fakeOcr)
        awaitReady(viewModel)

        viewModel.onReceiptImageSelected("content://sintetis/receipt/1")

        val form = withTimeout(2_000L) {
            viewModel.uiState.first { it.form != null }.form!!
        }
        assertEquals(TransactionSource.OCR, form.source)
        assertEquals("64500", form.amountInput)
        assertEquals("WARUNG CONTOH", form.merchant)
        assertEquals(LocalDate.of(2026, 12, 14), form.date)
        assertNull(form.infoNotice)

        viewModel.saveTransaction()
        val ready = awaitReady(viewModel) { it.summary.totalExpense == 64_500L }
        val saved = ready.groups.single().items.single()
        assertEquals(TransactionSource.OCR, saved.source)
        assertEquals("WARUNG CONTOH", saved.merchant)
    }

    @Test
    fun receiptOcr_unreadableFieldsStayEmptyAndRequireExplicitInput() = runBlocking {
        val fakeOcr = object : ReceiptOcrReader {
            override suspend fun readReceipt(imageUri: String): ParsedReceipt = ParsedReceipt(
                totalAmount = null,
                date = null,
                merchant = null,
            )
        }
        val viewModel = HomeViewModel.forTest(repository, zone, { today }, month, scope, fakeOcr)
        awaitReady(viewModel)

        viewModel.onReceiptImageSelected("content://sintetis/receipt/2")

        val form = withTimeout(2_000L) {
            viewModel.uiState.first { it.form != null }.form!!
        }
        assertEquals("", form.amountInput)
        assertEquals("", form.merchant)
        assertNull(form.date)
        assertEquals("Total tidak terbaca. Isi nominalnya di bawah.", form.infoNotice)

        viewModel.saveTransaction()
        val validatedForm = viewModel.uiState.value.form!!
        assertEquals("Isi nominal lebih dari 0.", validatedForm.amountError)
        assertEquals("Pilih tanggal transaksi.", validatedForm.dateError)

        viewModel.onAmountInputChanged("20000")
        viewModel.onDateSelected(LocalDate.of(2026, 12, 10))
        viewModel.saveTransaction()
        val ready = awaitReady(viewModel) { it.summary.totalExpense == 20_000L }
        assertEquals(TransactionSource.OCR, ready.groups.single().items.single().source)
    }

    @Test
    fun receiptOcr_failureExposesOcrErrorAndDismissClearsIt() = runBlocking {
        val failingOcr = object : ReceiptOcrReader {
            override suspend fun readReceipt(imageUri: String): ParsedReceipt {
                throw IllegalStateException("Cannot decode image")
            }
        }
        val viewModel = HomeViewModel.forTest(repository, zone, { today }, month, scope, failingOcr)
        awaitReady(viewModel)

        viewModel.onReceiptImageSelected("content://sintetis/receipt/bad")

        val errorState = withTimeout(2_000L) {
            viewModel.uiState.first { !it.isScanningReceipt && it.ocrError != null }
        }
        assertNull(errorState.form)
        assertNotNull(errorState.ocrError)

        viewModel.dismissOcrError()
        assertNull(viewModel.uiState.value.ocrError)
    }

    private fun createViewModel(): HomeViewModel =
        HomeViewModel.forTest(repository, zone, { today }, month, scope)

    private suspend fun awaitReady(
        viewModel: HomeViewModel,
        predicate: (HomeContentState.Ready) -> Boolean = { true },
    ): HomeContentState.Ready = withTimeout(2_000L) {
        viewModel.uiState
            .first { state ->
                val content = state.content
                content is HomeContentState.Ready && predicate(content)
            }.content as HomeContentState.Ready
    }
}
