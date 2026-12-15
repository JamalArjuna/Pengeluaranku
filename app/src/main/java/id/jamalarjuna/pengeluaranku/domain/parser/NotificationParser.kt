package id.jamalarjuna.pengeluaranku.domain.parser

import id.jamalarjuna.pengeluaranku.domain.model.TransactionType

class NotificationParser(
    private val sourceParsers: List<NotificationSourceParser> = emptyList(),
) {

    fun parse(packageName: String, title: String, body: String): ParsedNotification? {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() && cleanBody.isEmpty()) return null

        val dedicatedParser = sourceParsers.firstOrNull { packageName in it.supportedPackages }
        if (dedicatedParser != null) {
            return dedicatedParser.parse(packageName, cleanTitle, cleanBody)
        }

        return parseGeneric(cleanTitle, cleanBody)
    }

    private fun parseGeneric(title: String, body: String): ParsedNotification? {
        val combined = listOf(title, body)
            .filter { it.isNotEmpty() }
            .joinToString(separator = " ")

        if (isIgnoredNotification(combined)) return null

        val (sourceText, matchedAmount) = RupiahAmountParser.extractTransactionAmount(body)
            ?.let { body to it }
            ?: RupiahAmountParser.extractTransactionAmount(title)?.let { title to it }
            ?: return null

        val type = classifyType(combined) ?: return null
        val merchant = extractMerchant(sourceText.substring(matchedAmount.range.last + 1))

        return ParsedNotification(
            amount = matchedAmount.amount,
            type = type,
            merchant = merchant,
            isFromDedicatedParser = false,
            isUncertain = true,
        )
    }

    private fun isIgnoredNotification(text: String): Boolean =
        OTP_REGEX.containsMatchIn(text) ||
            PROMO_REGEX.containsMatchIn(text) ||
            NON_COMPLETED_REGEX.containsMatchIn(text)

    private fun classifyType(text: String): TransactionType? = when {
        TRANSFER_REGEX.containsMatchIn(text) -> TransactionType.TRANSFER
        INCOME_REGEX.containsMatchIn(text) -> TransactionType.INCOME
        EXPENSE_REGEX.containsMatchIn(text) -> TransactionType.EXPENSE
        else -> null
    }

    private fun extractMerchant(tail: String): String? {
        val raw = MERCHANT_REGEX.find(tail)?.groupValues?.get(1)?.trim() ?: return null
        val cleaned = TRAILING_STATUS_REGEX.replace(raw, "").trim()
        if (cleaned.isEmpty() || cleaned.length > MAX_MERCHANT_LENGTH) return null
        if (cleaned.all { it.isDigit() }) return null
        return cleaned
    }

    private companion object {
        const val MAX_MERCHANT_LENGTH = 60

        val OTP_REGEX = Regex(
            pattern = """(?i)\b(?:otp|kode\s+verifikasi|verification\s+code|kode\s+keamanan|security\s+code|kode\s+rahasia|pin\s+rahasia|one[\s-]time\s+password|passcode|token\s+verifikasi)\b|jangan\s+(?:berikan|bagikan)\s+kode""",
        )

        val PROMO_REGEX = Regex(
            pattern = """(?i)\b(?:diskon|promo|cashback|voucher|kupon|potongan\s+harga|gratis\s+ongkir|hadiah|undian|bonus|penawaran|khusus\s+untuk\s+kamu|cek\s+sekarang|klaim\s+sekarang|beli\s+sekarang|hemat\s+hingga|flash\s+sale|up\s+to)\b|\bs\.d\.(?!\w)""",
        )

        val NON_COMPLETED_REGEX = Regex(
            pattern = """(?i)\b(?:gagal|failed|dibatalkan|cancelled|canceled|ditolak|declined|kadaluarsa|kedaluwarsa|expired|belum\s+dibayar|menunggu\s+pembayaran|pengingat\s+tagihan|akan\s+jatuh\s+tempo)\b""",
        )

        val TRANSFER_REGEX = Regex(
            pattern = """(?i)\b(?:top[\s-]?up|isi\s+saldo|pengisian\s+saldo|pindah\s+dana|antar\s+rekening\s+sendiri|rekening\s+sendiri|self\s+transfer|tarik\s+tunai|setor\s+tunai)\b|\btransfer\b.*\b(?:gopay|ovo|dana|shopeepay|linkaja)\b""",
        )

        val INCOME_REGEX = Regex(
            pattern = """(?i)\b(?:dana\s+masuk|uang\s+masuk|transfer\s+masuk|menerima|diterima|terima\s+dana|masuk\s+ke\s+rekening|dikredit|kredit\s+ke|received|incoming|refund|pengembalian\s+dana|gaji\s+masuk|pencairan)\b""",
        )

        val EXPENSE_REGEX = Regex(
            pattern = """(?i)\b(?:pembayaran|membayar|dibayar|bayar|transaksi|pembelian|belanja|qris|terdebit|didebit|debit|uang\s+keluar|dana\s+keluar|penarikan|paid|payment|purchase|spent|charged|debited|transfer\s+ke|kirim\s+uang|mengirim)\b""",
        )

        val MERCHANT_REGEX = Regex(
            pattern = """(?i)^\s*(?:ke|di|dari|to|at|from)\s+([^\r\n.,;!?]+)""",
        )

        val TRAILING_STATUS_REGEX = Regex(
            pattern = """(?i)\s+(?:telah\s+berhasil|sudah\s+berhasil|berhasil|sukses|telah\s+selesai|selesai|successfully|succeeded)$""",
        )
    }
}
