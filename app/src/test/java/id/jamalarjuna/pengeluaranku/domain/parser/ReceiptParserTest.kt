package id.jamalarjuna.pengeluaranku.domain.parser

import id.jamalarjuna.pengeluaranku.domain.model.OcrTextElement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/**
 * Unit tests for [ReceiptParser].
 *
 * All receipt fixtures below are labeled SINTETIS.
 */
class ReceiptParserTest {

    private val parser = ReceiptParser()

    @Test
    fun sintetis_prefersTotalOverSubtotalTunaiAndKembali() {
        val lines = listOf(
            "WARUNG CONTOH",
            "18/12/2026 10:15",
            "Nasi Goreng 1x 20.000",
            "SUBTOTAL 20.000",
            "PPN 10% 2.000",
            "TOTAL Rp 22.000",
            "TUNAI 50.000",
            "KEMBALI 28.000",
        )

        val parsed = parser.parseLines(lines)
        assertEquals(22_000L, parsed.totalAmount)
        assertEquals(LocalDate.of(2026, 12, 18), parsed.date)
        assertEquals("WARUNG CONTOH", parsed.merchant)
    }

    @Test
    fun sintetis_prefersGrandTotalAndTotalBayarOverSubtotalAndTotalItem() {
        val grandTotalReceipt = listOf(
            "TOKO CONTOH",
            "TOTAL ITEM 3",
            "SUBTOTAL 150.000",
            "DISKON 15.000",
            "GRAND TOTAL Rp 135.000,00",
            "CASH 150.000",
            "CHANGE 15.000",
        )
        assertEquals(135_000L, parser.parseLines(grandTotalReceipt).totalAmount)

        val totalBayarReceipt = listOf(
            "MINIMARKET CONTOH",
            "TOTAL BELANJA 45.000",
            "POTONGAN VOUCHER 5.000",
            "TOTAL BAYAR IDR 40,000.00",
            "TUNAI 50.000",
            "KEMBALIAN 10.000",
        )
        assertEquals(40_000L, parser.parseLines(totalBayarReceipt).totalAmount)
    }

    @Test
    fun sintetis_twoColumnBoundingBoxes_reconstructsAndParsesTotal() {
        val elements = listOf(
            OcrTextElement("KAFE SINTETIS", left = 80, top = 20, right = 360, bottom = 55),
            OcrTextElement("18 Des 2026", left = 80, top = 70, right = 240, bottom = 95),
            OcrTextElement("SUBTOTAL", left = 30, top = 130, right = 180, bottom = 160),
            OcrTextElement("Rp30.000", left = 420, top = 133, right = 580, bottom = 163),
            OcrTextElement("TOTAL BAYAR", left = 30, top = 185, right = 220, bottom = 218),
            OcrTextElement("Rp 33.000", left = 415, top = 189, right = 580, bottom = 222),
            OcrTextElement("TUNAI", left = 30, top = 240, right = 140, bottom = 270),
            OcrTextElement("Rp 50.000", left = 415, top = 242, right = 580, bottom = 272),
            OcrTextElement("KEMBALI", left = 30, top = 290, right = 170, bottom = 320),
            OcrTextElement("Rp 17.000", left = 415, top = 292, right = 580, bottom = 322),
        )

        val parsed = parser.parseElements(elements)
        assertEquals(33_000L, parsed.totalAmount)
        assertEquals(LocalDate.of(2026, 12, 18), parsed.date)
        assertEquals("KAFE SINTETIS", parsed.merchant)
    }

    @Test
    fun sintetis_totalLabelWithAmountOnNextLine_parsesAdjacentAmount() {
        val lines = listOf(
            "APOTEK CONTOH",
            "2026-12-18",
            "GRAND TOTAL",
            "Rp1.250.000",
            "TUNAI",
            "1.300.000",
        )

        val parsed = parser.parseLines(lines)
        assertEquals(1_250_000L, parsed.totalAmount)
        assertEquals(LocalDate.of(2026, 12, 18), parsed.date)
        assertEquals("APOTEK CONTOH", parsed.merchant)
    }

    @Test
    fun sintetis_supportsColonSeparatedAndBareReceiptAmountsAndDates() {
        val lines = listOf(
            "JL. CONTOH NO. 10",
            "WARUNG BARE",
            "TGL: 05-08-26",
            "TOTAL:45.500",
        )

        val parsed = parser.parseLines(lines)
        assertEquals(45_500L, parsed.totalAmount)
        assertEquals(LocalDate.of(2026, 8, 5), parsed.date)
        assertEquals("WARUNG BARE", parsed.merchant)
    }

    @Test
    fun sintetis_unreadableFields_remainNullWithoutGuessing() {
        val onlySubtotalAndInvalidDate = listOf(
            "----",
            "31/02/2026",
            "SUBTOTAL 25.000",
            "TUNAI 50.000",
            "KEMBALI 25.000",
        )

        val parsed = parser.parseLines(onlySubtotalAndInvalidDate)
        assertNull(parsed.totalAmount)
        assertNull(parsed.date)
        assertNull(parsed.merchant)
    }

    @Test
    fun sintetis_dotMatrixSpacesInAmountAndDate_parsesCorrectly() {
        val lines = listOf(
            "PT TOKO SINTETIS",
            "03. 07. 25-19:19",
            "HARGA JUAL : 145, 500",
            "TOTAL : 145, 500",
            "TANGGAL LAIN : 27/10/ 2026 16:03",
        )

        val parsed = parser.parseLines(lines)
        assertEquals(145_500L, parsed.totalAmount)
        assertEquals(LocalDate.of(2025, 7, 3), parsed.date)
        assertEquals("PT TOKO SINTETIS", parsed.merchant)
    }

    @Test
    fun sintetis_garbledAlphanumericAmountOnTotalLine_returnsNullInsteadOfPartialDigits() {
        val lines = listOf(
            "MINIMARKET SINTETIS",
            "18.07.2026 08:49",
            "TOTAL Rp38.0U",
            "TUNAI Rp38.000",
        )

        val parsed = parser.parseLines(lines)
        assertNull(parsed.totalAmount)
        assertEquals(LocalDate.of(2026, 7, 18), parsed.date)
        assertEquals("MINIMARKET SINTETIS", parsed.merchant)
    }
}
