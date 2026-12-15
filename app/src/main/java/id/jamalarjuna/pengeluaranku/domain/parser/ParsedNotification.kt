package id.jamalarjuna.pengeluaranku.domain.parser

import id.jamalarjuna.pengeluaranku.domain.model.TransactionCategories
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType

data class ParsedNotification(
    val amount: Long,
    val type: TransactionType,
    val merchant: String? = null,
    val category: String = TransactionCategories.DEFAULT,
    val isFromDedicatedParser: Boolean = false,
    val isUncertain: Boolean = false,
) {
    init {
        require(amount > 0L) { "Nominal hasil parse wajib lebih dari 0" }
    }

    // PRD F-13, F-33, section 7: generic or uncertain results always go to Perlu dicek.
    val requiresReview: Boolean
        get() = !isFromDedicatedParser || isUncertain
}

interface NotificationSourceParser {
    val supportedPackages: Set<String>

    fun parse(packageName: String, title: String, body: String): ParsedNotification?
}
