package id.jamalarjuna.pengeluaranku.domain.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RupiahAmountParserTest {

    @Test
    fun parseAmount_handlesRequiredMilestoneFormats() {
        assertEquals(25_000L, RupiahAmountParser.parseAmount("Rp25.000"))
        assertEquals(25_000L, RupiahAmountParser.parseAmount("Rp 25.000,00"))
        assertEquals(25_000L, RupiahAmountParser.parseAmount("IDR 25,000.00"))
        assertEquals(1_250_000L, RupiahAmountParser.parseAmount("Rp1.250.000"))
    }

    @Test
    fun parseAmount_handlesCommonCurrencyVariants() {
        assertEquals(25_000L, RupiahAmountParser.parseAmount("Rp. 25.000"))
        assertEquals(25_000L, RupiahAmountParser.parseAmount("Rp.25.000"))
        assertEquals(25_000L, RupiahAmountParser.parseAmount("rp25000"))
        assertEquals(500L, RupiahAmountParser.parseAmount("Rp 500"))
        assertEquals(1_250_000L, RupiahAmountParser.parseAmount("Rp 1.250.000,00"))
        assertEquals(1_250_000L, RupiahAmountParser.parseAmount("IDR 1,250,000.50"))
        assertEquals(25_000L, RupiahAmountParser.parseAmount("Pembayaran sebesar Rp25.000."))
    }

    @Test
    fun parseAmount_rejectsZeroMissingCurrencyMalformedAndOverflow() {
        assertNull(RupiahAmountParser.parseAmount(""))
        assertNull(RupiahAmountParser.parseAmount("Rp0"))
        assertNull(RupiahAmountParser.parseAmount("Rp 0,00"))
        assertNull(RupiahAmountParser.parseAmount("Kode OTP 123456"))
        assertNull(RupiahAmountParser.parseAmount("corp 25000"))
        assertNull(RupiahAmountParser.parseAmount("Rp 1.2500"))
        assertNull(RupiahAmountParser.parseAmount("Rp 12.345,678"))
        assertNull(RupiahAmountParser.parseAmount("Rp99999999999999999999999"))
    }

    @Test
    fun extractTransactionAmount_skipsRemainingBalanceAndPicksTransactionAmount() {
        val text = "Sisa saldo Rp1.500.000. Pembayaran Rp25.000 berhasil."
        assertEquals(25_000L, RupiahAmountParser.extractTransactionAmount(text)?.amount)

        val onlyBalance = "Saldo kamu saat ini Rp1.250.000"
        assertNull(RupiahAmountParser.extractTransactionAmount(onlyBalance))
    }
}
