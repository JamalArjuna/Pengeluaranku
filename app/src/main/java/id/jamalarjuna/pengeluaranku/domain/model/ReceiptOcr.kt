package id.jamalarjuna.pengeluaranku.domain.model

import java.time.LocalDate

data class OcrTextElement(
    val text: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val centerY: Float
        get() = (top + bottom) / 2f

    val height: Int
        get() = (bottom - top).coerceAtLeast(1)
}

data class ParsedReceipt(
    val totalAmount: Long?,
    val date: LocalDate?,
    val merchant: String?,
)
