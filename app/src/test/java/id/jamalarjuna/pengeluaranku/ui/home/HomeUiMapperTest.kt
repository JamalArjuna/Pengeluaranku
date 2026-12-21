package id.jamalarjuna.pengeluaranku.ui.home

import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.components.SourceBadgeType
import id.jamalarjuna.pengeluaranku.ui.theme.LightAppColors
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HomeUiMapperTest {

    @Test
    fun categoryVisualToken_mapsAllEightCategoriesAndFallback() {
        assertEquals("MK", categoryVisualToken("Makan", LightAppColors).code)
        assertEquals("TR", categoryVisualToken("Transportasi", LightAppColors).code)
        assertEquals("BL", categoryVisualToken("Belanja", LightAppColors).code)
        assertEquals("TG", categoryVisualToken("Tagihan", LightAppColors).code)
        assertEquals("HB", categoryVisualToken("Hiburan", LightAppColors).code)
        assertEquals("KS", categoryVisualToken("Kesehatan", LightAppColors).code)
        assertEquals("PD", categoryVisualToken("Pendidikan", LightAppColors).code)
        assertEquals("LN", categoryVisualToken("Lainnya", LightAppColors).code)
        assertEquals("LN", categoryVisualToken("Tidak Dikenal", LightAppColors).code)
    }

    @Test
    fun formatShortYearMonth_andDateHeader_formatIndonesianLabels() {
        assertEquals("Des 2026", formatShortYearMonth(YearMonth.of(2026, 12)))
        val today = LocalDate.of(2026, 12, 19)
        val todayGroup = DayTransactionGroup(today, "19 Des 2026", emptyList())
        val otherGroup = DayTransactionGroup(LocalDate.of(2026, 12, 18), "18 Des 2026", emptyList())

        assertEquals(
            "HARI INI · 19 DES",
            formatDateGroupTitle(todayGroup, today) { "HARI INI · $it" },
        )
        assertEquals(
            "18 DES 2026",
            formatDateGroupTitle(otherGroup, today) { "HARI INI · $it" },
        )
        assertEquals("19 Desember 2026", formatFullLocalDate(LocalDate.of(2026, 12, 19)))
        assertEquals("5 Agustus 2026", formatFullLocalDate(LocalDate.of(2026, 8, 5)))
    }

    @Test
    fun computeDayExpenseTotal_sumsExpensesOnly() {
        val items = listOf(
            Transaction(
                id = 1L,
                amount = 28_000L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.NOTIFICATION,
                merchant = "Kopi Kenangan",
                category = "Makan",
                occurredAt = 1L,
            ),
            Transaction(
                id = 2L,
                amount = 68_500L,
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.OCR,
                merchant = "Indomaret",
                category = "Belanja",
                occurredAt = 2L,
            ),
            Transaction(
                id = 3L,
                amount = 500_000L,
                type = TransactionType.INCOME,
                status = TransactionStatus.CONFIRMED,
                source = TransactionSource.MANUAL,
                merchant = "Bonus",
                category = "Lainnya",
                occurredAt = 3L,
            ),
        )
        assertEquals(96_500L, computeDayExpenseTotal(items))
        assertEquals(SourceBadgeType.Notifikasi, mapSourceBadge(TransactionSource.NOTIFICATION))
        assertEquals(SourceBadgeType.OCR, mapSourceBadge(TransactionSource.OCR))
        assertEquals(SourceBadgeType.Manual, mapSourceBadge(TransactionSource.MANUAL))
    }
}
