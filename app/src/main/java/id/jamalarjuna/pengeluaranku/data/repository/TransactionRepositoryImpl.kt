package id.jamalarjuna.pengeluaranku.data.repository

import id.jamalarjuna.pengeluaranku.data.local.TransactionDao
import id.jamalarjuna.pengeluaranku.data.local.toDomain
import id.jamalarjuna.pengeluaranku.data.local.toEntity
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao,
) : TransactionRepository {

    override fun observeConfirmedInRange(
        startMillis: Long,
        endMillisExclusive: Long,
    ): Flow<List<Transaction>> =
        dao.observeConfirmedInRange(startMillis, endMillisExclusive)
            .map { entities -> entities.map { it.toDomain() } }

    override fun observePending(): Flow<List<Transaction>> =
        dao.observePending().map { entities -> entities.map { it.toDomain() } }

    override fun observeMonthlySummary(
        startMillis: Long,
        endMillisExclusive: Long,
    ): Flow<MonthlySummary> =
        dao.observeTypeCategoryTotals(startMillis, endMillisExclusive).map { rows ->
            var totalExpense = 0L
            var totalIncome = 0L
            val expenseByCategory = linkedMapOf<String, Long>()
            for (row in rows) {
                when (row.type) {
                    TransactionType.EXPENSE.name -> {
                        totalExpense += row.total
                        expenseByCategory[row.category] = row.total
                    }
                    TransactionType.INCOME.name -> totalIncome += row.total
                }
            }
            MonthlySummary(
                totalExpense = totalExpense,
                totalIncome = totalIncome,
                expenseByCategory = expenseByCategory,
            )
        }

    override suspend fun getById(id: Long): Transaction? =
        dao.getById(id)?.toDomain()

    override suspend fun insert(transaction: Transaction): Long =
        dao.insert(transaction.toEntity())

    override suspend fun update(transaction: Transaction) {
        dao.update(transaction.toEntity())
    }

    override suspend fun delete(id: Long) {
        val existing = dao.getById(id) ?: return
        // PRD section 8: notification transactions become DISCARDED so reposts are still detected.
        if (existing.source == TransactionSource.NOTIFICATION.name) {
            dao.markDiscarded(id)
        } else {
            dao.deleteById(id)
        }
    }

    override suspend fun isRecentRepost(
        fingerprint: String,
        occurredAtMillis: Long,
        windowMillis: Long,
    ): Boolean {
        if (fingerprint.isBlank() || windowMillis < 0L) return false
        return dao.existsByFingerprintInRange(
            fingerprint = fingerprint,
            fromMillis = occurredAtMillis - windowMillis,
            toMillis = occurredAtMillis + windowMillis,
        )
    }

    override suspend fun findPotentialDuplicateId(
        amount: Long,
        type: TransactionType,
        excludeSourcePackage: String?,
        occurredAtMillis: Long,
        windowMillis: Long,
    ): Long? {
        if (amount <= 0L || windowMillis < 0L) return null
        return dao.findPotentialDuplicateId(
            amount = amount,
            type = type.name,
            excludeSourcePackage = excludeSourcePackage,
            occurredAtMillis = occurredAtMillis,
            fromMillis = occurredAtMillis - windowMillis,
            toMillis = occurredAtMillis + windowMillis,
        )
    }
}
