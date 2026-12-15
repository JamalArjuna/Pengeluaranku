package id.jamalarjuna.pengeluaranku.domain.parser

internal data class MatchedAmount(
    val amount: Long,
    val range: IntRange,
)

object RupiahAmountParser {

    // Matches Rp / Rp. / IDR followed by consistent thousand groups or raw digits, plus optional 1-2 digit decimals.
    private val CURRENCY_AMOUNT_REGEX = Regex(
        pattern = """(?i)\b(?:rp\.?|idr)(?:\s+|(?=\d))(\d{1,3}(?:\.\d{3})+|\d{1,3}(?:,\d{3})+|\d+)(?:([.,])(\d{1,2}))?(?!\d|[.,]\d)""",
    )

    private val BALANCE_PREFIX_REGEX = Regex(
        pattern = """(?i)(?:sisa\s+saldo|saldo\s+(?:(?:kamu|anda|rekening)(?:\s+(?:saat\s+ini|sekarang|akhir|tersedia))?|akhir|saat\s+ini|tersedia|sekarang)|remaining\s+balance|current\s+balance)\s*:?\s*$""",
    )

    fun parseAmount(text: String): Long? = findMatches(text).firstOrNull()?.amount

    internal fun extractTransactionAmount(text: String): MatchedAmount? {
        val matches = findMatches(text)
        if (matches.isEmpty()) return null

        return matches.firstOrNull { match ->
            val prefixStart = (match.range.first - 32).coerceAtLeast(0)
            val prefix = text.substring(prefixStart, match.range.first)
            !BALANCE_PREFIX_REGEX.containsMatchIn(prefix)
        }
    }

    private fun findMatches(text: String): List<MatchedAmount> {
        if (text.isBlank()) return emptyList()
        return CURRENCY_AMOUNT_REGEX.findAll(text).mapNotNull { match ->
            val integerPart = match.groupValues[1].filter { it.isDigit() }
            val value = integerPart.toLongOrNull() ?: return@mapNotNull null
            if (value <= 0L) return@mapNotNull null
            MatchedAmount(amount = value, range = match.range)
        }.toList()
    }
}
