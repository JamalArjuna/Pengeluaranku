package id.jamalarjuna.pengeluaranku.ui.format

import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private val INDONESIAN_MONTHS = arrayOf(
    "Januari",
    "Februari",
    "Maret",
    "April",
    "Mei",
    "Juni",
    "Juli",
    "Agustus",
    "September",
    "Oktober",
    "November",
    "Desember",
)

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

fun formatRupiah(amount: Long): String {
    val negative = amount < 0L
    val digits = kotlin.math.abs(amount).toString()
    val grouped = buildString {
        val len = digits.length
        for (i in digits.indices) {
            append(digits[i])
            val remaining = len - 1 - i
            if (remaining > 0 && remaining % 3 == 0) {
                append('.')
            }
        }
    }
    return if (negative) "-Rp$grouped" else "Rp$grouped"
}

fun formatSignedRupiah(amount: Long, type: TransactionType): String = when (type) {
    TransactionType.EXPENSE -> "-${formatRupiah(amount)}"
    TransactionType.INCOME -> "+${formatRupiah(amount)}"
    TransactionType.TRANSFER -> formatRupiah(amount)
}

fun transactionTypeLabel(type: TransactionType): String = when (type) {
    TransactionType.EXPENSE -> "Pengeluaran"
    TransactionType.INCOME -> "Pemasukan"
    TransactionType.TRANSFER -> "Pindah dana"
}

/**
 * Parses a whole-Rupiah input string (digits only or with dot/comma thousand separators).
 * Returns null if blank, invalid, overflow, or <= 0.
 */
fun parsePositiveRupiahInput(raw: String): Long? {
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return null
    val parsed = digits.toLongOrNull() ?: return null
    return parsed.takeIf { it > 0L }
}

fun formatYearMonth(yearMonth: YearMonth): String =
    "${INDONESIAN_MONTHS[yearMonth.monthValue - 1]} ${yearMonth.year}"

fun formatLocalDate(date: LocalDate): String =
    "${date.dayOfMonth} ${INDONESIAN_MONTHS_SHORT[date.monthValue - 1]} ${date.year}"

fun monthRangeMillis(yearMonth: YearMonth, zoneId: ZoneId): Pair<Long, Long> {
    val start = yearMonth.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    val endExclusive = yearMonth.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    return start to endExclusive
}

fun epochMillisToLocalDate(epochMillis: Long, zoneId: ZoneId): LocalDate =
    Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()

fun localDateToEpochMillis(date: LocalDate, zoneId: ZoneId): Long =
    date.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()

fun formatEpochMillisDateTime(epochMillis: Long, zoneId: ZoneId): String {
    val zdt = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
    val date = formatLocalDate(zdt.toLocalDate())
    val time = "%02d:%02d".format(zdt.hour, zdt.minute)
    return "$date, $time"
}
