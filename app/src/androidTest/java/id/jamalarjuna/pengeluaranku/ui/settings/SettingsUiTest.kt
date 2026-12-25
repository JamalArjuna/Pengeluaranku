package id.jamalarjuna.pengeluaranku.ui.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsScreen_isUsableAt200PercentFontScaleAndDarkMode() {
        var permissionInfoClicked = false
        var toggledPkg: String? = null
        var toggledValue: Boolean? = null

        val uiState = SettingsUiState(
            listenerStatus = ListenerConnectionStatus.PERMISSION_DENIED,
            searchQuery = "",
            enabledCount = 1,
            sources = SourcesContentState.Ready(
                apps = listOf(
                    NotificationSourceApp(
                        packageName = "com.android.shell",
                        label = "Shell (uji debug)",
                        isEnabled = false,
                        isDebugOnly = true,
                    ),
                    NotificationSourceApp(
                        packageName = "sintetis.contoh",
                        label = "Aplikasi Contoh",
                        isEnabled = true,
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
                    SettingsScreen(
                        uiState = uiState,
                        onSearchQueryChanged = {},
                        onToggleSource = { pkg, enabled ->
                            toggledPkg = pkg
                            toggledValue = enabled
                        },
                        onRetryLoadApps = {},
                        onRequestRebind = {},
                        onOpenPermissionInfo = { permissionInfoClicked = true },
                        onBack = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Pengaturan").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Kembali").assertIsDisplayed()
        composeRule.onNodeWithText("Belum aktif").assertIsDisplayed()
        composeRule.onNodeWithText("Aktifkan akses notifikasi").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(permissionInfoClicked)

        composeRule.onNode(hasScrollToIndexAction())
            .performScrollToNode(hasText("Shell (uji debug)"))
        composeRule.onNodeWithText("Shell (uji debug)").assertIsDisplayed().performClick()
        assertEquals("com.android.shell", toggledPkg)
        assertEquals(true, toggledValue)
    }

    @Test
    fun notificationPermissionInfoScreen_isUsableAt200PercentFontScaleAndDarkMode() {
        var openSettingsClicked = false
        var openAppInfoClicked = false

        composeRule.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = current.density, fontScale = 2.0f),
            ) {
                PengeluarankuTheme(darkTheme = true) {
                    NotificationPermissionInfoScreen(
                        onOpenNotificationSettings = { openSettingsClicked = true },
                        onOpenAppInfo = { openAppInfoClicked = true },
                        onBack = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Akses notifikasi").assertIsDisplayed()
        composeRule.onNodeWithText("Yang dibaca").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Yang disimpan & Privasi").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Jika izin terkunci di Android 13+").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Buka Akses Notifikasi").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(openSettingsClicked)

        composeRule.onNodeWithText("Buka Info Aplikasi").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(openAppInfoClicked)
    }
}
