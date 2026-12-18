package id.jamalarjuna.pengeluaranku.domain.parser

import id.jamalarjuna.pengeluaranku.domain.model.OcrTextElement
import id.jamalarjuna.pengeluaranku.domain.model.ParsedReceipt
import java.time.LocalDate

class ReceiptParser {

    fun parseElements(elements: List<OcrTextElement>): ParsedReceipt =
        parseLines(ReceiptLineBuilder.buildLines(elements))

    fun parseLines(lines: List<String>): ParsedReceipt {
        val cleanLines = lines.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanLines.isEmpty()) {
            return ParsedReceipt(totalAmount = null, date = null, merchant = null)
        }
        return ParsedReceipt(
            totalAmount = extractTotal(cleanLines),
            date = extractDate(cleanLines),
            merchant = extractMerchant(cleanLines),
        )
    }

    private fun extractTotal(lines: List<String>): Long? {
        var tier1Amount: Long? = null
        var tier2Amount: Long? = null

        for (i in lines.indices) {
            val line = lines[i]
            if (EXCLUDED_TOTAL_LINE_REGEX.containsMatchIn(line)) continue

            val isTier1 = TIER1_TOTAL_LABEL_REGEX.containsMatchIn(line)
            val isTier2 = !isTier1 && isTier2TotalLine(line)
            if (!isTier1 && !isTier2) continue

            val sameLineAmount = extractLineAmount(line)
            val nextLine = lines.getOrNull(i + 1)
            val amount = sameLineAmount ?: nextLine
                ?.takeIf { !EXCLUDED_TOTAL_LINE_REGEX.containsMatchIn(it) && !isTier2TotalLine(it) && !TIER1_TOTAL_LABEL_REGEX.containsMatchIn(it) }
                ?.let { extractLineAmount(it) }
                ?: continue

            if (isTier1) {
                tier1Amount = amount
            } else {
                tier2Amount = amount
            }
        }

        return tier1Amount ?: tier2Amount
    }

    private fun isTier2TotalLine(line: String): Boolean {
        if (TIER2_TOTAL_REGEX.containsMatchIn(line)) return true
        return JUMLAH_REGEX.containsMatchIn(line) && !JUMLAH_EXCLUDED_REGEX.containsMatchIn(line)
    }

    private fun extractLineAmount(line: String): Long? {
        val currencyMatch = CURRENCY_AMOUNT_REGEX.findAll(line)
            .mapNotNull { parseMatchedInteger(it.groupValues[1]) }
            .lastOrNull()
        if (currencyMatch != null) return currencyMatch

        return BARE_AMOUNT_REGEX.findAll(line)
            .mapNotNull { parseMatchedInteger(it.groupValues[1]) }
            .lastOrNull()
    }

    private fun parseMatchedInteger(rawInteger: String): Long? {
        val digits = rawInteger.filter { it.isDigit() }
        val value = digits.toLongOrNull() ?: return null
        return value.takeIf { it > 0L }
    }

    private fun extractDate(lines: List<String>): LocalDate? {
        for (line in lines) {
            ISO_DATE_REGEX.find(line)?.let { match ->
                val year = match.groupValues[1].toIntOrNull()
                val month = match.groupValues[2].toIntOrNull()
                val day = match.groupValues[3].toIntOrNull()
                buildValidDate(year, month, day)?.let { return it }
            }

            DMY_NUMERIC_DATE_REGEX.find(line)?.let { match ->
                val day = match.groupValues[1].toIntOrNull()
                val month = match.groupValues[2].toIntOrNull()
                val rawYear = match.groupValues[3].toIntOrNull()
                val year = when {
                    rawYear == null -> null
                    rawYear < 100 -> 2000 + rawYear
                    else -> rawYear
                }
                buildValidDate(year, month, day)?.let { return it }
            }

            DMY_TEXT_DATE_REGEX.find(line)?.let { match ->
                val day = match.groupValues[1].toIntOrNull()
                val month = MONTH_NAMES[match.groupValues[2].lowercase()]
                val rawYear = match.groupValues[3].toIntOrNull()
                val year = when {
                    rawYear == null -> null
                    rawYear < 100 -> 2000 + rawYear
                    else -> rawYear
                }
                buildValidDate(year, month, day)?.let { return it }
            }
        }
        return null
    }

    private fun buildValidDate(year: Int?, month: Int?, day: Int?): LocalDate? {
        if (year == null || month == null || day == null) return null
        if (year !in 2000..2099) return null
        return runCatching { LocalDate.of(year, month, day) }.getOrNull()
    }

    private fun extractMerchant(lines: List<String>): String? {
        for (line in lines.take(MAX_MERCHANT_SCAN_LINES)) {
            if (line.length !in 2..MAX_MERCHANT_LENGTH) continue
            val letters = line.count { it.isLetter() }
            val digits = line.count { it.isDigit() }
            if (letters < 2 || digits > letters) continue
            if (MERCHANT_NOISE_REGEX.containsMatchIn(line)) continue
            if (EXCLUDED_TOTAL_LINE_REGEX.containsMatchIn(line) ||
                TIER1_TOTAL_LABEL_REGEX.containsMatchIn(line) ||
                TIER2_TOTAL_REGEX.containsMatchIn(line) ||
                JUMLAH_REGEX.containsMatchIn(line)
            ) {
                continue
            }
            if (ISO_DATE_REGEX.containsMatchIn(line) ||
                DMY_NUMERIC_DATE_REGEX.containsMatchIn(line) ||
                DMY_TEXT_DATE_REGEX.containsMatchIn(line)
            ) {
                continue
            }
            return line
        }
        return null
    }

    private companion object {
        const val MAX_MERCHANT_SCAN_LINES = 5
        const val MAX_MERCHANT_LENGTH = 60

        val CURRENCY_AMOUNT_REGEX = Regex(
            pattern = """(?i)\b(?:rp\.?|idr)(?:\s+|(?=\d))(\d{1,3}(?:\. ?\d{3})+|\d{1,3}(?:, ?\d{3})+|\d+)(?:([.,])(\d{1,2}))?(?!\d|[.,]\d|[a-zA-Z])""",
        )

        val BARE_AMOUNT_REGEX = Regex(
            pattern = """(?i)(?<![\d.,/-])(?<!\d:)(\d{1,3}(?:\. ?\d{3})+|\d{1,3}(?:, ?\d{3})+|\d{3,})(?:([.,])(\d{1,2}))?(?![\d.,/%:-]|[a-zA-Z]|\s*(?:x\b|pcs\b|qty\b|item\b|%))""",
        )

        val EXCLUDED_TOTAL_LINE_REGEX = Regex(
            pattern = """(?i)\b(?:sub\s*[-]?\s*total|tunai|cash|uang\s+tunai|dibayar\s+tunai|bayar\s+tunai|kembali(?:an)?|change|diskon|disc|potongan|hemat|voucher|poin|point|ppn|pajak|tax|service|ongkir|pembulatan|total\s+(?:item|qty|pcs|barang|produk|hemat|diskon|potongan|ppn|pajak))\b""",
        )

        val TIER1_TOTAL_LABEL_REGEX = Regex(
            pattern = """(?i)\b(?:grand\s+total|total\s+(?:bayar|pembayaran|tagihan|belanja|harga|transaksi|akhir|nett?)|net\s+total|amount\s+due|total\s+due|jumlah\s+bayar|harus\s+dibayar)\b""",
        )

        val TIER2_TOTAL_REGEX = Regex(
            pattern = """(?i)\btotal\b""",
        )

        val JUMLAH_REGEX = Regex(
            pattern = """(?i)\bjumlah\b""",
        )

        val JUMLAH_EXCLUDED_REGEX = Regex(
            pattern = """(?i)\bjumlah\s+(?:item|qty|pcs|barang|produk)\b""",
        )

        val ISO_DATE_REGEX = Regex(
            pattern = """\b(20\d{2})[/-] ?(\d{1,2})[/-] ?(\d{1,2})\b""",
        )

        val DMY_NUMERIC_DATE_REGEX = Regex(
            pattern = """\b(\d{1,2})[./-] ?(\d{1,2})[./-] ?(\d{2,4})\b""",
        )

        val DMY_TEXT_DATE_REGEX = Regex(
            pattern = """(?i)\b(\d{1,2})\s+([a-z]{3,10})\s+(\d{2,4})\b""",
        )

        val MERCHANT_NOISE_REGEX = Regex(
            pattern = """(?i)\b(?:jl\.?|jalan|gg\.?|gang|rt\s*\d|rw\s*\d|telp|tlp|hp|fax|npwp|struk|receipt|invoice|nota|kasir|cashier|terima\s+kasih|thank\s+you|selamat|cabang|branch|kec\.|kab\.|http|www)\b|^[=\-*_#\s]+$""",
        )

        val MONTH_NAMES = mapOf(
            "jan" to 1, "januari" to 1, "january" to 1,
            "feb" to 2, "februari" to 2, "february" to 2,
            "mar" to 3, "maret" to 3, "march" to 3,
            "apr" to 4, "april" to 4,
            "mei" to 5, "may" to 5,
            "jun" to 6, "juni" to 6, "june" to 6,
            "jul" to 7, "juli" to 7, "july" to 7,
            "agu" to 8, "agt" to 8, "agustus" to 8, "aug" to 8, "august" to 8,
            "sep" to 9, "sept" to 9, "september" to 9,
            "okt" to 10, "oktober" to 10, "oct" to 10, "october" to 10,
            "nov" to 11, "nop" to 11, "november" to 11,
            "des" to 12, "desember" to 12, "dec" to 12, "december" to 12,
        )
    }
}
