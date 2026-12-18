package id.jamalarjuna.pengeluaranku.domain.parser

import id.jamalarjuna.pengeluaranku.domain.model.OcrTextElement
import org.junit.Assert.assertEquals
import org.junit.Test

class ReceiptLineBuilderTest {

    @Test
    fun buildLines_mergesTwoColumnRowsWithSlightVerticalOffset_andSeparatesDistinctRows() {
        val elements = listOf(
            OcrTextElement(text = "Rp 25.000", left = 420, top = 212, right = 600, bottom = 246),
            OcrTextElement(text = "WARUNG CONTOH", left = 100, top = 40, right = 450, bottom = 80),
            OcrTextElement(text = "SUBTOTAL", left = 40, top = 140, right = 220, bottom = 172),
            OcrTextElement(text = "TOTAL", left = 40, top = 205, right = 160, bottom = 240),
            OcrTextElement(text = "25.000", left = 450, top = 142, right = 600, bottom = 174),
            OcrTextElement(text = "TUNAI", left = 40, top = 270, right = 150, bottom = 302),
            OcrTextElement(text = "50.000", left = 450, top = 272, right = 600, bottom = 304),
        )

        val lines = ReceiptLineBuilder.buildLines(elements)

        assertEquals(
            listOf(
                "WARUNG CONTOH",
                "SUBTOTAL 25.000",
                "TOTAL Rp 25.000",
                "TUNAI 50.000",
            ),
            lines,
        )
    }
}
