package id.jamalarjuna.pengeluaranku.ui.pending

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import id.jamalarjuna.pengeluaranku.data.local.CatatinDatabase
import id.jamalarjuna.pengeluaranku.data.repository.TransactionRepositoryImpl
import id.jamalarjuna.pengeluaranku.domain.model.IncomingNotification
import id.jamalarjuna.pengeluaranku.domain.model.NotificationProcessResult
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.domain.parser.NotificationParser
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import id.jamalarjuna.pengeluaranku.domain.usecase.ProcessNotificationUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.ZoneId

class PendingViewModelTest {

    private lateinit var database: CatatinDatabase
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var sourceRepository: FakeNotificationSourceRepository
    private lateinit var scope: CoroutineScope
    private val zone = ZoneId.of("Asia/Jakarta")

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<CatatinDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        transactionRepository = TransactionRepositoryImpl(database.transactionDao())
        sourceRepository = FakeNotificationSourceRepository(
            apps = listOf(
                NotificationSourceApp(
                    packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                    label = "Shell (uji debug)",
                    isEnabled = true,
                    isDebugOnly = true,
                ),
            ),
        )
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        scope.cancel()
        database.close()
    }

    @Test
    fun confirm_marksConfirmedClearsRawTextAndMovesToConfirmedList() = runBlocking {
        val insertedId = transactionRepository.insert(
            Transaction(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.PENDING,
                source = TransactionSource.NOTIFICATION,
                merchant = "Warung Contoh",
                occurredAt = 1_797_310_800_000L,
                sourcePackage = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                fingerprint = "fp-confirm-1",
                rawText = "Uji\nPembayaran Rp25.000 ke Warung Contoh",
                duplicateOfId = 99L,
            ),
        )

        val viewModel = PendingViewModel.forTest(transactionRepository, sourceRepository, zone, scope)
        val ready = awaitReady(viewModel) { it.items.size == 1 }
        val item = ready.items.single()
        assertEquals("Shell (uji debug)", item.sourceLabel)
        assertTrue(item.isPossibleDuplicate)
        assertTrue(item.canQuickConfirm)

        viewModel.confirm(item.transaction)

        val afterConfirm = awaitReady(viewModel) { it.items.isEmpty() }
        assertTrue(afterConfirm.items.isEmpty())

        val persisted = transactionRepository.getById(insertedId)
        assertNotNull(persisted)
        assertEquals(TransactionStatus.CONFIRMED, persisted!!.status)
        assertNull(persisted.rawText)
        assertFalse(persisted.id == 0L)
    }

    @Test
    fun discard_marksDiscardedClearsRawTextAndBlocksRepostWithinTwoMinutes() = runBlocking {
        val useCase = ProcessNotificationUseCase(
            sourceRepository = sourceRepository,
            transactionRepository = transactionRepository,
            notificationParser = NotificationParser(),
        )
        val t0 = 1_797_310_800_000L
        val incoming = IncomingNotification(
            packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
            notificationKey = "0|com.android.shell|0|uji_vm_discard|2000",
            title = "Uji",
            body = "Pembayaran Rp30.000 berhasil",
            occurredAtMillis = t0,
        )
        assertEquals(NotificationProcessResult.SAVED_PENDING, useCase(incoming))

        val viewModel = PendingViewModel.forTest(transactionRepository, sourceRepository, zone, scope)
        val ready = awaitReady(viewModel) { it.items.size == 1 }
        val item = ready.items.single()

        viewModel.discard(item.transaction)

        awaitReady(viewModel) { it.items.isEmpty() }
        val discarded = transactionRepository.getById(item.transaction.id)
        assertNotNull(discarded)
        assertEquals(TransactionStatus.DISCARDED, discarded!!.status)
        assertNull(discarded.rawText)

        // Repost within 2 minutes must not reappear.
        assertEquals(
            NotificationProcessResult.IGNORED_REPOST,
            useCase(incoming.copy(occurredAtMillis = t0 + 60_000L)),
        )
        assertEquals(0, transactionRepository.observePending().first().size)
    }

    @Test
    fun observeFailure_exposesErrorStateAndRetryRecovers() = runBlocking {
        var shouldFail = true
        val flakyRepo = object : TransactionRepository by transactionRepository {
            override fun observePending(): Flow<List<Transaction>> =
                if (shouldFail) flow { throw IllegalStateException("DB read error") }
                else transactionRepository.observePending()
        }
        val viewModel = PendingViewModel.forTest(flakyRepo, sourceRepository, zone, scope)

        val error = withTimeout(2_000L) {
            viewModel.uiState.first { it.content is PendingContentState.Error }.content as PendingContentState.Error
        }
        assertTrue(error.message.isNotBlank())

        shouldFail = false
        viewModel.retry()
        val recovered = awaitReady(viewModel)
        assertTrue(recovered.items.isEmpty())
    }

    private suspend fun awaitReady(
        viewModel: PendingViewModel,
        predicate: (PendingContentState.Ready) -> Boolean = { true },
    ): PendingContentState.Ready = withTimeout(2_000L) {
        viewModel.uiState.first { state ->
            val content = state.content
            content is PendingContentState.Ready && predicate(content)
        }.content as PendingContentState.Ready
    }

    private class FakeNotificationSourceRepository(
        private val apps: List<NotificationSourceApp>,
    ) : NotificationSourceRepository {
        private val enabled = MutableStateFlow(apps.filter { it.isEnabled }.map { it.packageName }.toSet())

        override fun observeEnabledPackages(): Flow<Set<String>> = enabled

        override fun isPackageEnabled(packageName: String): Boolean = packageName in enabled.value

        override suspend fun setPackageEnabled(packageName: String, enabled: Boolean) {
            this.enabled.value = this.enabled.value.toMutableSet().apply {
                if (enabled) add(packageName) else remove(packageName)
            }
        }

        override suspend fun getInstalledApps(): List<NotificationSourceApp> = apps
    }
}
