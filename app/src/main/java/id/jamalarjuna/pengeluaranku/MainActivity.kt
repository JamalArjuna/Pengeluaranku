package id.jamalarjuna.pengeluaranku

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarEffect
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarStyle
import id.jamalarjuna.pengeluaranku.ui.home.HomeContentState
import id.jamalarjuna.pengeluaranku.ui.home.HomeScreen
import id.jamalarjuna.pengeluaranku.ui.home.HomeViewModel
import id.jamalarjuna.pengeluaranku.ui.home.TransactionFormScreen
import id.jamalarjuna.pengeluaranku.ui.pending.PendingQueueScreen
import id.jamalarjuna.pengeluaranku.ui.pending.PendingViewModel
import id.jamalarjuna.pengeluaranku.ui.settings.NotificationPermissionInfoScreen
import id.jamalarjuna.pengeluaranku.ui.settings.SettingsScreen
import id.jamalarjuna.pengeluaranku.ui.settings.SettingsViewModel
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme

private enum class AppScreen {
    HOME,
    PENDING_QUEUE,
    SETTINGS,
    NOTIFICATION_PERMISSION_INFO,
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private lateinit var settingsViewModel: SettingsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        splashScreen.setKeepOnScreenCondition {
            homeViewModel.uiState.value.content is HomeContentState.Loading
        }
        val pendingViewModel = ViewModelProvider(this)[PendingViewModel::class.java]
        settingsViewModel = ViewModelProvider(this)[SettingsViewModel::class.java]

        setContent {
            PengeluarankuTheme {
                val homeUiState by homeViewModel.uiState.collectAsState()
                val pendingUiState by pendingViewModel.uiState.collectAsState()
                val settingsUiState by settingsViewModel.uiState.collectAsState()
                var isInitialSplash by remember { mutableStateOf(true) }
                if (isInitialSplash && homeUiState.content !is HomeContentState.Loading) {
                    isInitialSplash = false
                }
                AppStatusBarEffect(
                    style = when {
                        isInitialSplash -> AppStatusBarStyle.OnForest
                        isSystemInDarkTheme() -> AppStatusBarStyle.Dark
                        else -> AppStatusBarStyle.Light
                    },
                )
                var currentScreen by rememberSaveable { mutableStateOf(AppScreen.HOME) }
                val receiptPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia(),
                ) { uri ->
                    if (uri != null) {
                        homeViewModel.onReceiptImageSelected(uri.toString())
                    }
                }

                val form = homeUiState.form
                if (form != null) {
                    TransactionFormScreen(
                        form = form,
                        onAmountChanged = homeViewModel::onAmountInputChanged,
                        onTypeSelected = homeViewModel::onTypeSelected,
                        onCategorySelected = homeViewModel::onCategorySelected,
                        onMerchantChanged = homeViewModel::onMerchantChanged,
                        onDateSelected = homeViewModel::onDateSelected,
                        onSaveClick = homeViewModel::saveTransaction,
                        onDeleteClick = homeViewModel::requestDeleteConfirmation,
                        onConfirmDelete = homeViewModel::confirmDeleteTransaction,
                        onDismissDelete = homeViewModel::dismissDeleteConfirmation,
                        onDismiss = homeViewModel::dismissForm,
                    )
                } else {
                    when (currentScreen) {
                        AppScreen.HOME -> HomeScreen(
                            uiState = homeUiState,
                            onPreviousMonth = homeViewModel::selectPreviousMonth,
                            onNextMonth = homeViewModel::selectNextMonth,
                            onAddClick = homeViewModel::openAddForm,
                            onTransactionClick = homeViewModel::openEditForm,
                            onRetry = homeViewModel::retry,
                            onSettingsClick = {
                                settingsViewModel.refreshStatus()
                                currentScreen = AppScreen.SETTINGS
                            },
                            onPendingClick = {
                                currentScreen = AppScreen.PENDING_QUEUE
                            },
                            onPickReceiptClick = {
                                receiptPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            onDismissOcrError = homeViewModel::dismissOcrError,
                        )

                        AppScreen.PENDING_QUEUE -> PendingQueueScreen(
                            uiState = pendingUiState,
                            onConfirm = pendingViewModel::confirm,
                            onEdit = homeViewModel::openEditForm,
                            onDiscard = pendingViewModel::discard,
                            onRetry = pendingViewModel::retry,
                            onBack = { currentScreen = AppScreen.HOME },
                        )

                        AppScreen.SETTINGS -> SettingsScreen(
                            uiState = settingsUiState,
                            onSearchQueryChanged = settingsViewModel::onSearchQueryChanged,
                            onToggleSource = settingsViewModel::onToggleSource,
                            onRetryLoadApps = settingsViewModel::retryLoadApps,
                            onRequestRebind = settingsViewModel::requestRebind,
                            onOpenPermissionInfo = {
                                currentScreen = AppScreen.NOTIFICATION_PERMISSION_INFO
                            },
                            onBack = { currentScreen = AppScreen.HOME },
                        )

                        AppScreen.NOTIFICATION_PERMISSION_INFO -> NotificationPermissionInfoScreen(
                            onOpenNotificationSettings = ::openNotificationListenerSettings,
                            onOpenAppInfo = ::openAppDetailsSettings,
                            onBack = {
                                settingsViewModel.refreshStatus()
                                currentScreen = AppScreen.SETTINGS
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::settingsViewModel.isInitialized) {
            settingsViewModel.refreshStatus()
        }
    }

    private fun openNotificationListenerSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }.onFailure {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun openAppDetailsSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        runCatching {
            startActivity(intent)
        }.onFailure {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}
