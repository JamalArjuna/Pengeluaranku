package id.jamalarjuna.pengeluaranku.ui.pending

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.home.HomeContentState
import id.jamalarjuna.pengeluaranku.ui.home.HomeScreen
import id.jamalarjuna.pengeluaranku.ui.home.HomeUiState
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth

class PendingQueueUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_showsPendingBannerOnlyWhenPendingCountPositive() {
        var pendingClicked = false
        val stateWithPending = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            pendingCount = 3,
            content = HomeContentState.Ready(
                summary = MonthlySummary(0L, 0L, emptyMap()),
                categoryExpenses = emptyList(),
                groups = emptyList(),
            ),
        )

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = true) {
                HomeScreen(
                    uiState = stateWithPending,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onAddClick = {},
                    onTransactionClick = {},
                    onRetry = {},
                    onPendingClick = { pendingClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("3 perlu dicek").assertIsDisplayed().performClick()
        assertTrue(pendingClicked)
    }

    @Test
    fun homeScreen_hidesPendingBannerWhenPendingCountIsZero() {
        val stateWithoutPending = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            pendingCount = 0,
            content = HomeContentState.Ready(
                summary = MonthlySummary(0L, 0L, emptyMap()),
                categoryExpenses = emptyList(),
                groups = emptyList(),
            ),
        )

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = false) {
                HomeScreen(
                    uiState = stateWithoutPending,
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onAddClick = {},
                    onTransactionClick = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("perlu dicek", substring = true).assertDoesNotExist()
    }

    @Test
    fun pendingQueueScreen_isUsableAt200PercentFontScaleAndDarkMode() {
        var confirmClicked = false
        var editClicked = false
        var discardClicked = false
        val sampleTx = Transaction(
            id = 1L,
            amount = 25_000L,
            type = TransactionType.EXPENSE,
            status = TransactionStatus.PENDING,
            source = TransactionSource.NOTIFICATION,
            merchant = "Warung Contoh",
            occurredAt = 1_797_310_800_000L,
            sourcePackage = "com.android.shell",
            rawText = "Uji\nPembayaran Rp25.000 ke Warung Contoh berhasil",
            duplicateOfId = 10L,
        )
        val uiState = PendingUiState(
            content = PendingContentState.Ready(
                items = listOf(
                    PendingItemUi(
                        transaction = sampleTx,
                        sourceLabel = "Shell (uji debug)",
                        occurredAtLabel = "15 Des 2026, 12:00",
                        isPossibleDuplicate = true,
                    ),
                ),
            ),
        )

        composeRule.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = current.density, fontScale = 2.0f),
            ) {
                PengeluarankuTheme(darkTheme = true) {
                    PendingQueueScreen(
                        uiState = uiState,
                        onConfirm = { confirmClicked = true },
                        onEdit = { editClicked = true },
                        onDiscard = { discardClicked = true },
                        onRetry = {},
                        onBack = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Perlu dicek").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Kembali").assertIsDisplayed()
        composeRule.onNodeWithText("Warung Contoh").assertIsDisplayed()
        composeRule.onNodeWithText("-Rp 25.000").assertIsDisplayed()
        composeRule.onNodeWithText("Mungkin dobel", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Teks asli").assertIsDisplayed()

        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Simpan"))
        composeRule.onNodeWithText("Simpan").assertIsDisplayed().performClick()
        assertTrue(confirmClicked)

        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Ubah"))
        composeRule.onNodeWithText("Ubah").assertIsDisplayed().performClick()
        assertTrue(editClicked)

        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Buang"))
        composeRule.onNodeWithText("Buang").assertIsDisplayed().performClick()
        assertTrue(discardClicked)
    }

    @Test
    fun pendingQueueScreen_emptyStateReturnsToHome() {
        var backClicked = false

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = false) {
                PendingQueueScreen(
                    uiState = PendingUiState(content = PendingContentState.Ready(emptyList())),
                    onConfirm = {},
                    onEdit = {},
                    onDiscard = {},
                    onRetry = {},
                    onBack = { backClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Semua transaksi sudah dicek.").assertIsDisplayed()
        composeRule.onNodeWithText("Kembali ke Beranda").assertIsDisplayed().performClick()
        assertTrue(backClicked)
    }
}
