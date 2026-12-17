package id.jamalarjuna.pengeluaranku.ui.pending

import id.jamalarjuna.pengeluaranku.domain.model.Transaction

data class PendingItemUi(
    val transaction: Transaction,
    val sourceLabel: String,
    val occurredAtLabel: String,
    val isPossibleDuplicate: Boolean,
) {
    val canQuickConfirm: Boolean
        get() = (transaction.amount ?: 0L) > 0L
}

sealed interface PendingContentState {
    data object Loading : PendingContentState

    data class Error(val message: String) : PendingContentState

    data class Ready(val items: List<PendingItemUi>) : PendingContentState
}

data class PendingUiState(
    val content: PendingContentState = PendingContentState.Loading,
    val busyIds: Set<Long> = emptySet(),
    val actionError: String? = null,
)
