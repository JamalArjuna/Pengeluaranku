package id.jamalarjuna.pengeluaranku.domain.repository

import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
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

    companion object {
        const val DEFAULT_REPOST_WINDOW_MILLIS: Long = 2L * 60L * 1000L
    }
}
