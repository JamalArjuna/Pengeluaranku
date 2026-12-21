package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import id.jamalarjuna.pengeluaranku.domain.model.TransactionCategories
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class FormRedesignUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun manualAddForm_displaysFigmaCopyAllCategoriesAndInteractiveCallbacks() {
        var saveClicked = false
        var dismissClicked = false
        var latestType = TransactionType.EXPENSE
        var latestCategory = "Makan"

        composeRule.setContent {
            var form by remember {
                mutableStateOf(
                    TransactionFormState(
                        amountInput = "45000",
                        type = TransactionType.EXPENSE,
                        category = "Makan",
                        merchant = "Warteg Bahari",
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
                    onTypeSelected = {
                        latestType = it
                        form = form.copy(type = it)
                    },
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
                    onDismiss = { dismissClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Tambah transaksi").assertIsDisplayed()
        composeRule.onNodeWithText("Nominal (Rp)").assertIsDisplayed()
        composeRule.onNodeWithText("Rp 45.000 · Rupiah utuh tanpa desimal").assertIsDisplayed()
        composeRule.onNodeWithText("Pengeluaran").assertIsSelected()
        composeRule.onNodeWithText("Pemasukan").assertIsDisplayed().performClick()
        assertEquals(TransactionType.INCOME, latestType)
        composeRule.onNodeWithText("Pemasukan").assertIsSelected()

        TransactionCategories.ALL.forEach { category ->
            composeRule.onNodeWithText(category).performScrollTo().assertIsDisplayed()
        }
        composeRule.onNodeWithText("Kesehatan").performScrollTo().performClick()
        assertEquals("Kesehatan", latestCategory)
        composeRule.onNodeWithText("Kesehatan").assertIsSelected()

        composeRule.onNodeWithText("Toko / catatan (opsional)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Opsional, misal: Warung makan").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("19 Desember 2026").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ubah").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Simpan").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(saveClicked)

        composeRule.onNodeWithContentDescription("Tutup").assertIsDisplayed().performClick()
        assertTrue(dismissClicked)
    }

    @Test
    fun manualAddForm_acceptsNumericInputAndFormatsRupiahHelper() {
        composeRule.setContent {
            var form by remember {
                mutableStateOf(
                    TransactionFormState(
                        amountInput = "",
                        type = TransactionType.EXPENSE,
                        category = "Makan",
                        merchant = "",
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

        composeRule.onNodeWithText("Rupiah utuh tanpa desimal").assertIsDisplayed()
        composeRule.onNodeWithText("0").performTextInput("125000")
        composeRule.onNodeWithText("Rp 125.000 · Rupiah utuh tanpa desimal").assertIsDisplayed()
    }

    @Test
    fun formErrorAndSubmitErrorBanner_renderClearlyInDarkMode() {
        val form = TransactionFormState(
            amountInput = "",
            amountError = "Isi nominal lebih dari 0.",
            type = TransactionType.EXPENSE,
            category = "Makan",
            merchant = "Warteg Bahari",
            date = null,
            dateError = "Pilih tanggal transaksi.",
            submitError = "Gagal menyimpan transaksi. Coba lagi.",
        )

        composeRule.setContent {
            AppTheme(darkTheme = true) {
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

        composeRule.onNodeWithText("Isi nominal lebih dari 0.").assertIsDisplayed()
        composeRule.onNodeWithText("Belum dipilih").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pilih tanggal transaksi.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Peringatan gagal menyimpan").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Gagal menyimpan transaksi. Coba lagi.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun editMode_andDeleteDialog_andDisabledSavingStateWorkCorrectly() {
        var confirmDeleteCalled = false
        var dismissDeleteCalled = false

        composeRule.setContent {
            var showDialog by remember { mutableStateOf(true) }
            AppTheme(darkTheme = true) {
                TransactionFormScreen(
                    form = TransactionFormState(
                        editingId = 42L,
                        amountInput = "68500",
                        type = TransactionType.EXPENSE,
                        category = "Belanja",
                        merchant = "Indomaret Kemang",
                        date = LocalDate.of(2026, 12, 19),
                        showDeleteConfirmation = showDialog,
                    ),
                    onAmountChanged = {},
                    onTypeSelected = {},
                    onCategorySelected = {},
                    onMerchantChanged = {},
                    onDateSelected = {},
                    onSaveClick = {},
                    onDeleteClick = { showDialog = true },
                    onConfirmDelete = { confirmDeleteCalled = true },
                    onDismissDelete = {
                        dismissDeleteCalled = true
                        showDialog = false
                    },
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithText("Hapus transaksi?").assertIsDisplayed()
        composeRule.onNodeWithText("Transaksi ini akan dihapus dari catatan.").assertIsDisplayed()
        composeRule.onNodeWithText("Hapus").assertIsDisplayed().performClick()
        assertTrue(confirmDeleteCalled)
        composeRule.onNodeWithText("Batal").assertIsDisplayed().performClick()
        assertTrue(dismissDeleteCalled)
    }

    @Test
    fun savingState_disablesControlsAndPreventsActions() {
        var saveClicked = false
        var dismissClicked = false

        composeRule.setContent {
            AppTheme(darkTheme = false) {
                TransactionFormScreen(
                    form = TransactionFormState(
                        editingId = 42L,
                        amountInput = "68500",
                        type = TransactionType.EXPENSE,
                        category = "Belanja",
                        merchant = "Indomaret Kemang",
                        date = LocalDate.of(2026, 12, 19),
                        isSaving = true,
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
                    onDismiss = { dismissClicked = true },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Tutup").assertIsNotEnabled()
        composeRule.onNodeWithText("Menyimpan\u2026").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithText("Hapus transaksi").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        assertFalse(saveClicked)
        assertFalse(dismissClicked)
    }
}
