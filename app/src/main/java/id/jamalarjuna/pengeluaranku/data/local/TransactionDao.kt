package id.jamalarjuna.pengeluaranku.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

data class TypeCategoryTotal(
    val type: String,
    val category: String,
    val total: Long,
)

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(entity: TransactionEntity): Long

    @Update
    suspend fun update(entity: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE transactions SET status = 'DISCARDED', rawText = NULL WHERE id = :id")
    suspend fun markDiscarded(id: Long)

    @Query(
        """
        SELECT * FROM transactions
        WHERE status = 'CONFIRMED'
          AND occurredAt >= :startMillis
          AND occurredAt < :endMillisExclusive
        ORDER BY occurredAt DESC, id DESC
        """,
    )
    fun observeConfirmedInRange(
        startMillis: Long,
        endMillisExclusive: Long,
    ): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE status = 'PENDING'
        ORDER BY occurredAt DESC, id DESC
        """,
    )
    fun observePending(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT type, category, SUM(amount) AS total
        FROM transactions
        WHERE status = 'CONFIRMED'
          AND type IN ('EXPENSE', 'INCOME')
          AND amount IS NOT NULL
          AND occurredAt >= :startMillis
          AND occurredAt < :endMillisExclusive
        GROUP BY type, category
        """,
    )
    fun observeTypeCategoryTotals(
        startMillis: Long,
        endMillisExclusive: Long,
    ): Flow<List<TypeCategoryTotal>>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM transactions
            WHERE fingerprint = :fingerprint
              AND occurredAt >= :fromMillis
              AND occurredAt <= :toMillis
        )
        """,
    )
    suspend fun existsByFingerprintInRange(
        fingerprint: String,
        fromMillis: Long,
        toMillis: Long,
    ): Boolean

    @Query(
        """
        SELECT id FROM transactions
        WHERE status IN ('CONFIRMED', 'PENDING')
          AND amount = :amount
          AND type = :type
          AND occurredAt >= :fromMillis
          AND occurredAt <= :toMillis
          AND (:excludeSourcePackage IS NULL OR sourcePackage IS NULL OR sourcePackage != :excludeSourcePackage)
        ORDER BY ABS(occurredAt - :occurredAtMillis) ASC, id DESC
        LIMIT 1
        """,
    )
    suspend fun findPotentialDuplicateId(
        amount: Long,
        type: String,
        excludeSourcePackage: String?,
        occurredAtMillis: Long,
        fromMillis: Long,
        toMillis: Long,
    ): Long?
}
