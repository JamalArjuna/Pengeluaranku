package id.jamalarjuna.pengeluaranku.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsRedesignUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsConnectedState_rendersCardsSearchAndTogglesApps() {
        var openPermClicked = false
        var backClicked = false
        var toggledPkg: String? = null
        var toggledValue: Boolean? = null
        var clearedQuery: String? = null

        val uiState = SettingsUiState(
            listenerStatus = ListenerConnectionStatus.CONNECTED,
            searchQuery = "bca",
            enabledCount = 3,
            sources = SourcesContentState.Ready(
                apps = listOf(
                    NotificationSourceApp(
                        packageName = "com.bca",
                        label = "BCA mobile",
                        isEnabled = true,
                    ),
                    NotificationSourceApp(
                        packageName = "com.shopee.id",
                        label = "ShopeePay",
                        isEnabled = false,
                    ),
                ),
            ),
        )

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = false) {
                SettingsScreen(
                    uiState = uiState,
                    onSearchQueryChanged = { clearedQuery = it },
                    onToggleSource = { pkg, enabled ->
                        toggledPkg = pkg
                        toggledValue = enabled
                    },
                    onRetryLoadApps = {},
                    onRequestRebind = {},
                    onOpenPermissionInfo = { openPermClicked = true },
                    onBack = { backClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Pengaturan").assertIsDisplayed()
        composeRule.onNodeWithText("Aktif").assertIsDisplayed()
        composeRule.onNodeWithText("Privasi lokal · Tanpa izin internet").assertIsDisplayed()
        composeRule.onNodeWithText("Aplikasi sumber").assertIsDisplayed()
        composeRule.onNodeWithText("3 dipilih").assertIsDisplayed()

        composeRule.onNodeWithText("Atur izin notifikasi").performClick()
        assertTrue(openPermClicked)

        composeRule.onNodeWithContentDescription("Hapus pencarian").performClick()
        assertEquals("", clearedQuery)

        composeRule.onNode(hasScrollToIndexAction())
            .performScrollToNode(hasText("ShopeePay"))
        composeRule.onNodeWithText("ShopeePay").performClick()
        assertEquals("com.shopee.id", toggledPkg)
        assertEquals(true, toggledValue)

        composeRule.onNodeWithContentDescription("Kembali").performClick()
        assertTrue(backClicked)
    }

    @Test
    fun settingsDisconnectedState_triggersRebindAndFixPermission() {
        var rebindClicked = false
        var fixPermClicked = false

        val uiState = SettingsUiState(
            listenerStatus = ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED,
            enabledCount = 2,
            sources = SourcesContentState.Ready(
                apps = listOf(
                    NotificationSourceApp(
                        packageName = "com.bca",
                        label = "BCA mobile",
                        isEnabled = true,
                    ),
                ),
            ),
        )

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = true) {
                SettingsScreen(
                    uiState = uiState,
                    onSearchQueryChanged = {},
                    onToggleSource = { _, _ -> },
                    onRetryLoadApps = {},
                    onRequestRebind = { rebindClicked = true },
                    onOpenPermissionInfo = { fixPermClicked = true },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Izin aktif, belum terhubung").assertIsDisplayed()
        composeRule.onNodeWithText("Hubungkan ulang").performClick()
        assertTrue(rebindClicked)

        composeRule.onNodeWithText("Perbaiki izin").performClick()
        assertTrue(fixPermClicked)
    }

    @Test
    fun settingsLoadingState_rendersSkeletonCaption() {
        composeRule.setContent {
            PengeluarankuTheme(darkTheme = false) {
                SettingsScreen(
                    uiState = SettingsUiState(
                        listenerStatus = ListenerConnectionStatus.CONNECTED,
                        enabledCount = 0,
                        sources = SourcesContentState.Loading,
                    ),
                    onSearchQueryChanged = {},
                    onToggleSource = { _, _ -> },
                    onRetryLoadApps = {},
                    onRequestRebind = {},
                    onOpenPermissionInfo = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNode(hasScrollToIndexAction())
            .performScrollToNode(hasText("Memuat daftar aplikasi\u2026"))
        composeRule.onNodeWithText("Memuat daftar aplikasi\u2026").assertIsDisplayed()
    }

    @Test
    fun settingsErrorState_rendersToggleErrorAndRetryAction() {
        var retryClicked = false

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = false) {
                SettingsScreen(
                    uiState = SettingsUiState(
                        listenerStatus = ListenerConnectionStatus.CONNECTED,
                        enabledCount = 0,
                        toggleError = "Gagal menyimpan pilihan aplikasi. Coba lagi.",
                        sources = SourcesContentState.Error("Gagal memuat daftar aplikasi terpasang."),
                    ),
                    onSearchQueryChanged = {},
                    onToggleSource = { _, _ -> },
                    onRetryLoadApps = { retryClicked = true },
                    onRequestRebind = {},
                    onOpenPermissionInfo = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Gagal menyimpan pilihan aplikasi. Coba lagi.").assertIsDisplayed()
        composeRule.onNode(hasScrollToIndexAction())
            .performScrollToNode(hasText("Gagal memuat daftar aplikasi terpasang."))
        composeRule.onNodeWithText("Gagal memuat daftar aplikasi terpasang.").assertIsDisplayed()
        composeRule.onNodeWithText("Coba lagi").performScrollTo().performClick()
        assertTrue(retryClicked)
    }

    @Test
    fun settingsEmptySearchState_clearsQueryOnButtonClick() {
        var latestQuery: String? = null

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = false) {
                SettingsScreen(
                    uiState = SettingsUiState(
                        listenerStatus = ListenerConnectionStatus.CONNECTED,
                        searchQuery = "tidak-ada",
                        enabledCount = 1,
                        sources = SourcesContentState.Ready(emptyList()),
                    ),
                    onSearchQueryChanged = { latestQuery = it },
                    onToggleSource = { _, _ -> },
                    onRetryLoadApps = {},
                    onRequestRebind = {},
                    onOpenPermissionInfo = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNode(hasScrollToIndexAction())
            .performScrollToNode(hasText("Tidak ada aplikasi yang cocok dengan pencarian."))
        composeRule.onNodeWithText("Hapus pencarian").performScrollTo().performClick()
        assertEquals("", latestQuery)
    }

    @Test
    fun notificationPermissionInfoScreen_displaysFigmaSectionsAndInvokesActions() {
        var openSettings = false
        var openAppInfo = false
        var backClicked = false

        composeRule.setContent {
            PengeluarankuTheme(darkTheme = false) {
                NotificationPermissionInfoScreen(
                    onOpenNotificationSettings = { openSettings = true },
                    onOpenAppInfo = { openAppInfo = true },
                    onBack = { backClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Akses notifikasi").assertIsDisplayed()
        composeRule.onNodeWithText("Yang dibaca").assertIsDisplayed()
        composeRule.onNodeWithText("Yang disimpan & Privasi").assertIsDisplayed()
        composeRule.onNodeWithText("Jika izin terkunci di Android 13+").assertIsDisplayed()

        composeRule.onNodeWithText("Buka Akses Notifikasi").performScrollTo().performClick()
        assertTrue(openSettings)

        composeRule.onNodeWithText("Buka Info Aplikasi").performScrollTo().performClick()
        assertTrue(openAppInfo)

        composeRule.onNodeWithContentDescription("Kembali").performClick()
        assertTrue(backClicked)
    }
}
