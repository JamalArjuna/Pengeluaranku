package id.jamalarjuna.pengeluaranku.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationListenerMonitor
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel private constructor(
    private val sourceRepository: NotificationSourceRepository,
    private val listenerMonitor: NotificationListenerMonitor,
    private val scopeOverride: CoroutineScope?,
) : ViewModel() {

    @Inject
    constructor(
        sourceRepository: NotificationSourceRepository,
        listenerMonitor: NotificationListenerMonitor,
    ) : this(
        sourceRepository = sourceRepository,
        listenerMonitor = listenerMonitor,
        scopeOverride = null,
    )

    private val workScope: CoroutineScope
        get() = scopeOverride ?: viewModelScope

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    
    private var allApps: List<NotificationSourceApp> = emptyList()

    init {
        observeListenerStatus()
        observeEnabledPackages()
        loadApps()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            val updatedContent = if (allApps.isNotEmpty() || state.sources is SourcesContentState.Ready) {
                SourcesContentState.Ready(filterApps(allApps, query))
            } else {
                state.sources
            }
            state.copy(
                searchQuery = query,
                sources = updatedContent,
            )
        }
    }

    fun onToggleSource(packageName: String, enabled: Boolean) {
        _uiState.update { it.copy(toggleError = null) }
        workScope.launch {
            runCatching {
                sourceRepository.setPackageEnabled(packageName, enabled)
            }.onFailure {
                _uiState.update {
                    it.copy(toggleError = "Gagal menyimpan pilihan aplikasi. Coba lagi.")
                }
            }
        }
    }

    fun retryLoadApps() {
        loadApps()
    }

    fun refreshStatus() {
        listenerMonitor.refreshStatus()
    }

    fun requestRebind() {
        listenerMonitor.requestRebind()
        listenerMonitor.refreshStatus()
    }

    private fun observeListenerStatus() {
        workScope.launch {
            listenerMonitor.observeStatus().collect { status ->
                _uiState.update { it.copy(listenerStatus = status) }
            }
        }
    }

    private fun observeEnabledPackages() {
        workScope.launch {
            sourceRepository.observeEnabledPackages().collect { enabledSet ->
                if (allApps.isNotEmpty()) {
                    allApps = allApps.map { app ->
                        app.copy(isEnabled = app.packageName in enabledSet)
                    }
                }
                _uiState.update { state ->
                    val updatedSources = if (state.sources is SourcesContentState.Ready) {
                        SourcesContentState.Ready(filterApps(allApps, state.searchQuery))
                    } else {
                        state.sources
                    }
                    state.copy(
                        enabledCount = enabledSet.size,
                        sources = updatedSources,
                    )
                }
            }
        }
    }

    private fun loadApps() {
        _uiState.update { it.copy(sources = SourcesContentState.Loading) }
        workScope.launch {
            runCatching {
                sourceRepository.getInstalledApps()
            }.onSuccess { apps ->
                allApps = apps
                _uiState.update { state ->
                    state.copy(
                        sources = SourcesContentState.Ready(filterApps(apps, state.searchQuery)),
                        enabledCount = apps.count { it.isEnabled },
                    )
                }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(
                        sources = SourcesContentState.Error(
                            message = "Gagal memuat daftar aplikasi terpasang.",
                        ),
                    )
                }
            }
        }
    }

    private fun filterApps(
        apps: List<NotificationSourceApp>,
        query: String,
    ): List<NotificationSourceApp> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return apps
        return apps.filter { app ->
            app.label.contains(trimmed, ignoreCase = true) ||
                app.packageName.contains(trimmed, ignoreCase = true)
        }
    }

    internal companion object {
        fun forTest(
            sourceRepository: NotificationSourceRepository,
            listenerMonitor: NotificationListenerMonitor,
            scope: CoroutineScope,
        ): SettingsViewModel = SettingsViewModel(
            sourceRepository = sourceRepository,
            listenerMonitor = listenerMonitor,
            scopeOverride = scope,
        )
    }
}
