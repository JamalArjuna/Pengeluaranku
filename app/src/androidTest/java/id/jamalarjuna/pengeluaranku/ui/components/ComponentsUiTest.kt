package id.jamalarjuna.pengeluaranku.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ComponentsUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun interactiveComponents_clickToggleTypeAndMeetTouchTargets_inLightAndDark() {
        var buttonClicks by mutableIntStateOf(0)
        var chipSelected by mutableStateOf(false)
        var inputValue by mutableStateOf("")
        var rowClicks by mutableIntStateOf(0)
        var toggleChecked by mutableStateOf(false)
        var sourceChecked by mutableStateOf(false)
        var bannerClicks by mutableIntStateOf(0)
        var fabClicks by mutableIntStateOf(0)
        var prevClicks by mutableIntStateOf(0)
        var settingsClicks by mutableIntStateOf(0)
        var backClicks by mutableIntStateOf(0)
        var darkMode by mutableStateOf(false)

        composeRule.setContent {
            AppTheme(darkTheme = darkMode) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    HomeMonthTopBar(
                        monthLabel = "Desember 2026",
                        onPreviousMonth = { prevClicks++ },
                        onNextMonth = {},
                        onSettingsClick = { settingsClicks++ },
                    )
                    SubScreenTopBar(
                        title = "Perlu dicek",
                        navigationIcon = SubScreenNavigationIcon.Back,
                        onNavigationClick = { backClicks++ },
                    )
                    AppButton(
                        text = "Simpan transaksi",
                        onClick = { buttonClicks++ },
                        variant = AppButtonVariant.Primary,
                    )
                    AppChip(
                        label = "Makan",
                        selected = chipSelected,
                        onClick = { chipSelected = !chipSelected },
                    )
                    AppInputField(
                        label = "Merchant / Toko",
                        value = inputValue,
                        onValueChange = { inputValue = it },
                        placeholder = "Nama toko",
                    )
                    TransactionRow(
                        type = TransactionRowType.Expense,
                        merchant = "Kopi Kenangan",
                        meta = "Makan · 09:14",
                        amount = 28_000L,
                        onClick = { rowClicks++ },
                    )
                    SettingRow(
                        title = "Deteksi otomatis notifikasi",
                        subtitle = "Hanya membaca aplikasi yang dicentang",
                        type = SettingRowType.Toggle(
                            checked = toggleChecked,
                            onCheckedChange = { toggleChecked = it },
                        ),
                    )
                    SourceAppRow(
                        appName = "BCA mobile",
                        meta = "com.bca · parser khusus",
                        checked = sourceChecked,
                        onCheckedChange = { sourceChecked = it },
                    )
                    PendingQueueBanner(
                        title = "2 transaksi perlu dicek",
                        subtitle = "Konfirmasi nominal atau kategori sebelum masuk laporan",
                        onClick = { bannerClicks++ },
                    )
                    TambahFab(onClick = { fabClicks++ })
                    ForestHeroCard(
                        periodLabel = "Total keluar · Des 2026",
                        transactionCountLabel = "14 transaksi",
                        totalExpense = 2_845_000L,
                        comparisonNote = "Tercatat otomatis",
                        totalIncome = 8_500_000L,
                        netBalance = 5_655_000L,
                    )
                    BrandSplashLockup()
                    HomeLoadingSkeleton()
                }
            }
        }

        // Verify touch targets >= 48dp and accessible icons
        composeRule.onNodeWithContentDescription("Bulan sebelumnya")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithContentDescription("Pengaturan")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithContentDescription("Kembali")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        composeRule.onNodeWithText("Simpan transaksi")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithText("Makan")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithText("Nama toko")
            .performScrollTo()
            .performTextInput("Warung Bu Sari")
        composeRule.onNodeWithText("Kopi Kenangan")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("Deteksi otomatis notifikasi")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("BCA mobile")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("2 transaksi perlu dicek")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("Tambah")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        // Verify non-interactive visual components render cleanly
        composeRule.onNodeWithText("-Rp 2.845.000").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pengeluaranku").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Memuat transaksi\u2026").performScrollTo().assertIsDisplayed()

        // Switch to Dark theme and confirm no crash and elements stay displayed
        composeRule.runOnUiThread { darkMode = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Memuat transaksi\u2026").assertIsDisplayed()

        assertEquals(1, prevClicks)
        assertEquals(1, settingsClicks)
        assertEquals(1, backClicks)
        assertEquals(1, buttonClicks)
        assertTrue(chipSelected)
        assertEquals("Warung Bu Sari", inputValue)
        assertEquals(1, rowClicks)
        assertTrue(toggleChecked)
        assertTrue(sourceChecked)
        assertEquals(1, bannerClicks)
        assertEquals(1, fabClicks)
    }
}
