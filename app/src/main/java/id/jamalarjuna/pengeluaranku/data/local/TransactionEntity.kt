package id.jamalarjuna.pengeluaranku.data.local

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["occurredAt"]),
        Index(value = ["status", "occurredAt"]),
        Index(value = ["fingerprint", "occurredAt"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val amount: Long?,
    val type: String,
    val status: String,
    val source: String,
    val merchant: String?,
    val category: String,
    val occurredAt: Long,
    val sourcePackage: String?,
    val fingerprint: String?,
    val rawText: String?,
    val duplicateOfId: Long?,
)
