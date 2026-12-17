package id.jamalarjuna.pengeluaranku.domain.usecase

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import id.jamalarjuna.pengeluaranku.data.local.CatatinDatabase
import id.jamalarjuna.pengeluaranku.data.repository.TransactionRepositoryImpl
import id.jamalarjuna.pengeluaranku.domain.model.IncomingNotification
import id.jamalarjuna.pengeluaranku.domain.model.NotificationProcessResult
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.domain.parser.NotificationParser
import id.jamalarjuna.pengeluaranku.domain.parser.NotificationSourceParser
import id.jamalarjuna.pengeluaranku.domain.parser.ParsedNotification
import id.jamalarjuna.pengeluaranku.domain.parser.RupiahAmountParser
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ProcessNotificationUseCase].
 *
 * Synthetic notification inputs are labeled SINTETIS and do not represent real bank formats.
 */
class ProcessNotificationUseCaseTest {

    private lateinit var database: CatatinDatabase
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var sourceRepository: FakeNotificationSourceRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<CatatinDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        transactionRepository = TransactionRepositoryImpl(database.transactionDao())
        sourceRepository = FakeNotificationSourceRepository(
            initialEnabled = setOf(NotificationSourceRepository.DEBUG_SHELL_PACKAGE),
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun unselectedPackage_isIgnoredAndNotSaved() = runBlocking {
        val useCase = ProcessNotificationUseCase(
            sourceRepository = sourceRepository,
            transactionRepository = transactionRepository,
            notificationParser = NotificationParser(),
        )

        val result = useCase(
            IncomingNotification(
                packageName = "sintetis.tidak.dicentang",
                notificationKey = "0|sintetis.tidak.dicentang|1|null|1000",
                title = "Pembayaran berhasil",
                body = "Pembayaran Rp25.000 berhasil",
                occurredAtMillis = 1_797_310_800_000L,
            ),
        )

        assertEquals(NotificationProcessResult.IGNORED_UNSELECTED_SOURCE, result)
        assertEquals(0, transactionRepository.observePending().first().size)
        assertEquals(
            0,
            transactionRepository.observeConfirmedInRange(0L, Long.MAX_VALUE).first().size,
        )
    }

    @Test
    fun selectedShellNotification_savesOnePendingTransactionWithFingerprintAndRawText() = runBlocking {
        val useCase = ProcessNotificationUseCase(
            sourceRepository = sourceRepository,
            transactionRepository = transactionRepository,
            notificationParser = NotificationParser(),
        )
        val timestamp = 1_797_310_800_000L

        val result = useCase(
            IncomingNotification(
                packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                notificationKey = "0|com.android.shell|0|uji1|2000",
                title = "Uji",
                body = "Pembayaran Rp25.000 berhasil",
                occurredAtMillis = timestamp,
            ),
        )

        assertEquals(NotificationProcessResult.SAVED_PENDING, result)
        val pending = transactionRepository.observePending().first()
        assertEquals(1, pending.size)
        val saved = pending.single()
        assertEquals(25_000L, saved.amount)
        assertEquals(TransactionType.EXPENSE, saved.type)
        assertEquals(TransactionStatus.PENDING, saved.status)
        assertEquals(TransactionSource.NOTIFICATION, saved.source)
        assertEquals(NotificationSourceRepository.DEBUG_SHELL_PACKAGE, saved.sourcePackage)
        assertEquals("Uji\nPembayaran Rp25.000 berhasil", saved.rawText)
        assertNotNull(saved.fingerprint)
    }

    @Test
    fun repostWithinTwoMinutes_doesNotInsertSecondRow_afterTwoMinutesInserts() = runBlocking {
        val useCase = ProcessNotificationUseCase(
            sourceRepository = sourceRepository,
            transactionRepository = transactionRepository,
            notificationParser = NotificationParser(),
        )
        val t0 = 1_797_310_800_000L
        val notif = IncomingNotification(
            packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
            notificationKey = "0|com.android.shell|0|uji1|2000",
            title = "Uji",
            body = "Pembayaran Rp25.000 berhasil",
            occurredAtMillis = t0,
        )

        assertEquals(NotificationProcessResult.SAVED_PENDING, useCase(notif))
        assertEquals(
            NotificationProcessResult.IGNORED_REPOST,
            useCase(notif.copy(occurredAtMillis = t0 + 90_000L)),
        )
        assertEquals(1, transactionRepository.observePending().first().size)

        // > 2 minutes later (150s) is treated as a new notification.
        assertEquals(
            NotificationProcessResult.SAVED_PENDING,
            useCase(notif.copy(occurredAtMillis = t0 + 150_000L)),
        )
        assertEquals(2, transactionRepository.observePending().first().size)
    }

    @Test
    fun promoOtpOrBalanceNotification_returnsIgnoredAndInsertsNothing() = runBlocking {
        val useCase = ProcessNotificationUseCase(
            sourceRepository = sourceRepository,
            transactionRepository = transactionRepository,
            notificationParser = NotificationParser(),
        )
        val baseTime = 1_797_310_800_000L

        val promoResult = useCase(
            IncomingNotification(
                packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                notificationKey = "k1",
                title = "Khusus untuk kamu",
                body = "Diskon s.d. Rp50.000 untuk transaksi hari ini",
                occurredAtMillis = baseTime,
            ),
        )
        val otpResult = useCase(
            IncomingNotification(
                packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                notificationKey = "k2",
                title = "Kode OTP",
                body = "Kode OTP 123456. Jangan berikan kode ini.",
                occurredAtMillis = baseTime,
            ),
        )
        val balanceResult = useCase(
            IncomingNotification(
                packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                notificationKey = "k3",
                title = "Info saldo",
                body = "Saldo kamu saat ini Rp1.250.000",
                occurredAtMillis = baseTime,
            ),
        )

        assertEquals(NotificationProcessResult.IGNORED_NOT_TRANSACTION, promoResult)
        assertEquals(NotificationProcessResult.IGNORED_NOT_TRANSACTION, otpResult)
        assertEquals(NotificationProcessResult.IGNORED_NOT_TRANSACTION, balanceResult)
        assertEquals(0, transactionRepository.observePending().first().size)
    }

    @Test
    fun dedicatedParserCompleteResult_savesConfirmedWithoutRawText() = runBlocking {
        // SINTETIS dedicated parser to verify CONFIRMED branch and rawText cleanup.
        val dedicatedPackage = "sintetis.khusus"
        sourceRepository.setPackageEnabled(dedicatedPackage, true)
        val dedicatedParser = object : NotificationSourceParser {
            override val supportedPackages = setOf(dedicatedPackage)
            override fun parse(packageName: String, title: String, body: String): ParsedNotification? {
                val amount = RupiahAmountParser.parseAmount(body) ?: return null
                return ParsedNotification(
                    amount = amount,
                    type = TransactionType.EXPENSE,
                    merchant = "Merchant Khusus",
                    isFromDedicatedParser = true,
                    isUncertain = false,
                )
            }
        }
        val useCase = ProcessNotificationUseCase(
            sourceRepository = sourceRepository,
            transactionRepository = transactionRepository,
            notificationParser = NotificationParser(sourceParsers = listOf(dedicatedParser)),
        )

        val result = useCase(
            IncomingNotification(
                packageName = dedicatedPackage,
                notificationKey = "k-ded",
                title = "Transaksi",
                body = "Debet Rp50.000",
                occurredAtMillis = 1_797_310_800_000L,
            ),
        )

        assertEquals(NotificationProcessResult.SAVED_CONFIRMED, result)
        assertEquals(0, transactionRepository.observePending().first().size)
        val confirmed = transactionRepository.observeConfirmedInRange(0L, Long.MAX_VALUE).first()
        assertEquals(1, confirmed.size)
        assertEquals(50_000L, confirmed.single().amount)
        assertEquals(TransactionStatus.CONFIRMED, confirmed.single().status)
        assertNull(confirmed.single().rawText)
    }

    private class FakeNotificationSourceRepository(
        initialEnabled: Set<String>,
    ) : NotificationSourceRepository {
        private val enabled = MutableStateFlow(initialEnabled)

        override fun observeEnabledPackages(): Flow<Set<String>> = enabled

        override fun isPackageEnabled(packageName: String): Boolean = packageName in enabled.value

        override suspend fun setPackageEnabled(packageName: String, enabled: Boolean) {
            this.enabled.value = this.enabled.value.toMutableSet().apply {
                if (enabled) add(packageName) else remove(packageName)
            }
        }

        override suspend fun getInstalledApps(): List<NotificationSourceApp> = emptyList()
    }
}
