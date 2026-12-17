package id.jamalarjuna.pengeluaranku.ui.settings

import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp

sealed interface SourcesContentState {
    data object Loading : SourcesContentState

    data class Error(val message: String) : SourcesContentState

    data class Ready(val apps: List<NotificationSourceApp>) : SourcesContentState
}

data class SettingsUiState(
    val listenerStatus: ListenerConnectionStatus = ListenerConnectionStatus.PERMISSION_DENIED,
    val searchQuery: String = "",
    val sources: SourcesContentState = SourcesContentState.Loading,
    val enabledCount: Int = 0,
    val toggleError: String? = null,
)
