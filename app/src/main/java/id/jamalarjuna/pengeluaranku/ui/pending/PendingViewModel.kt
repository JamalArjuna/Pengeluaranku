package id.jamalarjuna.pengeluaranku.ui.pending

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import id.jamalarjuna.pengeluaranku.ui.format.formatEpochMillisDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class PendingViewModel private constructor(
    private val transactionRepository: TransactionRepository,
    private val sourceRepository: NotificationSourceRepository,
    private val zoneId: ZoneId,
    private val scopeOverride: CoroutineScope?,
) : ViewModel() {

    @Inject
    constructor(
        transactionRepository: TransactionRepository,
        sourceRepository: NotificationSourceRepository,
    ) : this(
        transactionRepository = transactionRepository,
        sourceRepository = sourceRepository,
        zoneId = ZoneId.systemDefault(),
        scopeOverride = null,
    )

    private val workScope: CoroutineScope
        get() = scopeOverride ?: viewModelScope

    private val _uiState = MutableStateFlow(PendingUiState())
    val uiState: StateFlow<PendingUiState> = _uiState.asStateFlow()

    private val appLabels = MutableStateFlow<Map<String, String>>(emptyMap())
    private var observeJob: Job? = null

    init {
        loadAppLabels()
        observePending()
    }

    fun confirm(transaction: Transaction) {
        if (transaction.id in _uiState.value.busyIds) return
        if ((transaction.amount ?: 0L) <= 0L) return

        setBusy(transaction.id, busy = true)
        workScope.launch {
            runCatching {
                transactionRepository.update(
                    transaction.copy(
                        status = TransactionStatus.CONFIRMED,
                        rawText = null,
                    ),
                )
            }.onFailure {
                _uiState.update {
                    it.copy(actionError = "Gagal menyimpan transaksi. Coba lagi.")
                }
            }
            setBusy(transaction.id, busy = false)
        }
    }

    fun discard(transaction: Transaction) {
        if (transaction.id in _uiState.value.busyIds) return

        setBusy(transaction.id, busy = true)
        workScope.launch {
            runCatching {
                transactionRepository.delete(transaction.id)
            }.onFailure {
                _uiState.update {
                    it.copy(actionError = "Gagal membuang transaksi. Coba lagi.")
                }
            }
            setBusy(transaction.id, busy = false)
        }
    }

    fun retry() {
        observePending()
    }

    private fun loadAppLabels() {
        workScope.launch {
            runCatching {
                sourceRepository.getInstalledApps()
                    .associate { it.packageName to it.label }
            }.onSuccess { labels ->
                appLabels.value = labels
            }
        }
    }

    private fun observePending() {
        observeJob?.cancel()
        _uiState.update { it.copy(content = PendingContentState.Loading) }

        observeJob = workScope.launch {
            combine(
                transactionRepository.observePending(),
                appLabels,
            ) { transactions, labels ->
                PendingContentState.Ready(
                    items = transactions.map { tx ->
                        PendingItemUi(
                            transaction = tx,
                            sourceLabel = resolveSourceLabel(tx, labels),
                            occurredAtLabel = formatEpochMillisDateTime(tx.occurredAt, zoneId),
                            isPossibleDuplicate = tx.duplicateOfId != null,
                        )
                    },
                )
            }.catch {
                _uiState.update { state ->
                    state.copy(
                        content = PendingContentState.Error(
                            message = "Gagal memuat antrean perlu dicek.",
                        ),
                    )
                }
            }.collect { ready ->
                _uiState.update { state ->
                    state.copy(content = ready)
                }
            }
        }
    }

    private fun resolveSourceLabel(
        transaction: Transaction,
        labels: Map<String, String>,
    ): String = when (transaction.source) {
        TransactionSource.NOTIFICATION -> {
            val pkg = transaction.sourcePackage
            if (pkg.isNullOrBlank()) "Notifikasi" else labels[pkg] ?: pkg
        }
        TransactionSource.OCR -> "Struk"
        TransactionSource.MANUAL -> "Manual"
    }

    private fun setBusy(id: Long, busy: Boolean) {
        _uiState.update { state ->
            val updatedIds = if (busy) state.busyIds + id else state.busyIds - id
            state.copy(
                busyIds = updatedIds,
                actionError = if (busy) null else state.actionError,
            )
        }
    }

    internal companion object {
        fun forTest(
            transactionRepository: TransactionRepository,
            sourceRepository: NotificationSourceRepository,
            zoneId: ZoneId,
            scope: CoroutineScope,
        ): PendingViewModel = PendingViewModel(
            transactionRepository = transactionRepository,
            sourceRepository = sourceRepository,
            zoneId = zoneId,
            scopeOverride = scope,
        )
    }
}
