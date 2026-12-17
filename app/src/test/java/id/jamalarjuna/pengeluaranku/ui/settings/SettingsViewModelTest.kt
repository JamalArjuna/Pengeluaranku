package id.jamalarjuna.pengeluaranku.ui.settings

import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationListenerMonitor
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SettingsViewModelTest {

    private lateinit var scope: CoroutineScope

    @Before
    fun setUp() {
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun loadsApps_filtersBySearch_andTogglesEnabledSources() = runBlocking {
        val repo = FakeSourceRepo(
            apps = listOf(
                NotificationSourceApp(
                    packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                    label = "Shell (uji debug)",
                    isEnabled = false,
                    isDebugOnly = true,
                ),
                NotificationSourceApp(
                    packageName = "sintetis.dompet",
                    label = "Dompet Contoh",
                    isEnabled = false,
                ),
                NotificationSourceApp(
                    packageName = "sintetis.bank",
                    label = "Bank Contoh",
                    isEnabled = true,
                ),
            ),
        )
        val monitor = FakeMonitor(ListenerConnectionStatus.CONNECTED)

        val viewModel = SettingsViewModel.forTest(repo, monitor, scope)
        val ready = awaitReady(viewModel)
        assertEquals(3, ready.apps.size)
        assertEquals(1, viewModel.uiState.value.enabledCount)

        // Filter by label
        viewModel.onSearchQueryChanged("dompet")
        val filtered = awaitReady(viewModel) { it.apps.size == 1 }
        assertEquals("sintetis.dompet", filtered.apps.single().packageName)
        assertEquals(1, viewModel.uiState.value.enabledCount)

        // Clear filter restores full list
        viewModel.onSearchQueryChanged("")
        awaitReady(viewModel) { it.apps.size == 3 }

        // Toggle source
        viewModel.onToggleSource("sintetis.dompet", true)
        val toggled = awaitReady(viewModel) {
            it.apps.first { app -> app.packageName == "sintetis.dompet" }.isEnabled
        }
        assertEquals(2, viewModel.uiState.value.enabledCount)
        assertTrue(toggled.apps.first { it.packageName == "sintetis.dompet" }.isEnabled)
    }

    @Test
    fun loadFailure_exposesErrorAndRetryRecovers() = runBlocking {
        val repo = FakeSourceRepo(
            apps = listOf(
                NotificationSourceApp("sintetis.app", "Aplikasi Contoh", isEnabled = false),
            ),
            shouldFailLoad = true,
        )
        val monitor = FakeMonitor(ListenerConnectionStatus.PERMISSION_DENIED)

        val viewModel = SettingsViewModel.forTest(repo, monitor, scope)
        val error = withTimeout(2_000L) {
            viewModel.uiState.first { it.sources is SourcesContentState.Error }.sources as SourcesContentState.Error
        }
        assertTrue(error.message.isNotBlank())

        repo.shouldFailLoad = false
        viewModel.retryLoadApps()
        val recovered = awaitReady(viewModel)
        assertEquals(1, recovered.apps.size)
    }

    @Test
    fun statusChangesAndRebind_delegateToMonitor() = runBlocking {
        val repo = FakeSourceRepo(apps = emptyList())
        val monitor = FakeMonitor(ListenerConnectionStatus.PERMISSION_DENIED)
        val viewModel = SettingsViewModel.forTest(repo, monitor, scope)

        assertEquals(ListenerConnectionStatus.PERMISSION_DENIED, viewModel.uiState.value.listenerStatus)

        monitor.status.value = ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED
        withTimeout(2_000L) {
            viewModel.uiState.first {
                it.listenerStatus == ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED
            }
        }

        viewModel.requestRebind()
        assertTrue(monitor.rebindRequested)
        assertTrue(monitor.refreshed)
        assertEquals(ListenerConnectionStatus.CONNECTED, viewModel.uiState.value.listenerStatus)
    }

    private suspend fun awaitReady(
        viewModel: SettingsViewModel,
        predicate: (SourcesContentState.Ready) -> Boolean = { true },
    ): SourcesContentState.Ready = withTimeout(2_000L) {
        viewModel.uiState.first { state ->
            val sources = state.sources
            sources is SourcesContentState.Ready && predicate(sources)
        }.sources as SourcesContentState.Ready
    }

    private class FakeSourceRepo(
        private val apps: List<NotificationSourceApp>,
        var shouldFailLoad: Boolean = false,
    ) : NotificationSourceRepository {
        private val enabled = MutableStateFlow(apps.filter { it.isEnabled }.map { it.packageName }.toSet())

        override fun observeEnabledPackages(): Flow<Set<String>> = enabled

        override fun isPackageEnabled(packageName: String): Boolean = packageName in enabled.value

        override suspend fun setPackageEnabled(packageName: String, enabled: Boolean) {
            this.enabled.value = this.enabled.value.toMutableSet().apply {
                if (enabled) add(packageName) else remove(packageName)
            }
        }

        override suspend fun getInstalledApps(): List<NotificationSourceApp> {
            if (shouldFailLoad) throw IllegalStateException("Package manager failure")
            return apps.map { it.copy(isEnabled = it.packageName in enabled.value) }
        }
    }

    private class FakeMonitor(
        initial: ListenerConnectionStatus,
    ) : NotificationListenerMonitor {
        val status = MutableStateFlow(initial)
        var refreshed = false
        var rebindRequested = false

        override fun observeStatus(): Flow<ListenerConnectionStatus> = status

        override fun refreshStatus() {
            refreshed = true
        }

        override fun requestRebind() {
            rebindRequested = true
            status.value = ListenerConnectionStatus.CONNECTED
        }
    }
}
