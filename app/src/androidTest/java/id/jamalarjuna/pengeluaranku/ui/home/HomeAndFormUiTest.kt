package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HomeAndFormUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_isUsableAt200PercentFontScaleAndDarkMode() {
        var addClicked = false
        var rowClicked = false
        val sampleTx = Transaction(
            id = 1L,
            amount = 40_000L,
            type = TransactionType.EXPENSE,
            status = TransactionStatus.CONFIRMED,
            source = TransactionSource.MANUAL,
            merchant = "Warung Uji",
            category = "Belanja",
            occurredAt = 1_797_310_800_000L,
        )
        val state = HomeUiState(
            selectedMonth = YearMonth.of(2026, 12),
            monthLabel = "Desember 2026",
            content = HomeContentState.Ready(
                summary = MonthlySummary(
                    totalExpense = 40_000L,
                    totalIncome = 500_000L,
                    expenseByCategory = mapOf("Belanja" to 40_000L),
                ),
                categoryExpenses = listOf(CategoryExpenseItem("Belanja", 40_000L)),
                groups = listOf(
                    DayTransactionGroup(
                        date = LocalDate.of(2026, 12, 15),
                        label = "15 Des 2026",
                        items = listOf(sampleTx),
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
                    HomeScreen(
                        uiState = state,
                        onPreviousMonth = {},
                        onNextMonth = {},
                        onAddClick = { addClicked = true },
                        onTransactionClick = { rowClicked = true },
                        onRetry = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Desember 2026").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Bulan sebelumnya").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Bulan berikutnya").assertIsDisplayed()
        composeRule.onNodeWithText("Total keluar · Des 2026").assertIsDisplayed()
        composeRule.onNodeWithText("Tambah", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Tambah transaksi").assertIsDisplayed().performClick()
        assertTrue(addClicked)

        composeRule.onNodeWithText("Warung Uji").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(rowClicked)
    }

    @Test
    fun transactionFormScreen_isUsableAt200PercentFontScaleAndDarkMode() {
        var saveClicked = false
        var deleteClicked = false
        val form = TransactionFormState(
            editingId = 1L,
            amountInput = "",
            amountError = "Isi nominal lebih dari 0.",
            type = TransactionType.EXPENSE,
            category = "Belanja",
            merchant = "Warung Uji",
            date = LocalDate.of(2026, 12, 15),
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
                        onSaveClick = { saveClicked = true },
                        onDeleteClick = { deleteClicked = true },
                        onConfirmDelete = {},
                        onDismissDelete = {},
                        onDismiss = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Ubah transaksi").assertIsDisplayed()
        composeRule.onNodeWithText("Isi nominal lebih dari 0.").assertIsDisplayed()
        composeRule.onNodeWithText("Ubah tanggal").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Batal").assertIsDisplayed().performClick()

        composeRule.onNodeWithText("Simpan perubahan").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(saveClicked)

        composeRule.onNodeWithText("Hapus transaksi").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(deleteClicked)
    }
}
