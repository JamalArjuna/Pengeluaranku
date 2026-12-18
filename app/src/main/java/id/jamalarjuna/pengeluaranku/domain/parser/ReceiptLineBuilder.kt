package id.jamalarjuna.pengeluaranku.domain.parser

import id.jamalarjuna.pengeluaranku.domain.model.OcrTextElement
import kotlin.math.abs
import kotlin.math.max

object ReceiptLineBuilder {

    private class RowBucket(first: OcrTextElement) {
        private val items = mutableListOf(first)
        var avgCenterY: Float = first.centerY
            private set
        var avgHeight: Float = first.height.toFloat()
            private set

        fun matches(element: OcrTextElement): Boolean {
            val tolerance = max(avgHeight, element.height.toFloat()) * ROW_TOLERANCE_RATIO
            return abs(element.centerY - avgCenterY) <= tolerance
        }

        fun add(element: OcrTextElement) {
            items += element
            avgCenterY = items.map { it.centerY }.average().toFloat()
            avgHeight = items.map { it.height }.average().toFloat()
        }

        fun toLine(): String = items
            .sortedBy { it.left }
            .joinToString(separator = " ") { it.text.trim() }
            .trim()
    }

    fun buildLines(elements: List<OcrTextElement>): List<String> {
        val cleanElements = elements
            .filter { it.text.isNotBlank() }
            .sortedWith(compareBy<OcrTextElement> { it.centerY }.thenBy { it.left })
        if (cleanElements.isEmpty()) return emptyList()

        val rows = mutableListOf<RowBucket>()
        for (element in cleanElements) {
            val targetRow = rows.lastOrNull { it.matches(element) }
            if (targetRow != null) {
                targetRow.add(element)
            } else {
                rows += RowBucket(element)
            }
        }

        return rows
            .sortedBy { it.avgCenterY }
            .map { it.toLine() }
            .filter { it.isNotEmpty() }
    }

    private const val ROW_TOLERANCE_RATIO = 0.6f
}
