package id.jamalarjuna.pengeluaranku.domain.parser

import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Unit tests for [NotificationParser].
 *
 * All synthetic fixtures below are explicitly labeled SINTETIS and do NOT constitute
 * evidence of real bank or e-wallet notification format support.
 */
class NotificationParserTest {

    private val parser = NotificationParser()

    @Test
    fun sintetis_sinOut1_parsesExpenseAndMerchant() {
        val result = parser.parse(
            packageName = "sintetis.contoh",
            title = "Pembayaran berhasil",
            body = "Kamu membayar Rp25.000 ke Warung Contoh",
        )
        assertNotNull(result)
        assertEquals(25_000L, result!!.amount)
        assertEquals(TransactionType.EXPENSE, result.type)
        assertEquals("Warung Contoh", result.merchant)
        assertFalse(result.isFromDedicatedParser)
        assertTrue(result.requiresReview)
    }

    @Test
    fun sintetis_sinOut2_parsesExpenseWithDecimalsAndMerchant() {
        val result = parser.parse(
            packageName = "sintetis.contoh",
            title = "Transaksi kartu",
            body = "Transaksi Rp 1.250.000,00 di TOKO CONTOH telah berhasil",
        )
        assertNotNull(result)
        assertEquals(1_250_000L, result!!.amount)
        assertEquals(TransactionType.EXPENSE, result.type)
        assertEquals("TOKO CONTOH", result.merchant)
        assertTrue(result.requiresReview)
    }

    @Test
    fun sintetis_sinOut3_parsesIdrCommaThousandsAndEnglishPayment() {
        val result = parser.parse(
            packageName = "sintetis.contoh",
            title = "Payment",
            body = "You paid IDR 25,000.00 to CONTOH STORE",
        )
        assertNotNull(result)
        assertEquals(25_000L, result!!.amount)
        assertEquals(TransactionType.EXPENSE, result.type)
        assertEquals("CONTOH STORE", result.merchant)
        assertTrue(result.requiresReview)
    }

    @Test
    fun sintetis_sinIn1_parsesIncomeAndSender() {
        val result = parser.parse(
            packageName = "sintetis.contoh",
            title = "Dana masuk",
            body = "Kamu menerima Rp150.000 dari Budi Contoh",
        )
        assertNotNull(result)
        assertEquals(150_000L, result!!.amount)
        assertEquals(TransactionType.INCOME, result.type)
        assertEquals("Budi Contoh", result.merchant)
        assertTrue(result.requiresReview)
    }

    @Test
    fun sintetis_sinTopup1_parsesTopUpAsTransfer() {
        val result = parser.parse(
            packageName = "sintetis.contoh",
            title = "Top up berhasil",
            body = "Top up saldo Rp100.000 berhasil",
        )
        assertNotNull(result)
        assertEquals(100_000L, result!!.amount)
        assertEquals(TransactionType.TRANSFER, result.type)
        assertNull(result.merchant)
        assertTrue(result.requiresReview)
    }

    @Test
    fun sintetis_ewalletTransfer_parsesAsTransfer() {
        val result = parser.parse(
            packageName = "sintetis.contoh",
            title = "Transfer berhasil",
            body = "Transfer Rp50.000 ke GoPay berhasil",
        )
        assertNotNull(result)
        assertEquals(50_000L, result!!.amount)
        assertEquals(TransactionType.TRANSFER, result.type)
        assertTrue(result.requiresReview)
    }

    @Test
    fun sintetis_negativeCases_promoOtpSaldoAndFailedReturnNull() {
        // SIN-PROMO-1
        assertNull(
            parser.parse(
                packageName = "sintetis.contoh",
                title = "Khusus untuk kamu",
                body = "Diskon s.d. Rp50.000 untuk pembelian pertama. Cek sekarang!",
            ),
        )
        // Promo without the word "diskon", relying on s.d.
        assertNull(
            parser.parse(
                packageName = "sintetis.contoh",
                title = "Info menarik",
                body = "Hemat s.d. Rp50.000 hari ini",
            ),
        )
        // SIN-OTP-1
        assertNull(
            parser.parse(
                packageName = "sintetis.contoh",
                title = "Kode verifikasi",
                body = "Kode OTP 123456. Jangan berikan kode ini ke siapa pun.",
            ),
        )
        // OTP that also mentions a transaction amount must still be ignored
        assertNull(
            parser.parse(
                packageName = "sintetis.contoh",
                title = "Kode OTP",
                body = "Masukkan OTP 654321 untuk pembayaran Rp25.000",
            ),
        )
        // SIN-SALDO-1
        assertNull(
            parser.parse(
                packageName = "sintetis.contoh",
                title = "Info saldo",
                body = "Saldo kamu saat ini Rp1.250.000",
            ),
        )
        // Failed transaction
        assertNull(
            parser.parse(
                packageName = "sintetis.contoh",
                title = "Pembayaran gagal",
                body = "Pembayaran Rp25.000 ke Warung Contoh gagal diproses",
            ),
        )
        // Empty input
        assertNull(parser.parse("sintetis.contoh", "", "   "))
    }

    @Test
    fun sintetis_dedicatedParser_takesPrecedenceAndControlsReviewFlag() {
        val fakeDedicatedParser = object : NotificationSourceParser {
            override val supportedPackages = setOf("sintetis.khusus")
            override fun parse(packageName: String, title: String, body: String): ParsedNotification? {
                if (body.contains("promo", ignoreCase = true)) return null
                val amount = RupiahAmountParser.parseAmount(body) ?: return null
                return ParsedNotification(
                    amount = amount,
                    type = TransactionType.EXPENSE,
                    merchant = "Merchant Khusus",
                    isFromDedicatedParser = true,
                    isUncertain = false,
                )
            }
        }
        val parserWithDedicated = NotificationParser(sourceParsers = listOf(fakeDedicatedParser))

        val parsed = parserWithDedicated.parse(
            packageName = "sintetis.khusus",
            title = "Transaksi",
            body = "Debet Rp75.000",
        )
        assertNotNull(parsed)
        assertEquals(75_000L, parsed!!.amount)
        assertTrue(parsed.isFromDedicatedParser)
        assertFalse(parsed.requiresReview)

        // When dedicated parser returns null, generic parser must not override it.
        assertNull(
            parserWithDedicated.parse(
                packageName = "sintetis.khusus",
                title = "Promo pembayaran",
                body = "Promo pembayaran Rp75.000",
            ),
        )
    }

    @Test
    fun allPopulatedEntriesInNotificationsMarkdown_matchExpectedResults() {
        val sampleFile = listOf(
            File("../products/notifications.md"),
            File("products/notifications.md"),
            File("../samples/notifications.md"),
            File("samples/notifications.md"),
        ).firstOrNull { it.isFile }

        assertNotNull("File contoh notifikasi (products/notifications.md) tidak ditemukan", sampleFile)

        val entries = parseMarkdownFixtures(sampleFile!!.readText())
        val populated = entries.filter { it.pkg.isNotEmpty() && (it.title.isNotEmpty() || it.body.isNotEmpty()) }
        assertTrue("Minimal harus ada contoh notifikasi yang terisi", populated.size >= 8)

        for (entry in populated) {
            val actual = parser.parse(entry.pkg, entry.title, entry.body)
            if (entry.expectedType == "IGNORE") {
                assertNull("Entri ${entry.id} (${entry.status}) seharusnya diabaikan", actual)
            } else {
                assertNotNull("Entri ${entry.id} (${entry.status}) seharusnya ter-parse", actual)
                assertEquals("Jenis tidak cocok untuk ${entry.id}", TransactionType.valueOf(entry.expectedType), actual!!.type)
                assertEquals("Nominal tidak cocok untuk ${entry.id}", entry.expectedAmount, actual.amount)
            }
        }
    }

    private data class MarkdownFixture(
        val id: String,
        val status: String,
        val pkg: String,
        val title: String,
        val body: String,
        val expectedType: String,
        val expectedAmount: Long?,
    )

    private fun parseMarkdownFixtures(markdown: String): List<MarkdownFixture> {
        val fixtures = mutableListOf<MarkdownFixture>()
        val blocks = markdown.split(Regex("(?m)^###\\s+")).drop(1)
        for (block in blocks) {
            val lines = block.lines()
            val id = lines.first().trim()
            if (id.startsWith("<")) continue

            val fields = mutableMapOf<String, String>()
            for (line in lines.drop(1)) {
                val trimmed = line.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("---")) break
                val colon = trimmed.indexOf(':')
                if (colon > 0) {
                    val key = trimmed.substring(0, colon).trim().lowercase()
                    val value = trimmed.substring(colon + 1).trim()
                    fields[key] = value
                }
            }

            val expectation = fields["harapan"] ?: continue
            val expectedType = Regex("""jenis=([A-Z]+)""").find(expectation)?.groupValues?.get(1) ?: continue
            val expectedAmount = Regex("""nominal=(\d+)""").find(expectation)?.groupValues?.get(1)?.toLongOrNull()

            fixtures += MarkdownFixture(
                id = id,
                status = fields["status"].orEmpty(),
                pkg = fields["package"].orEmpty(),
                title = fields["judul"].orEmpty(),
                body = fields["isi"].orEmpty(),
                expectedType = expectedType,
                expectedAmount = expectedAmount,
            )
        }
        return fixtures
    }
}
