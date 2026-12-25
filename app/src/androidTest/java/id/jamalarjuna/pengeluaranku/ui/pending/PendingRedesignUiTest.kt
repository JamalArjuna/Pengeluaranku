package id.jamalarjuna.pengeluaranku.ui.pending

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PendingRedesignUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pendingQueue_displaysFigmaCardsRawTextDuplicateWarningAndActions() {
        var confirmedId: Long? = null
        var editedId: Long? = null
        var discardedId: Long? = null

        val items = listOf(
            PendingItemUi(
                transaction = Transaction(
                    id = 11L,
                    amount = 42_500L,
                    type = TransactionType.EXPENSE,
                    status = TransactionStatus.PENDING,
                    source = TransactionSource.NOTIFICATION,
                    merchant = "Kopi Kenangan Kemang",
                    category = "Makan",
                    occurredAt = 1_797_646_440_000L,
                    rawText = "Pembayaran QRIS Rp42.500 di KOPI KENANGAN KEMANG berhasil menggunakan GoPay.",
                ),
                sourceLabel = "GoPay",
                occurredAtLabel = "19 Des 2026, 09:14",
                isPossibleDuplicate = false,
            ),
            PendingItemUi(
                transaction = Transaction(
                    id = 12L,
                    amount = 68_500L,
                    type = TransactionType.EXPENSE,
                    status = TransactionStatus.PENDING,
                    source = TransactionSource.NOTIFICATION,
                    merchant = "Indomaret Kemang",
                    category = "Belanja",
                    occurredAt = 1_797_644_400_000L,
                    rawText = "Transaksi QRIS Rp68.500 ke INDOMARET KEMANG berhasil.",
                    duplicateOfId = 99L,
                ),
                sourceLabel = "BCA mobile",
                occurredAtLabel = "19 Des 2026, 08:40",
                isPossibleDuplicate = true,
            ),
        )

        composeRule.setContent {
            AppTheme(darkTheme = false) {
                PendingQueueScreen(
                    uiState = PendingUiState(content = PendingContentState.Ready(items)),
                    onConfirm = { confirmedId = it.id },
                    onEdit = { editedId = it.id },
                    onDiscard = { discardedId = it.id },
                    onRetry = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Perlu dicek").assertIsDisplayed()
        composeRule.onNodeWithText("Kopi Kenangan Kemang").assertIsDisplayed()
        composeRule.onNodeWithText("-Rp 42.500").assertIsDisplayed()
        composeRule.onNodeWithText("Teks asli (dihapus setelah dikonfirmasi)").assertIsDisplayed()

        composeRule.onAllNodesWithText("Simpan")[0].performClick()
        assertEquals(11L, confirmedId)
        composeRule.onAllNodesWithText("Ubah")[0].performClick()
        assertEquals(11L, editedId)
        composeRule.onAllNodesWithText("Buang")[0].performClick()
        assertEquals(11L, discardedId)

        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Indomaret Kemang"))
        composeRule.onNodeWithText("Indomaret Kemang").assertIsDisplayed()
        composeRule.onNodeWithText("-Rp 68.500").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Mungkin dobel: nominal dan jenis sama dalam 10 menit dari sumber lain.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Teks asli").assertIsDisplayed()
    }

    @Test
    fun pendingQueue_loadingAndErrorStatesRenderInDarkMode() {
        var retryClicked = false

        composeRule.setContent {
            AppTheme(darkTheme = true) {
                PendingQueueScreen(
                    uiState = PendingUiState(
                        content = PendingContentState.Error("Gagal memuat antrean perlu dicek."),
                    ),
                    onConfirm = {},
                    onEdit = {},
                    onDiscard = {},
                    onRetry = { retryClicked = true },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Peringatan gagal memuat").assertIsDisplayed()
        composeRule.onNodeWithText("Gagal memuat antrean perlu dicek.").assertIsDisplayed()
        composeRule.onNodeWithText("Data lokal tetap aman di perangkat").assertIsDisplayed()
        composeRule.onNodeWithText("Coba lagi").assertIsDisplayed().performClick()
        assertTrue(retryClicked)
    }

    @Test
    fun pendingQueue_loadingSkeletonDisplaysLabel() {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                PendingQueueScreen(
                    uiState = PendingUiState(content = PendingContentState.Loading),
                    onConfirm = {},
                    onEdit = {},
                    onDiscard = {},
                    onRetry = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Memuat antrean\u2026").assertIsDisplayed()
    }

    @Test
    fun pendingQueue_nullAmountTransferActionErrorAndBusyDisablesButtons() {
        val transferTx = Transaction(
            id = 55L,
            amount = null,
            type = TransactionType.TRANSFER,
            status = TransactionStatus.PENDING,
            source = TransactionSource.NOTIFICATION,
            merchant = "Top up GoPay",
            occurredAt = 1_797_648_000_000L,
            rawText = "Transfer berhasil ke GoPay.",
        )

        composeRule.setContent {
            AppTheme(darkTheme = true) {
                PendingQueueScreen(
                    uiState = PendingUiState(
                        actionError = "Gagal menyimpan transaksi. Coba lagi.",
                        busyIds = setOf(55L),
                        content = PendingContentState.Ready(
                            items = listOf(
                                PendingItemUi(
                                    transaction = transferTx,
                                    sourceLabel = "Livin' by Mandiri",
                                    occurredAtLabel = "19 Des 2026, 10:00",
                                    isPossibleDuplicate = false,
                                ),
                            ),
                        ),
                    ),
                    onConfirm = {},
                    onEdit = {},
                    onDiscard = {},
                    onRetry = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Peringatan gagal memproses antrean").assertIsDisplayed()
        composeRule.onNodeWithText("Gagal menyimpan transaksi. Coba lagi.").assertIsDisplayed()
        composeRule.onNodeWithText("Nominal kosong").assertIsDisplayed()
        composeRule.onNodeWithText("Pindah dana tidak dihitung ke total keluar atau masuk.").assertIsDisplayed()
        composeRule.onNodeWithText("Simpan").assertDoesNotExist()
        composeRule.onNodeWithText("Ubah").assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithText("Buang").assertIsDisplayed().assertIsNotEnabled()
    }
}
