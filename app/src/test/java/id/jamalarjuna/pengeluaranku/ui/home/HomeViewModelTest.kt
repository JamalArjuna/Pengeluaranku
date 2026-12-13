package id.jamalarjuna.pengeluaranku.ui.home

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import id.jamalarjuna.pengeluaranku.data.local.CatatinDatabase
import id.jamalarjuna.pengeluaranku.data.repository.TransactionRepositoryImpl
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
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
