package id.jamalarjuna.pengeluaranku.data.ocr

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import id.jamalarjuna.pengeluaranku.domain.parser.ReceiptParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * On-device ML Kit bundled OCR test using a SINTETIS receipt bitmap.
 */
@RunWith(AndroidJUnit4::class)
class MlKitReceiptOcrInstrumentedTest {

    @Test
    fun recognizeBitmap_runsOfflineWithBundledModel_andExtractsReceiptFields() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val reader = MlKitReceiptOcrReader(
            context = context,
            receiptParser = ReceiptParser(),
        )

        val bitmap = createSyntheticReceiptBitmap()
        try {
            val parsed = reader.recognizeBitmap(bitmap)
            assertEquals(22_000L, parsed.totalAmount)
            assertEquals(LocalDate.of(2026, 12, 18), parsed.date)
            assertEquals("WARUNG CONTOH", parsed.merchant)
        } finally {
            bitmap.recycle()
        }
    }

    private fun createSyntheticReceiptBitmap(): Bitmap {
        val width = 900
        val height = 760
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 36f
            typeface = Typeface.MONOSPACE
        }
        val rightPaint = Paint(leftPaint).apply {
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("WARUNG CONTOH", 60f, 80f, leftPaint)
        canvas.drawText("18/12/2026", 60f, 150f, leftPaint)
        canvas.drawText("Nasi Goreng", 60f, 240f, leftPaint)
        canvas.drawText("20.000", 840f, 240f, rightPaint)
        canvas.drawText("SUBTOTAL", 60f, 330f, leftPaint)
        canvas.drawText("20.000", 840f, 330f, rightPaint)
        canvas.drawText("PPN 10%", 60f, 410f, leftPaint)
        canvas.drawText("2.000", 840f, 410f, rightPaint)
        canvas.drawText("TOTAL BAYAR", 60f, 500f, leftPaint)
        canvas.drawText("Rp 22.000", 840f, 500f, rightPaint)
        canvas.drawText("TUNAI", 60f, 590f, leftPaint)
        canvas.drawText("50.000", 840f, 590f, rightPaint)
        canvas.drawText("KEMBALI", 60f, 680f, leftPaint)
        canvas.drawText("28.000", 840f, 680f, rightPaint)

        return bitmap
    }
}
