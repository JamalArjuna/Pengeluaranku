package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.components.SourceBadgeType
import id.jamalarjuna.pengeluaranku.ui.components.TransactionRowType
import id.jamalarjuna.pengeluaranku.ui.format.formatYearMonth
import id.jamalarjuna.pengeluaranku.ui.format.transactionTypeLabel
import id.jamalarjuna.pengeluaranku.ui.theme.AppColors
import java.time.LocalDate
import java.time.YearMonth

private val INDONESIAN_MONTHS_SHORT = arrayOf(
    "Jan",
    "Feb",
    "Mar",
    "Apr",
    "Mei",
    "Jun",
    "Jul",
    "Agu",
    "Sep",
    "Okt",
    "Nov",
    "Des",
)

@Immutable
internal data class CategoryVisualToken(
    val code: String,
    val accent: Color,
    val tint: Color,
)

internal fun categoryVisualToken(category: String, colors: AppColors): CategoryVisualToken =
    when (category.trim().lowercase()) {
        "makan" -> CategoryVisualToken("MK", colors.categoryMakan, colors.categoryMakanTint)
        "transportasi" -> CategoryVisualToken("TR", colors.categoryTransportasi, colors.categoryTransportasiTint)
        "belanja" -> CategoryVisualToken("BL", colors.categoryBelanja, colors.categoryBelanjaTint)
        "tagihan" -> CategoryVisualToken("TG", colors.categoryTagihan, colors.categoryTagihanTint)
        "hiburan" -> CategoryVisualToken("HB", colors.categoryHiburan, colors.categoryHiburanTint)
        "kesehatan" -> CategoryVisualToken("KS", colors.categoryKesehatan, colors.categoryKesehatanTint)
        "pendidikan" -> CategoryVisualToken("PD", colors.categoryPendidikan, colors.categoryPendidikanTint)
        else -> CategoryVisualToken("LN", colors.categoryLainnya, colors.categoryLainnyaTint)
    }

internal fun formatShortYearMonth(yearMonth: YearMonth): String =
    "${INDONESIAN_MONTHS_SHORT[yearMonth.monthValue - 1]} ${yearMonth.year}"

internal fun formatFullLocalDate(date: LocalDate): String =
    "${date.dayOfMonth} ${formatYearMonth(YearMonth.from(date))}"

internal fun formatShortDayMonthUpper(date: LocalDate): String =
    "${date.dayOfMonth} ${INDONESIAN_MONTHS_SHORT[date.monthValue - 1].uppercase()}"

internal fun formatDateGroupTitle(
    group: DayTransactionGroup,
    today: LocalDate,
    todayPrefixPattern: (String) -> String,
): String = if (group.date == today) {
    todayPrefixPattern(formatShortDayMonthUpper(group.date))
} else {
    group.label.uppercase()
}

internal fun computeDayExpenseTotal(items: List<Transaction>): Long =
    items.asSequence()
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount ?: 0L }

internal fun mapSourceBadge(source: TransactionSource): SourceBadgeType = when (source) {
    TransactionSource.NOTIFICATION -> SourceBadgeType.Notifikasi
    TransactionSource.OCR -> SourceBadgeType.OCR
    TransactionSource.MANUAL -> SourceBadgeType.Manual
}

internal fun mapRowType(type: TransactionType): TransactionRowType = when (type) {
    TransactionType.EXPENSE -> TransactionRowType.Expense
    TransactionType.INCOME -> TransactionRowType.Income
    TransactionType.TRANSFER -> TransactionRowType.Transfer
}

internal fun formatTransactionMerchant(transaction: Transaction): String =
    transaction.merchant?.takeIf { it.isNotBlank() } ?: transaction.category

internal fun formatTransactionMeta(transaction: Transaction): String = buildString {
    if (!transaction.merchant.isNullOrBlank()) {
        append(transaction.category)
        append(" · ")
    }
    append(transactionTypeLabel(transaction.type))
}
