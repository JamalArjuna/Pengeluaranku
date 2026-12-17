package id.jamalarjuna.pengeluaranku.domain.repository

import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeConfirmedInRange(startMillis: Long, endMillisExclusive: Long): Flow<List<Transaction>>

    fun observePending(): Flow<List<Transaction>>

    fun observeMonthlySummary(startMillis: Long, endMillisExclusive: Long): Flow<MonthlySummary>

    suspend fun getById(id: Long): Transaction?

    suspend fun insert(transaction: Transaction): Long

    suspend fun update(transaction: Transaction)

    suspend fun delete(id: Long)

    suspend fun isRecentRepost(
        fingerprint: String,
        occurredAtMillis: Long,
        windowMillis: Long = DEFAULT_REPOST_WINDOW_MILLIS,
    ): Boolean

    suspend fun findPotentialDuplicateId(
        amount: Long,
        type: TransactionType,
        excludeSourcePackage: String?,
        occurredAtMillis: Long,
        windowMillis: Long = DEFAULT_DUPLICATE_WINDOW_MILLIS,
    ): Long?

    companion object {
        const val DEFAULT_REPOST_WINDOW_MILLIS: Long = 2L * 60L * 1000L
        const val DEFAULT_DUPLICATE_WINDOW_MILLIS: Long = 10L * 60L * 1000L
    }
}
