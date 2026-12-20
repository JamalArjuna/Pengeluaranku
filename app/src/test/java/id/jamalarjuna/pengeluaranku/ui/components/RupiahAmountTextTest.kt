package id.jamalarjuna.pengeluaranku.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class RupiahAmountTextTest {
    @Test
    fun formatDisplayRupiah_formatsIndonesianThousandsWithoutDecimals() {
        assertEquals("Rp 0", formatDisplayRupiah(0L))
        assertEquals("Rp 28.000", formatDisplayRupiah(28_000L))
        assertEquals("Rp 2.845.000", formatDisplayRupiah(2_845_000L))
        assertEquals("-Rp 68.500", formatDisplayRupiah(-68_500L))
    }

    @Test
    fun formatDisplayRupiah_appliesSignModesCorrectly() {
        assertEquals("-Rp 28.000", formatDisplayRupiah(28_000L, RupiahSignMode.ExpenseNegative))
        assertEquals("Rp 0", formatDisplayRupiah(0L, RupiahSignMode.ExpenseNegative))
        assertEquals("+Rp 8.500.000", formatDisplayRupiah(8_500_000L, RupiahSignMode.IncomePositive))
        assertEquals("Rp 0", formatDisplayRupiah(0L, RupiahSignMode.IncomePositive))
        assertEquals("+Rp 5.655.000", formatDisplayRupiah(5_655_000L, RupiahSignMode.Signed))
        assertEquals("-Rp 150.000", formatDisplayRupiah(-150_000L, RupiahSignMode.Signed))
        assertEquals("Rp 0", formatDisplayRupiah(0L, RupiahSignMode.Signed))
    }
}
