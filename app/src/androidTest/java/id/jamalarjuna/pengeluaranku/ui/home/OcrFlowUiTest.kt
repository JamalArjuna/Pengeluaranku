package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth

class OcrFlowUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_showsReceiptPickerButtonLoadingAndErrorAt200PercentFontAndDarkMode() {
        var pickClicked = false
        var dismissErrorClicked = false
        val uiState = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            isScanningReceipt = false,
            ocrError = "Foto struk gagal dibaca. Coba pilih foto lain atau tambah manual.",
            content = HomeContentState.Ready(
                summary = MonthlySummary(0L, 0L, emptyMap()),
                categoryExpenses = emptyList(),
                groups = emptyList(),
            ),
        )

        composeRule.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = current.density, fontScale = 2.0f),
            ) {
                PengeluarankuTheme(darkTheme = true) {
                    HomeScreen(
                        uiState = uiState,
                        onPreviousMonth = {},
                        onNextMonth = {},
                        onAddClick = {},
                        onTransactionClick = {},
                        onRetry = {},
                        onPickReceiptClick = { pickClicked = true },
                        onDismissOcrError = { dismissErrorClicked = true },
                    )
                }
            }
        }

        composeRule.onNodeWithText("Pilih foto struk (OCR)").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(pickClicked)

        composeRule.onNodeWithText(
            "Foto struk gagal dibaca. Coba pilih foto lain atau tambah manual.",
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Tutup").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(dismissErrorClicked)
    }

    @Test
    fun ocrConfirmationForm_displaysUnreadableNoticeAndMissingDateErrorAt200PercentFont() {
        val form = TransactionFormState(
            source = TransactionSource.OCR,
            amountInput = "",
            amountError = "Isi nominal lebih dari 0.",
            type = TransactionType.EXPENSE,
            merchant = "Warung Contoh",
            date = null,
            dateError = "Pilih tanggal transaksi.",
            infoNotice = "Total tidak terbaca. Isi nominalnya di bawah.",
        )

        composeRule.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = current.density, fontScale = 2.0f),
            ) {
                PengeluarankuTheme(darkTheme = true) {
                    TransactionFormScreen(
                        form = form,
                        onAmountChanged = {},
                        onTypeSelected = {},
                        onCategorySelected = {},
                        onMerchantChanged = {},
                        onDateSelected = {},
                        onSaveClick = {},
                        onDeleteClick = {},
                        onConfirmDelete = {},
                        onDismissDelete = {},
                        onDismiss = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Konfirmasi struk").assertIsDisplayed()
        composeRule.onNodeWithText("Total tidak terbaca. Isi nominalnya di bawah.").assertIsDisplayed()
        composeRule.onNodeWithText("Isi nominal lebih dari 0.").assertIsDisplayed()
        composeRule.onNodeWithText("Belum dipilih").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pilih tanggal transaksi.").performScrollTo().assertIsDisplayed()
    }
}
