package id.jamalarjuna.pengeluaranku.ui.format

import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class FormattersTest {

    @Test
    fun formatRupiah_formatsIndonesianThousandsWithoutDecimals() {
        assertEquals("Rp0", formatRupiah(0L))
        assertEquals("Rp500", formatRupiah(500L))
        assertEquals("Rp25.000", formatRupiah(25_000L))
        assertEquals("Rp1.250.000", formatRupiah(1_250_000L))
    }

    @Test
    fun formatSignedRupiah_appliesSignPerTransactionType() {
        assertEquals("-Rp25.000", formatSignedRupiah(25_000L, TransactionType.EXPENSE))
        assertEquals("+Rp500.000", formatSignedRupiah(500_000L, TransactionType.INCOME))
        assertEquals("Rp100.000", formatSignedRupiah(100_000L, TransactionType.TRANSFER))
    }

    @Test
    fun parsePositiveRupiahInput_rejectsBlankZeroAndInvalid_acceptsPositive() {
        assertNull(parsePositiveRupiahInput(""))
        assertNull(parsePositiveRupiahInput("   "))
        assertNull(parsePositiveRupiahInput("0"))
        assertNull(parsePositiveRupiahInput("000"))
        assertNull(parsePositiveRupiahInput("abc"))
        assertEquals(25_000L, parsePositiveRupiahInput("25000"))
        assertEquals(25_000L, parsePositiveRupiahInput("25.000"))
    }

    @Test
    fun formatYearMonthAndLocalDate_usesIndonesianNames() {
        assertEquals("Desember 2026", formatYearMonth(YearMonth.of(2026, 12)))
        assertEquals("13 Des 2026", formatLocalDate(LocalDate.of(2026, 12, 13)))
        val zone = ZoneId.of("Asia/Jakarta")
        val millis = LocalDate.of(2026, 12, 15).atTime(9, 5).atZone(zone).toInstant().toEpochMilli()
        assertEquals("15 Des 2026, 09:05", formatEpochMillisDateTime(millis, zone))
    }

    @Test
    fun monthRangeMillis_spansExactCalendarMonth() {
        val zone = ZoneId.of("Asia/Jakarta")
        val (start, end) = monthRangeMillis(YearMonth.of(2026, 12), zone)
        assertEquals(LocalDate.of(2026, 12, 1), epochMillisToLocalDate(start, zone))
        assertEquals(LocalDate.of(2027, 1, 1), epochMillisToLocalDate(end, zone))
    }
}
