package id.jamalarjuna.pengeluaranku.domain.model

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER,
}

enum class TransactionStatus {
    PENDING,
    CONFIRMED,
    DISCARDED,
}

enum class TransactionSource {
    MANUAL,
    OCR,
    NOTIFICATION,
}

object TransactionCategories {
    const val DEFAULT = "Lainnya"

    val ALL: List<String> = listOf(
        "Makan",
        "Transportasi",
        "Belanja",
        "Tagihan",
        "Hiburan",
        "Kesehatan",
        "Pendidikan",
        DEFAULT,
    )
}

data class Transaction(
    val id: Long = 0L,
    val amount: Long?,
    val type: TransactionType,
    val status: TransactionStatus,
    val source: TransactionSource,
    val merchant: String? = null,
    val category: String = TransactionCategories.DEFAULT,
    val occurredAt: Long,
    val sourcePackage: String? = null,
    val fingerprint: String? = null,
    val rawText: String? = null,
    val duplicateOfId: Long? = null,
) {
    init {
        if (amount != null) {
            require(amount >= 0L) { "Nominal tidak boleh negatif" }
        }
        if (status == TransactionStatus.CONFIRMED) {
            require(amount != null && amount > 0L) {
                "Nominal transaksi terkonfirmasi wajib lebih dari 0"
            }
        }
    }
}
