package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
}
