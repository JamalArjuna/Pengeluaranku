package id.jamalarjuna.pengeluaranku.data.repository

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import id.jamalarjuna.pengeluaranku.data.local.CatatinDatabase
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TransactionRepositoryImplTest {

    private lateinit var database: CatatinDatabase
    private lateinit var repository: TransactionRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<CatatinDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        repository = TransactionRepositoryImpl(database.transactionDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndObserveConfirmed_ordersNewestFirstWithinRange() = runBlocking {
        val monthStart = 1_000_000L
        val monthEnd = 2_000_000L

        val olderId = repository.insert(
            Transaction(
                amount = 15_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                merchant = "Warung A",
                category = "Makan",
                occurredAt = 1_100_000L,
            ),
        )
        val newerId = repository.insert(
            Transaction(
                amount = 30_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                merchant = "Warung B",
                category = "Makan",
                occurredAt = 1_500_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 50_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                occurredAt = monthEnd, // exclusive upper bound
            ),
        )

        val fetched = repository.getById(olderId)
        assertNotNull(fetched)
        assertEquals("Warung A", fetched?.merchant)

        val list = repository.observeConfirmedInRange(monthStart, monthEnd).first()
        assertEquals(listOf(newerId, olderId), list.map { it.id })
    }

    @Test
    fun update_modifiesTransactionAndClearsRawTextWhenConfirmed() = runBlocking {
        val id = repository.insert(
            Transaction(
                amount = null,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.PENDING,
                source = TransactionSource.NOTIFICATION,
                merchant = "Toko Awal",
                category = "Lainnya",
                occurredAt = 1_200_000L,
                sourcePackage = "com.example.bank",
                fingerprint = "fp-update",
                rawText = "Pembayaran Rp45.000 di Toko Awal",
            ),
        )
        val savedPending = repository.getById(id)!!
        assertEquals("Pembayaran Rp45.000 di Toko Awal", savedPending.rawText)

        repository.update(
            savedPending.copy(
                amount = 45_000L,
                status = TransactionStatus.CONFIRMED,
                merchant = "Toko Diubah",
                category = "Belanja",
            ),
        )

        val updated = repository.getById(id)!!
        assertEquals(45_000L, updated.amount)
        assertEquals(TransactionStatus.CONFIRMED, updated.status)
        assertEquals("Toko Diubah", updated.merchant)
        assertEquals("Belanja", updated.category)
        assertNull(updated.rawText)
    }

    @Test
    fun confirmedTransaction_rejectsNullZeroOrNegativeAmount() {
        assertThrows(IllegalArgumentException::class.java) {
            Transaction(
                amount = null,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                occurredAt = 1_000L,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            Transaction(
                amount = 0L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                occurredAt = 1_000L,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            Transaction(
                amount = -100L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.PENDING,
                source = TransactionSource.NOTIFICATION,
                occurredAt = 1_000L,
            )
        }
    }

    @Test
    fun delete_removesManualAndOcrPermanently_andDiscardsNotification() = runBlocking {
        val manualId = repository.insert(
            Transaction(
                amount = 20_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                occurredAt = 1_100_000L,
            ),
        )
        val ocrId = repository.insert(
            Transaction(
                amount = 35_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.OCR,
                occurredAt = 1_200_000L,
            ),
        )
        val notifId = repository.insert(
            Transaction(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.PENDING,
                source = TransactionSource.NOTIFICATION,
                occurredAt = 1_300_000L,
                sourcePackage = "com.example.wallet",
                fingerprint = "fp-discard",
                rawText = "Bayar Rp25.000",
            ),
        )

        repository.delete(manualId)
        repository.delete(ocrId)
        repository.delete(notifId)

        assertNull(repository.getById(manualId))
        assertNull(repository.getById(ocrId))

        val discarded = repository.getById(notifId)!!
        assertEquals(TransactionStatus.DISCARDED, discarded.status)
        assertNull(discarded.rawText)
        assertTrue(repository.observePending().first().isEmpty())
        assertTrue(repository.observeConfirmedInRange(1_000_000L, 2_000_000L).first().isEmpty())
    }

    @Test
    fun monthlySummary_ignoresTransferPendingDiscardedAndOutOfRange() = runBlocking {
        val monthStart = 1_000_000L
        val monthEnd = 2_000_000L

        // Counted: confirmed expenses & income in range
        repository.insert(
            Transaction(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                category = "Makan",
                occurredAt = 1_100_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 15_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.OCR,
                category = "Makan",
                occurredAt = 1_200_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 12_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.NOTIFICATION,
                category = "Transportasi",
                occurredAt = 1_300_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 500_000L,
                type = TransactionType.INCOME,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                category = "Lainnya",
                occurredAt = 1_400_000L,
            ),
        )

        // Ignored: TRANSFER (confirmed), PENDING, DISCARDED, out-of-range
        repository.insert(
            Transaction(
                amount = 200_000L,
                type = TransactionType.TRANSFER,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.NOTIFICATION,
                category = "Lainnya",
                occurredAt = 1_500_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 99_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.PENDING,
                source = TransactionSource.NOTIFICATION,
                category = "Belanja",
                occurredAt = 1_600_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 88_000L,
                type = TransactionType.INCOME,
                status = TransactionStatus.PENDING,
                source = TransactionSource.NOTIFICATION,
                occurredAt = 1_650_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 77_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.DISCARDED,
                source = TransactionSource.NOTIFICATION,
                category = "Hiburan",
                occurredAt = 1_700_000L,
            ),
        )
        repository.insert(
            Transaction(
                amount = 66_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                category = "Tagihan",
                occurredAt = 999_999L, // before monthStart
            ),
        )

        val summary = repository.observeMonthlySummary(monthStart, monthEnd).first()
        assertEquals(52_000L, summary.totalExpense)
        assertEquals(500_000L, summary.totalIncome)
        assertEquals(
            mapOf("Makan" to 40_000L, "Transportasi" to 12_000L),
            summary.expenseByCategory,
        )
    }

    @Test
    fun isRecentRepost_detectsSameFingerprintWithinTwoMinutesIncludingDiscarded() = runBlocking {
        val baseTime = 10_000_000L
        val twoMinutes = TransactionRepository.DEFAULT_REPOST_WINDOW_MILLIS

        val id = repository.insert(
            Transaction(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.PENDING,
                source = TransactionSource.NOTIFICATION,
                occurredAt = baseTime,
                sourcePackage = "com.example.bank",
                fingerprint = "fp-repost-1",
                rawText = "Transaksi Rp25.000",
            ),
        )

        assertTrue(repository.isRecentRepost("fp-repost-1", baseTime + twoMinutes - 1L))
        assertTrue(repository.isRecentRepost("fp-repost-1", baseTime + twoMinutes))
        assertFalse(repository.isRecentRepost("fp-repost-1", baseTime + twoMinutes + 1L))
        assertFalse(repository.isRecentRepost("fp-different", baseTime + 30_000L))

        // After discarding the notification transaction, repost within 2 minutes is still detected.
        repository.delete(id)
        assertTrue(repository.isRecentRepost("fp-repost-1", baseTime + 60_000L))
    }

    @Test
    fun findPotentialDuplicateId_matchesCrossSourceWithinTenMinutes_andIgnoresOutsideOrSameSourceOrDiscarded() = runBlocking {
        val baseTime = 20_000_000L
        val nineMinutes = 9L * 60L * 1000L
        val elevenMinutes = 11L * 60L * 1000L

        val firstId = repository.insert(
            Transaction(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.NOTIFICATION,
                occurredAt = baseTime,
                sourcePackage = "sintetis.sumber1",
            ),
        )

        // Different source, same amount & type, 9 minutes apart -> matched
        assertEquals(
            firstId,
            repository.findPotentialDuplicateId(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                excludeSourcePackage = "sintetis.sumber2",
                occurredAtMillis = baseTime + nineMinutes,
            ),
        )

        // Different source, 11 minutes apart -> not matched
        assertNull(
            repository.findPotentialDuplicateId(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                excludeSourcePackage = "sintetis.sumber2",
                occurredAtMillis = baseTime + elevenMinutes,
            ),
        )

        // Same source, 5 minutes apart -> not matched
        assertNull(
            repository.findPotentialDuplicateId(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                excludeSourcePackage = "sintetis.sumber1",
                occurredAtMillis = baseTime + 5L * 60L * 1000L,
            ),
        )

        // Manual transaction (sourcePackage == null) + notification 5 minutes apart -> matched
        val manualId = repository.insert(
            Transaction(
                amount = 40_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                occurredAt = baseTime,
                sourcePackage = null,
            ),
        )
        assertEquals(
            manualId,
            repository.findPotentialDuplicateId(
                amount = 40_000L,
                type = TransactionType.EXPENSE,
                excludeSourcePackage = "sintetis.sumber2",
                occurredAtMillis = baseTime + 5L * 60L * 1000L,
            ),
        )

        // DISCARDED transaction must not be treated as a duplicate
        repository.delete(firstId)
        assertNull(
            repository.findPotentialDuplicateId(
                amount = 25_000L,
                type = TransactionType.EXPENSE,
                excludeSourcePackage = "sintetis.sumber2",
                occurredAtMillis = baseTime + nineMinutes,
            ),
        )
    }
}
