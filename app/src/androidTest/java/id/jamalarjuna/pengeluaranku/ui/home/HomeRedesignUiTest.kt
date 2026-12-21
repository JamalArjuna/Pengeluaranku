package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionCategories
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HomeRedesignUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_showsEmptyStateAndActions() {
        var ocrClicked = false
        var manualClicked = false
        val emptyState = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            content = HomeContentState.Ready(
                summary = MonthlySummary(0L, 0L, emptyMap()),
                categoryExpenses = emptyList(),
                groups = emptyList(),
            ),
        )

        composeRule.setContent {
            AppTheme(darkTheme = false) {
                HomeScreen(
                    uiState = emptyState,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onAddClick = { manualClicked = true },
                    onTransactionClick = {},
                    onRetry = {},
                    onPickReceiptClick = { ocrClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Rp 0").assertIsDisplayed()
        composeRule.onNodeWithText("Belum ada transaksi bulan ini").assertIsDisplayed()
        composeRule.onNodeWithText("Pilih foto struk (OCR)").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Tambah transaksi manual").assertIsDisplayed().performClick()
        assertTrue(ocrClicked)
        assertTrue(manualClicked)
    }

    @Test
    fun homeScreen_showsLoadingSkeleton() {
        val loadingState = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            content = HomeContentState.Loading,
        )

        composeRule.setContent {
            AppTheme(darkTheme = true) {
                HomeScreen(
                    uiState = loadingState,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onAddClick = {},
                    onTransactionClick = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Memuat transaksi\u2026").assertIsDisplayed()
    }

    @Test
    fun homeScreen_rendersAndScrolls220DummyTransactionsSmoothly() {
        val categories = TransactionCategories.ALL
        val allTransactions = (1..220).map { i ->
            Transaction(
                id = i.toLong(),
                amount = (15_000L + (i * 1_000L)),
                type = TransactionType.EXPENSE,
                status = TransactionStatus.CONFIRMED,
                source = when (i % 3) {
                    0 -> TransactionSource.NOTIFICATION
                    1 -> TransactionSource.OCR
                    else -> TransactionSource.MANUAL
                },
                merchant = "Transaksi Uji #$i",
                category = categories[i % categories.size],
                occurredAt = 1_797_600_000_000L + i * 1_000L,
            )
        }
        val groups = allTransactions.chunked(20).mapIndexed { idx, chunk ->
            val date = LocalDate.of(2026, 12, 20 - idx)
            DayTransactionGroup(
                date = date,
                label = "${date.dayOfMonth} Des 2026",
                items = chunk,
            )
        }
        val state = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            pendingCount = 2,
            content = HomeContentState.Ready(
                summary = MonthlySummary(
                    totalExpense = allTransactions.sumOf { it.amount ?: 0L },
                    totalIncome = 10_000_000L,
                    expenseByCategory = mapOf("Makan" to 500_000L, "Belanja" to 400_000L),
                ),
                categoryExpenses = listOf(
                    CategoryExpenseItem("Makan", 500_000L),
                    CategoryExpenseItem("Belanja", 400_000L),
                ),
                groups = groups,
            ),
        )

        var pendingClicked = false
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                HomeScreen(
                    uiState = state,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onAddClick = {},
                    onTransactionClick = {},
                    onRetry = {},
                    onPendingClick = { pendingClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("220 transaksi").assertIsDisplayed()
        composeRule.onNodeWithText("2 perlu dicek").assertIsDisplayed().performClick()
        assertTrue(pendingClicked)

        // Scroll past 200+ items using stable keys
        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasText("Transaksi Uji #220"))
        composeRule.onNodeWithText("Transaksi Uji #220").assertIsDisplayed()
    }

    @Test
    fun homeScreen_showsErrorCardAndRetryAction_matchingFigmaGap11() {
        var retried = false
        val errorState = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            content = HomeContentState.Error("Gagal memuat transaksi bulan ini."),
        )

        composeRule.setContent {
            AppTheme(darkTheme = true) {
                HomeScreen(
                    uiState = errorState,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onAddClick = {},
                    onTransactionClick = {},
                    onRetry = { retried = true },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Peringatan gagal memuat").assertIsDisplayed()
        composeRule.onNodeWithText("Gagal memuat transaksi bulan ini.").assertIsDisplayed()
        composeRule.onNodeWithText("Data lokal tetap aman di perangkat").assertIsDisplayed()
        composeRule.onNodeWithText("Coba lagi")
            .assertHeightIsAtLeast(48.dp)
            .assertIsDisplayed()
            .performClick()
        assertTrue(retried)
    }

    @Test
    fun homeScreen_showsOcrScanningAndErrorBanners_matchingFigmaGap12And13() {
        var dismissed = false
        val scanningState = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            isScanningReceipt = true,
            ocrError = "Foto struk gagal dibaca. Coba pilih foto lain atau tambah manual.",
            content = HomeContentState.Ready(
                summary = MonthlySummary(28_000L, 0L, mapOf("Makan" to 28_000L)),
                categoryExpenses = listOf(CategoryExpenseItem("Makan", 28_000L)),
                groups = listOf(
                    DayTransactionGroup(
                        date = LocalDate.of(2026, 12, 19),
                        label = "19 Des 2026",
                        items = listOf(
                            Transaction(
                                id = 1L,
                                amount = 28_000L,
                                type = TransactionType.EXPENSE,
                                status = TransactionStatus.CONFIRMED,
                                source = TransactionSource.NOTIFICATION,
                                merchant = "Kopi Kenangan",
                                category = "Makan",
                                occurredAt = 1_797_646_440_000L,
                            ),
                        ),
                    ),
                ),
            ),
        )

        composeRule.setContent {
            AppTheme(darkTheme = false) {
                HomeScreen(
                    uiState = scanningState,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onAddClick = {},
                    onTransactionClick = {},
                    onRetry = {},
                    onDismissOcrError = { dismissed = true },
                )
            }
        }

        composeRule.onNodeWithText("Pilih foto struk (OCR)").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Sedang memindai struk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Membaca struk\u2026").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mengekstrak nominal dan nama toko di perangkat").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Struk tidak terbaca").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Tutup")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertIsDisplayed()
            .performClick()
        assertTrue(dismissed)
    }
}
