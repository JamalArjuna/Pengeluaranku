package id.jamalarjuna.pengeluaranku.ui.home

import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionCategories
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import java.time.LocalDate
import java.time.YearMonth

data class DayTransactionGroup(
    val date: LocalDate,
    val label: String,
    val items: List<Transaction>,
)

data class CategoryExpenseItem(
    val category: String,
    val amount: Long,
)

sealed interface HomeContentState {
    data object Loading : HomeContentState

    data class Error(val message: String) : HomeContentState

    data class Ready(
        val summary: MonthlySummary,
        val categoryExpenses: List<CategoryExpenseItem>,
        val groups: List<DayTransactionGroup>,
    ) : HomeContentState
}

data class TransactionFormState(
    val editingId: Long? = null,
    val source: TransactionSource = TransactionSource.MANUAL,
    val amountInput: String = "",
    val amountError: String? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = TransactionCategories.DEFAULT,
    val merchant: String = "",
    val date: LocalDate? = LocalDate.now(),
    val dateError: String? = null,
    val infoNotice: String? = null,
    val isSaving: Boolean = false,
    val submitError: String? = null,
    val showDeleteConfirmation: Boolean = false,
) {
    val isEditMode: Boolean
        get() = editingId != null
}

data class HomeUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val monthLabel: String = "",
    val pendingCount: Int = 0,
    val isScanningReceipt: Boolean = false,
    val ocrError: String? = null,
    val content: HomeContentState = HomeContentState.Loading,
    val form: TransactionFormState? = null,
)
