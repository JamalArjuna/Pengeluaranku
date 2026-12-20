package id.jamalarjuna.pengeluaranku.ui.components

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

private data class CatalogIconEntry(
    val name: String,
    @DrawableRes val resId: Int,
)

private data class ComponentCatalogSample(
    val monthLabel: String,
    val expenseMerchant: String,
    val incomeMerchant: String,
    val transferMerchant: String,
    val pendingMerchant: String,
)

private class ComponentCatalogProvider : PreviewParameterProvider<ComponentCatalogSample> {
    override val values = sequenceOf(
        ComponentCatalogSample(
            monthLabel = "Desember 2026",
            expenseMerchant = "Kopi Kenangan",
            incomeMerchant = "Gaji · BCA",
            transferMerchant = "Top up GoPay",
            pendingMerchant = "Indomaret Kemang",
        ),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComponentCatalogContent(
    sample: ComponentCatalogSample,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    val allIcons = listOf(
        CatalogIconEntry("Home", R.drawable.ic_home),
        CatalogIconEntry("List", R.drawable.ic_list),
        CatalogIconEntry("Insight", R.drawable.ic_insight),
        CatalogIconEntry("Settings", R.drawable.ic_settings),
        CatalogIconEntry("Scan", R.drawable.ic_scan),
        CatalogIconEntry("Bell", R.drawable.ic_bell),
        CatalogIconEntry("Search", R.drawable.ic_search),
        CatalogIconEntry("Plus", R.drawable.ic_plus),
        CatalogIconEntry("Check", R.drawable.ic_check),
        CatalogIconEntry("Alert", R.drawable.ic_alert),
        CatalogIconEntry("Shield", R.drawable.ic_shield),
        CatalogIconEntry("ChevronRight", R.drawable.ic_chevron_right),
        CatalogIconEntry("Back", R.drawable.ic_back),
        CatalogIconEntry("Edit", R.drawable.ic_edit),
        CatalogIconEntry("Gallery", R.drawable.ic_gallery),
        CatalogIconEntry("Close", R.drawable.ic_close),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgBase)
            .verticalScroll(rememberScrollState())
            .padding(Spacing.space20),
        verticalArrangement = Arrangement.spacedBy(Spacing.space24),
    ) {
        Text(
            text = "Pengeluaranku · Component Catalog",
            style = type.titleLarge,
            color = colors.textPrimary,
        )

        // 1. 16 Ikon (24 dp, 1.75 px outline)
        CatalogSection(title = "1. Icons (16)") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                allIcons.forEach { entry ->
                    Column(
                        modifier = Modifier
                            .clip(AppShapes.radius12)
                            .background(colors.bgSurface)
                            .border(1.dp, colors.borderSubtle, AppShapes.radius12)
                            .padding(Spacing.space8),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                    ) {
                        Icon(
                            painter = painterResource(entry.resId),
                            contentDescription = entry.name,
                            modifier = Modifier.size(24.dp),
                            tint = colors.textPrimary,
                        )
                        Text(
                            text = entry.name,
                            style = type.label,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        }

        // 2. Button (9 varian)
        CatalogSection(title = "2. Button (9 varian)") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                AppButton("Simpan transaksi", onClick = {}, variant = AppButtonVariant.Primary)
                AppButton("Simpan transaksi", onClick = {}, variant = AppButtonVariant.Primary, forcedPressed = true)
                AppButton("Simpan transaksi", onClick = {}, variant = AppButtonVariant.Primary, enabled = false)
                AppButton("Ubah detail", onClick = {}, variant = AppButtonVariant.Secondary)
                AppButton("Ubah detail", onClick = {}, variant = AppButtonVariant.Secondary, forcedPressed = true)
                AppButton("Scan struk", onClick = {}, variant = AppButtonVariant.Volt)
                AppButton("Scan struk", onClick = {}, variant = AppButtonVariant.Volt, forcedPressed = true)
                AppButton("Nanti saja", onClick = {}, variant = AppButtonVariant.Ghost)
                AppButton("Buang transaksi", onClick = {}, variant = AppButtonVariant.Destructive)
            }
        }

        // 3. Chip (3), Badge/Source (3), Badge/Status (4)
        CatalogSection(title = "3. Chip (3), Badge/Source (3), Badge/Status (4)") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                AppChip("Semua kategori", selected = false, onClick = {})
                AppChip(sample.monthLabel, selected = true, onClick = {})
                AppChip("Nonaktif", selected = false, enabled = false, onClick = {})
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                BadgeSource(SourceBadgeType.Notifikasi)
                BadgeSource(SourceBadgeType.OCR)
                BadgeSource(SourceBadgeType.Manual)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                BadgeStatus(StatusBadgeType.PerluDicek)
                BadgeStatus(StatusBadgeType.MungkinDobel)
                BadgeStatus(StatusBadgeType.Aktif)
                BadgeStatus(StatusBadgeType.Nonaktif)
            }
        }

        // 4. InputField (5 state)
        CatalogSection(title = "4. InputField (5 state)") {
            AppInputField(
                label = "Merchant / Toko",
                value = sample.pendingMerchant,
                onValueChange = {},
                helperText = "Terisi otomatis dari struk",
                state = InputFieldState.Default,
            )
            AppInputField(
                label = "Nominal (Rp)",
                value = "Rp 68.500",
                onValueChange = {},
                helperText = "Tanpa desimal, rupiah utuh",
                state = InputFieldState.Focused,
            )
            AppInputField(
                label = "Kategori · Perlu dicek",
                value = "Belanja (dugaan OCR)",
                onValueChange = {},
                helperText = "OCR kurang yakin, pastikan kategori sudah tepat",
                state = InputFieldState.Uncertain,
            )
            AppInputField(
                label = "Nominal (Rp)",
                value = "",
                placeholder = "Isi nominal transaksi",
                onValueChange = {},
                helperText = "Total tidak terbaca dari struk, isi nominal di sini",
                state = InputFieldState.Error,
            )
            AppInputField(
                label = "Sumber pencatatan",
                value = "Otomatis dari Notifikasi",
                onValueChange = {},
                helperText = "Tidak dapat diubah",
                state = InputFieldState.Disabled,
            )
        }

        // 5. TransactionRow (4 tipe)
        CatalogSection(title = "5. TransactionRow (4 tipe)") {
            Column(
                modifier = Modifier
                    .clip(AppShapes.radius16)
                    .border(1.dp, colors.borderSubtle, AppShapes.radius16),
            ) {
                TransactionRow(
                    type = TransactionRowType.Expense,
                    merchant = sample.expenseMerchant,
                    meta = "Makan · 09:14",
                    amount = 28_000L,
                    avatarLabel = "MK",
                    onClick = {},
                )
                TransactionRow(
                    type = TransactionRowType.Income,
                    merchant = sample.incomeMerchant,
                    meta = "Masuk · 08:05",
                    amount = 8_500_000L,
                    onClick = {},
                )
                TransactionRow(
                    type = TransactionRowType.Transfer,
                    merchant = sample.transferMerchant,
                    meta = "Transfer · 12:30",
                    amount = 500_000L,
                    onClick = {},
                )
                TransactionRow(
                    type = TransactionRowType.Pending,
                    merchant = sample.pendingMerchant,
                    meta = "14:22",
                    amount = 68_500L,
                    showDivider = false,
                    onClick = {},
                )
            }
        }

        // 6. SettingRow (5 tipe)
        CatalogSection(title = "6. SettingRow (5 tipe)") {
            Column(
                modifier = Modifier
                    .clip(AppShapes.radius16)
                    .border(1.dp, colors.borderSubtle, AppShapes.radius16),
            ) {
                SettingRow(
                    title = "Aplikasi sumber",
                    subtitle = "BCA, GoPay, DANA, OVO",
                    type = SettingRowType.Navigation(value = "4 aktif"),
                    onClick = {},
                )
                SettingRow(
                    title = "Deteksi otomatis notifikasi",
                    subtitle = "Hanya membaca aplikasi yang dicentang",
                    type = SettingRowType.Toggle(checked = true, onCheckedChange = {}),
                )
                SettingRow(
                    title = "Notifikasi ringkas",
                    subtitle = "Nonaktif saat ini",
                    type = SettingRowType.Toggle(checked = false, onCheckedChange = {}),
                )
                SettingRow(
                    title = "Akses notifikasi",
                    subtitle = "Listener tersambung di perangkat",
                    type = SettingRowType.StatusActive(),
                )
                SettingRow(
                    title = "Akses notifikasi",
                    subtitle = "Ketuk untuk mengaktifkan izin sistem",
                    type = SettingRowType.StatusWarning(),
                    showDivider = false,
                    onClick = {},
                )
            }
        }

        // 7. SourceAppRow (2 state)
        CatalogSection(title = "7. SourceAppRow (2 state)") {
            Column(
                modifier = Modifier
                    .clip(AppShapes.radius16)
                    .border(1.dp, colors.borderSubtle, AppShapes.radius16),
            ) {
                SourceAppRow(
                    appName = "BCA mobile",
                    meta = "com.bca · parser khusus",
                    checked = true,
                    onCheckedChange = {},
                )
                SourceAppRow(
                    appName = "ShopeePay",
                    meta = "com.shopee.id · parser umum",
                    checked = false,
                    onCheckedChange = {},
                    showDivider = false,
                )
            }
        }

        // 8. Banner, FAB, StatusBar, TopBar, HeroCard
        CatalogSection(title = "8. Banner, FAB, StatusBar, TopBar, HeroCard") {
            PendingQueueBanner(
                title = "2 transaksi perlu dicek",
                subtitle = "Konfirmasi nominal atau kategori sebelum masuk laporan",
                onClick = {},
            )
            TambahFab(onClick = {})
            StatusBarSpecimenRow(AppStatusBarStyle.Light, "StatusBar · Light")
            StatusBarSpecimenRow(AppStatusBarStyle.Dark, "StatusBar · Dark")
            StatusBarSpecimenRow(AppStatusBarStyle.OnForest, "StatusBar · OnForest")
            HomeMonthTopBar(
                monthLabel = sample.monthLabel,
                onPreviousMonth = {},
                onNextMonth = {},
                onSettingsClick = {},
                canGoNextMonth = false,
            )
            SubScreenTopBar(
                title = "Perlu dicek",
                navigationIcon = SubScreenNavigationIcon.Back,
                onNavigationClick = {},
            )
            SubScreenTopBar(
                title = "Tambah transaksi",
                navigationIcon = SubScreenNavigationIcon.Close,
                onNavigationClick = {},
            )
            ForestHeroCard(
                periodLabel = "Total keluar · Des 2026",
                transactionCountLabel = "14 transaksi",
                totalExpense = 2_845_000L,
                comparisonNote = "Tercatat otomatis dari notifikasi, OCR struk, dan manual",
                totalIncome = 8_500_000L,
                netBalance = 5_655_000L,
            )
        }

        // 9. Brand/Mark, Brand/SplashLockup & HomeLoadingSkeleton
        CatalogSection(title = "9. Brand & Skeleton Loading") {
            BrandMark()
            BrandSplashLockup(modifier = Modifier.fillMaxWidth())
            HomeLoadingSkeleton()
        }
    }
}

@Composable
private fun CatalogSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.space12)) {
        Text(
            text = title,
            style = AppTheme.type.titleMedium,
            color = AppTheme.colors.textPrimary,
        )
        content()
    }
}

@Composable
private fun StatusBarSpecimenRow(
    style: AppStatusBarStyle,
    label: String,
) {
    val colors = AppTheme.colors
    val (bg, fg) = when (style) {
        AppStatusBarStyle.Light -> colors.bgBase to colors.textPrimary
        AppStatusBarStyle.Dark -> colors.brandForest to colors.textOnForest
        AppStatusBarStyle.OnForest -> colors.brandHero to colors.textOnHero
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(AppShapes.radius8)
            .background(bg)
            .border(1.dp, colors.borderSubtle, AppShapes.radius8)
            .padding(horizontal = Spacing.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = AppTheme.type.label, color = fg)
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space4),
        ) {
            Box(Modifier.width(3.dp).height(8.dp).clip(AppShapes.radius8).background(fg))
            Box(Modifier.width(3.dp).height(10.dp).clip(AppShapes.radius8).background(fg))
            Box(Modifier.width(3.dp).height(12.dp).clip(AppShapes.radius8).background(fg))
            Box(Modifier.width(18.dp).height(10.dp).border(1.dp, fg, AppShapes.radius8))
        }
    }
}

@Preview(
    name = "ComponentCatalog Light",
    showBackground = true,
    widthDp = 412,
    heightDp = 3200,
)
@Preview(
    name = "ComponentCatalog Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 3200,
)
@Preview(
    name = "ComponentCatalog 1.3x",
    showBackground = true,
    fontScale = 1.3f,
    widthDp = 412,
    heightDp = 3600,
)
@Composable
private fun ComponentCatalog(
    @PreviewParameter(ComponentCatalogProvider::class) sample: ComponentCatalogSample,
) {
    AppTheme {
        Surface(color = AppTheme.colors.bgBase) {
            ComponentCatalogContent(sample = sample)
        }
    }
}
