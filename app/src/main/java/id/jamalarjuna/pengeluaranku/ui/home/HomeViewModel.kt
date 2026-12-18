package id.jamalarjuna.pengeluaranku.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionCategories
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.domain.repository.ReceiptOcrReader
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import id.jamalarjuna.pengeluaranku.ui.format.epochMillisToLocalDate
import id.jamalarjuna.pengeluaranku.ui.format.formatLocalDate
import id.jamalarjuna.pengeluaranku.ui.format.formatYearMonth
import id.jamalarjuna.pengeluaranku.ui.format.localDateToEpochMillis
import id.jamalarjuna.pengeluaranku.ui.format.monthRangeMillis
import id.jamalarjuna.pengeluaranku.ui.format.parsePositiveRupiahInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HomeViewModel private constructor(
    private val repository: TransactionRepository,
    private val receiptOcrReader: ReceiptOcrReader?,
    private val zoneId: ZoneId,
    private val todayProvider: () -> LocalDate,
    initialMonth: YearMonth,
    private val scopeOverride: CoroutineScope?,
) : ViewModel() {

    @Inject
    constructor(
        repository: TransactionRepository,
        receiptOcrReader: ReceiptOcrReader,
    ) : this(
        repository = repository,
        receiptOcrReader = receiptOcrReader,
        zoneId = ZoneId.systemDefault(),
        todayProvider = { LocalDate.now() },
        initialMonth = YearMonth.now(),
        scopeOverride = null,
    )

    private val workScope: CoroutineScope
        get() = scopeOverride ?: viewModelScope

    private val _uiState = MutableStateFlow(
        HomeUiState(
            selectedMonth = initialMonth,
            monthLabel = formatYearMonth(initialMonth),
            content = HomeContentState.Loading,
        ),
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null
    private var editingTransaction: Transaction? = null

    init {
        observeMonth(initialMonth)
        observePendingCount()
    }

    fun selectPreviousMonth() {
        switchMonth(_uiState.value.selectedMonth.minusMonths(1))
    }

    fun selectNextMonth() {
        switchMonth(_uiState.value.selectedMonth.plusMonths(1))
    }

    fun retry() {
        observeMonth(_uiState.value.selectedMonth)
    }

    fun openAddForm() {
        editingTransaction = null
        val selectedMonth = _uiState.value.selectedMonth
        val today = todayProvider()
        val defaultDate = if (YearMonth.from(today) == selectedMonth) {
            today
        } else {
            selectedMonth.atDay(1)
        }
        _uiState.update {
            it.copy(
                form = TransactionFormState(date = defaultDate),
            )
        }
    }

    fun openEditForm(transaction: Transaction) {
        editingTransaction = transaction
        _uiState.update {
            it.copy(
                form = TransactionFormState(
                    editingId = transaction.id,
                    source = transaction.source,
                    amountInput = transaction.amount?.toString().orEmpty(),
                    type = transaction.type,
                    category = transaction.category,
                    merchant = transaction.merchant.orEmpty(),
                    date = epochMillisToLocalDate(transaction.occurredAt, zoneId),
                ),
            )
        }
    }

    fun onReceiptImageSelected(imageUri: String) {
        if (_uiState.value.isScanningReceipt) return
        val reader = receiptOcrReader ?: return
        editingTransaction = null
        _uiState.update {
            it.copy(
                isScanningReceipt = true,
                ocrError = null,
            )
        }
        workScope.launch {
            runCatching {
                reader.readReceipt(imageUri)
            }.onSuccess { parsed ->
                val notice = if (parsed.totalAmount == null) {
                    "Total tidak terbaca. Isi nominalnya di bawah."
                } else {
                    null
                }
                _uiState.update {
                    it.copy(
                        isScanningReceipt = false,
                        ocrError = null,
                        form = TransactionFormState(
                            source = TransactionSource.OCR,
                            amountInput = parsed.totalAmount?.toString().orEmpty(),
                            type = TransactionType.EXPENSE,
                            category = TransactionCategories.DEFAULT,
                            merchant = parsed.merchant.orEmpty(),
                            date = parsed.date,
                            infoNotice = notice,
                        ),
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isScanningReceipt = false,
                        ocrError = "Foto struk gagal dibaca. Coba pilih foto lain atau tambah manual.",
                    )
                }
            }
        }
    }

    fun dismissOcrError() {
        _uiState.update { it.copy(ocrError = null) }
    }

    fun dismissForm() {
        editingTransaction = null
        _uiState.update { it.copy(form = null) }
    }

    fun onAmountInputChanged(raw: String) {
        // Keep only digits and cap length below Long.MAX_VALUE overflow.
        val digitsOnly = raw.filter { it.isDigit() }.take(15)
        updateForm {
            it.copy(
                amountInput = digitsOnly,
                amountError = null,
                submitError = null,
            )
        }
    }

    fun onTypeSelected(type: TransactionType) {
        updateForm { it.copy(type = type, submitError = null) }
    }

    fun onCategorySelected(category: String) {
        updateForm { it.copy(category = category, submitError = null) }
    }

    fun onMerchantChanged(merchant: String) {
        updateForm { it.copy(merchant = merchant, submitError = null) }
    }

    fun onDateSelected(date: LocalDate) {
        updateForm { it.copy(date = date, dateError = null, submitError = null) }
    }

    fun requestDeleteConfirmation() {
        updateForm { it.copy(showDeleteConfirmation = true) }
    }

    fun dismissDeleteConfirmation() {
        updateForm { it.copy(showDeleteConfirmation = false) }
    }

    fun saveTransaction() {
        val currentForm = _uiState.value.form ?: return
        if (currentForm.isSaving) return

        val parsedAmount = parsePositiveRupiahInput(currentForm.amountInput)
        val selectedDate = currentForm.date
        if (parsedAmount == null || selectedDate == null) {
            updateForm {
                it.copy(
                    amountError = if (parsedAmount == null) "Isi nominal lebih dari 0." else null,
                    dateError = if (selectedDate == null) "Pilih tanggal transaksi." else null,
                )
            }
            return
        }

        val normalizedMerchant = currentForm.merchant.trim().ifEmpty { null }
        val existing = editingTransaction
        val occurredAt = if (existing != null &&
            epochMillisToLocalDate(existing.occurredAt, zoneId) == selectedDate
        ) {
            existing.occurredAt
        } else {
            localDateToEpochMillis(selectedDate, zoneId)
        }

        updateForm { it.copy(isSaving = true, amountError = null, dateError = null, submitError = null) }
        workScope.launch {
            runCatching {
                val transaction = if (existing != null) {
                    existing.copy(
                        amount = parsedAmount,
                        type = currentForm.type,
                        status = TransactionStatus.CONFIRMED,
                        merchant = normalizedMerchant,
                        category = currentForm.category,
                        occurredAt = occurredAt,
                        rawText = null,
                    )
                } else {
                    Transaction(
                        amount = parsedAmount,
                        type = currentForm.type,
                        status = TransactionStatus.CONFIRMED,
                        source = currentForm.source,
                        merchant = normalizedMerchant,
                        category = currentForm.category,
                        occurredAt = occurredAt,
                    )
                }

                if (existing != null) {
                    repository.update(transaction)
                } else {
                    repository.insert(transaction)
                }
            }.onSuccess {
                editingTransaction = null
                val targetMonth = YearMonth.from(selectedDate)
                val monthChanged = targetMonth != _uiState.value.selectedMonth
                _uiState.update {
                    it.copy(
                        selectedMonth = targetMonth,
                        monthLabel = formatYearMonth(targetMonth),
                        form = null,
                    )
                }
                if (monthChanged) {
                    observeMonth(targetMonth)
                }
            }.onFailure {
                updateForm {
                    it.copy(
                        isSaving = false,
                        submitError = "Gagal menyimpan transaksi. Coba lagi.",
                    )
                }
            }
        }
    }

    fun confirmDeleteTransaction() {
        val currentForm = _uiState.value.form ?: return
        val id = currentForm.editingId ?: return
        if (currentForm.isSaving) return

        updateForm { it.copy(isSaving = true, showDeleteConfirmation = false, submitError = null) }
        workScope.launch {
            runCatching {
                repository.delete(id)
            }.onSuccess {
                editingTransaction = null
                _uiState.update { it.copy(form = null) }
            }.onFailure {
                updateForm {
                    it.copy(
                        isSaving = false,
                        submitError = "Gagal menghapus transaksi. Coba lagi.",
                    )
                }
            }
        }
    }

    private fun observePendingCount() {
        workScope.launch {
            repository.observePending()
                .catch { }
                .collect { pending ->
                    _uiState.update { state ->
                        state.copy(pendingCount = pending.size)
                    }
                }
        }
    }

    private fun switchMonth(month: YearMonth) {
        _uiState.update {
            it.copy(
                selectedMonth = month,
                monthLabel = formatYearMonth(month),
                content = HomeContentState.Loading,
            )
        }
        observeMonth(month)
    }

    private fun observeMonth(month: YearMonth) {
        observeJob?.cancel()
        val (startMillis, endMillisExclusive) = monthRangeMillis(month, zoneId)
        _uiState.update { it.copy(content = HomeContentState.Loading) }

        observeJob = workScope.launch {
            repository.observeConfirmedInRange(startMillis, endMillisExclusive)
                .map { transactions ->
                    var totalExpense = 0L
                    var totalIncome = 0L
                    val expenseByCategory = linkedMapOf<String, Long>()
                    for (tx in transactions) {
                        val amount = tx.amount ?: continue
                        when (tx.type) {
                            TransactionType.EXPENSE -> {
                                totalExpense += amount
                                expenseByCategory[tx.category] =
                                    (expenseByCategory[tx.category] ?: 0L) + amount
                            }
                            TransactionType.INCOME -> totalIncome += amount
                            TransactionType.TRANSFER -> Unit
                        }
                    }

                    val summary = MonthlySummary(
                        totalExpense = totalExpense,
                        totalIncome = totalIncome,
                        expenseByCategory = expenseByCategory,
                    )
                    val categoryExpenses = expenseByCategory
                        .entries
                        .sortedByDescending { it.value }
                        .map { CategoryExpenseItem(category = it.key, amount = it.value) }

                    val groups = transactions
                        .groupBy { epochMillisToLocalDate(it.occurredAt, zoneId) }
                        .map { (date, items) ->
                            DayTransactionGroup(
                                date = date,
                                label = formatLocalDate(date),
                                items = items,
                            )
                        }

                    HomeContentState.Ready(
                        summary = summary,
                        categoryExpenses = categoryExpenses,
                        groups = groups,
                    )
                }.catch {
                    _uiState.update { state ->
                        state.copy(
                            content = HomeContentState.Error(
                                message = "Gagal memuat transaksi bulan ini.",
                            ),
                        )
                    }
                }.collect { readyState ->
                    _uiState.update { state ->
                        state.copy(content = readyState)
                    }
                }
        }
    }

    private fun updateForm(transform: (TransactionFormState) -> TransactionFormState) {
        _uiState.update { state ->
            val current = state.form ?: return@update state
            state.copy(form = transform(current))
        }
    }

    internal companion object {
        fun forTest(
            repository: TransactionRepository,
            zoneId: ZoneId,
            todayProvider: () -> LocalDate,
            initialMonth: YearMonth,
            scope: CoroutineScope,
            receiptOcrReader: ReceiptOcrReader? = null,
        ): HomeViewModel = HomeViewModel(
            repository = repository,
            receiptOcrReader = receiptOcrReader,
            zoneId = zoneId,
            todayProvider = todayProvider,
            initialMonth = initialMonth,
            scopeOverride = scope,
        )
    }
}
