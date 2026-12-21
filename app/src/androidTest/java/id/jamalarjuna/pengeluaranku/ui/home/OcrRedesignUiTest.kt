package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import id.jamalarjuna.pengeluaranku.domain.model.TransactionCategories
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class OcrRedesignUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun ocrConfirmation_displaysFigmaCopyHidesTypeSectionAndAllowsCategoryPick() {
        var saveClicked = false
        var latestCategory = "Belanja"

        composeRule.setContent {
            var form by remember {
                mutableStateOf(
                    TransactionFormState(
                        source = TransactionSource.OCR,
                        amountInput = "68500",
                        type = TransactionType.EXPENSE,
                        category = "Belanja",
                        merchant = "Indomaret Kemang",
                        date = LocalDate.of(2026, 12, 19),
                    ),
                )
            }
            AppTheme(darkTheme = false) {
                TransactionFormScreen(
                    form = form,
                    onAmountChanged = { raw ->
                        form = form.copy(amountInput = raw.filter { it.isDigit() })
                    },
                    onTypeSelected = {},
                    onCategorySelected = {
                        latestCategory = it
                        form = form.copy(category = it)
                    },
                    onMerchantChanged = { form = form.copy(merchant = it) },
                    onDateSelected = { form = form.copy(date = it) },
                    onSaveClick = { saveClicked = true },
                    onDeleteClick = {},
                    onConfirmDelete = {},
                    onDismissDelete = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithText("Konfirmasi struk").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Informasi pembacaan struk OCR").assertIsDisplayed()
        composeRule.onNodeWithText("Terbaca otomatis dari struk").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Foto struk tidak disimpan aplikasi. Periksa kolom di bawah sebelum menyimpan.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Rp 68.500 · Terbaca dari baris TOTAL").assertIsDisplayed()

        // Jenis section is hidden in OCR confirmation per Figma 03_Form_Konfirmasi_Struk_OCR.
        composeRule.onNodeWithText("Pengeluaran").assertDoesNotExist()
        composeRule.onNodeWithText("Pemasukan").assertDoesNotExist()
        composeRule.onNodeWithText("Pindah dana").assertDoesNotExist()

        composeRule.onNodeWithText("Kategori · Pastikan sesuai").assertIsDisplayed()
        TransactionCategories.ALL.forEach { category ->
            composeRule.onNodeWithText(category).performScrollTo().assertIsDisplayed()
        }
        composeRule.onNodeWithText("Makan").performScrollTo().performClick()
        assertEquals("Makan", latestCategory)
        composeRule.onNodeWithText("Makan").assertIsSelected()

        composeRule.onNodeWithText("Terbaca otomatis dari tajuk struk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("19 Desember 2026").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Simpan").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
        assertTrue(saveClicked)
    }

    @Test
    fun ocrNominalMissing_disablesSaveUntilValidAmountIsEnteredInDarkMode() {
        var saveClicked = false

        composeRule.setContent {
            var form by remember {
                mutableStateOf(
                    TransactionFormState(
                        source = TransactionSource.OCR,
                        amountInput = "",
                        type = TransactionType.EXPENSE,
                        category = TransactionCategories.DEFAULT,
                        merchant = "Warung Kopi Tuku",
                        date = LocalDate.of(2026, 12, 19),
                        infoNotice = "Total tidak terbaca. Isi nominalnya di bawah.",
                    ),
                )
            }
            AppTheme(darkTheme = true) {
                TransactionFormScreen(
                    form = form,
                    onAmountChanged = { raw ->
                        form = form.copy(amountInput = raw.filter { it.isDigit() })
                    },
                    onTypeSelected = {},
                    onCategorySelected = { form = form.copy(category = it) },
                    onMerchantChanged = { form = form.copy(merchant = it) },
                    onDateSelected = { form = form.copy(date = it) },
                    onSaveClick = { saveClicked = true },
                    onDeleteClick = {},
                    onConfirmDelete = {},
                    onDismissDelete = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithText("Total tidak terbaca. Isi nominalnya di bawah.").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Foto beresolusi rendah atau total terpotong. Pengeluaranku tidak menebak nominal.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Nominal wajib lebih dari 0 untuk menyimpan transaksi").assertIsDisplayed()
        composeRule.onNodeWithText("Kategori · Pastikan sesuai").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Opsional, bisa diisi nama toko dari struk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Tanggal (terbaca dari struk)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Simpan").performScrollTo().assertIsDisplayed().assertIsNotEnabled()

        composeRule.onNodeWithText("\u2026").performScrollTo().performTextInput("35000")
        composeRule.onNodeWithText("Rp 35.000 · Rupiah utuh tanpa desimal").assertIsDisplayed()
        composeRule.onNodeWithText("Simpan").performScrollTo().assertIsEnabled().performClick()
        assertTrue(saveClicked)
    }

    @Test
    fun ocrConfirmation_longMerchantTextKeepsLayoutIntact() {
        var saveClicked = false
        val longMerchant = "PT SUMBER ALFARIA TRIJAYA TBK CABANG KEMANG RAYA JAKARTA SELATAN 12730 NO STRUK 99812345"

        composeRule.setContent {
            AppTheme(darkTheme = false) {
                TransactionFormScreen(
                    form = TransactionFormState(
                        source = TransactionSource.OCR,
                        amountInput = "142500",
                        type = TransactionType.EXPENSE,
                        category = "Belanja",
                        merchant = longMerchant,
                        date = LocalDate.of(2026, 12, 19),
                    ),
                    onAmountChanged = {},
                    onTypeSelected = {},
                    onCategorySelected = {},
                    onMerchantChanged = {},
                    onDateSelected = {},
                    onSaveClick = { saveClicked = true },
                    onDeleteClick = {},
                    onConfirmDelete = {},
                    onDismissDelete = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithText(longMerchant).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("19 Desember 2026").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Simpan").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(saveClicked)
    }

    @Test
    fun editExistingOcrTransaction_usesEditModeLayoutInsteadOfOcrBanner() {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                TransactionFormScreen(
                    form = TransactionFormState(
                        editingId = 9L,
                        source = TransactionSource.OCR,
                        amountInput = "68500",
                        type = TransactionType.EXPENSE,
                        category = "Belanja",
                        merchant = "Indomaret Kemang",
                        date = LocalDate.of(2026, 12, 19),
                    ),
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

        composeRule.onNodeWithText("Ubah transaksi").assertIsDisplayed()
        composeRule.onNodeWithText("Terbaca otomatis dari struk").assertDoesNotExist()
        composeRule.onNodeWithText("Pengeluaran").assertIsDisplayed()
        composeRule.onNodeWithText("Simpan perubahan").performScrollTo().assertIsDisplayed().assertIsEnabled()
        composeRule.onNodeWithText("Hapus transaksi").performScrollTo().assertIsDisplayed().assertIsEnabled()
    }
}
