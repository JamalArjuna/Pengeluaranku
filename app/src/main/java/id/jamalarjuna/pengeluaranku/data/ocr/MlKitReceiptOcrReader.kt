package id.jamalarjuna.pengeluaranku.data.ocr

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import id.jamalarjuna.pengeluaranku.domain.model.OcrTextElement
import id.jamalarjuna.pengeluaranku.domain.model.ParsedReceipt
import id.jamalarjuna.pengeluaranku.domain.parser.ReceiptParser
import id.jamalarjuna.pengeluaranku.domain.repository.ReceiptOcrReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class MlKitReceiptOcrReader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val receiptParser: ReceiptParser,
) : ReceiptOcrReader {

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    override suspend fun readReceipt(imageUri: String): ParsedReceipt =
        withContext(Dispatchers.IO) {
            // PRD F-23: read directly from the Photo Picker URI without copying or saving the image.
            val image = InputImage.fromFilePath(context, Uri.parse(imageUri))
            recognizeImage(image)
        }

    internal suspend fun recognizeBitmap(bitmap: Bitmap): ParsedReceipt =
        withContext(Dispatchers.IO) {
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizeImage(image)
        }

    private suspend fun recognizeImage(image: InputImage): ParsedReceipt {
        val visionText = awaitText(image)
        val elements = extractElements(visionText)
        return receiptParser.parseElements(elements)
    }

    private fun extractElements(visionText: Text): List<OcrTextElement> {
        val elements = mutableListOf<OcrTextElement>()
        var fallbackTop = 0
        for (block in visionText.textBlocks) {
            for (line in block.lines) {
                val box = line.boundingBox
                if (box != null) {
                    elements += OcrTextElement(
                        text = line.text,
                        left = box.left,
                        top = box.top,
                        right = box.right,
                        bottom = box.bottom,
                    )
                } else {
                    elements += OcrTextElement(
                        text = line.text,
                        left = 0,
                        top = fallbackTop,
                        right = line.text.length * 10,
                        bottom = fallbackTop + 20,
                    )
                    fallbackTop += 30
                }
            }
        }
        return elements
    }

    private suspend fun awaitText(image: InputImage): Text =
        suspendCancellableCoroutine { continuation ->
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    if (continuation.isActive) {
                        continuation.resume(result)
                    }
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(error)
                    }
                }
        }
}
