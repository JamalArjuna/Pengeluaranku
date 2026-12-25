package id.jamalarjuna.pengeluaranku.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.ui.theme.AppElevation
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

enum class SubScreenNavigationIcon {
    Back,
    Close,
}

@Composable
fun PendingQueueBanner(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Spacing.space48)
            .clip(AppShapes.radius16)
            .background(colors.stateWarningTint)
            .border(1.dp, colors.stateWarningBorder, AppShapes.radius16)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alert),
            contentDescription = stringResource(R.string.cd_pending_alert),
            modifier = Modifier.size(24.dp),
            tint = colors.stateWarningDark,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.space4),
        ) {
            Text(
                text = title,
                style = AppTheme.type.bodyLarge,
                color = colors.stateWarningDark,
            )
            Text(
                text = subtitle,
                style = AppTheme.type.label,
                color = colors.stateWarningDark,
            )
        }
    }
}

@Composable
fun TambahFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.fab_add_label),
) {
    val colors = AppTheme.colors
    val fabElevation = AppElevation.fab
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = Spacing.space48, minHeight = 52.dp)
            .shadow(
                elevation = fabElevation.elevation,
                shape = AppShapes.radiusPill,
                ambientColor = fabElevation.shadowColor,
                spotColor = fabElevation.shadowColor,
            )
            .clip(AppShapes.radiusPill)
            .background(colors.accentVolt)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                start = Spacing.space16,
                end = Spacing.space20,
                top = Spacing.space12,
                bottom = Spacing.space12,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = colors.accentOnVolt,
        )
        Text(
            text = label,
            style = AppTheme.type.bodySmall,
            color = colors.accentOnVolt,
            maxLines = 1,
        )
    }
}

@Composable
fun ForestHeroCard(
    periodLabel: String,
    transactionCountLabel: String,
    totalExpense: Long,
    comparisonNote: String,
    totalIncome: Long,
    netBalance: Long,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f
    val amountStyle = if (isLargeFont) type.titleLarge else type.displayAmount
    val summaryValueStyle = if (isLargeFont) type.bodySmall else type.bodyLarge

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.radius24)
            .background(colors.brandHero)
            .padding(if (isLargeFont) Spacing.space16 else Spacing.space20),
        verticalArrangement = Arrangement.spacedBy(if (isLargeFont) Spacing.space8 else Spacing.space12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = periodLabel,
                style = type.label,
                color = colors.textOnForestMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(AppShapes.radiusPill)
                    .background(colors.heroPill)
                    .padding(horizontal = Spacing.space12, vertical = Spacing.space4),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = transactionCountLabel,
                    style = type.label,
                    color = colors.textOnForestMuted,
                    maxLines = 1,
                )
            }
        }

        RupiahAmountText(
            amount = totalExpense,
            signMode = RupiahSignMode.ExpenseNegative,
            style = amountStyle,
            color = colors.textOnHero,
            maxLines = 2,
        )

        Text(
            text = comparisonNote,
            style = type.label,
            color = colors.textOnForestMuted,
            maxLines = if (isLargeFont) 1 else 2,
            overflow = TextOverflow.Ellipsis,
        )

        HorizontalDivider(thickness = 1.dp, color = colors.heroDivider)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space16),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = stringResource(R.string.hero_total_income_label),
                    style = type.label,
                    color = colors.textOnForestMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                RupiahAmountText(
                    amount = totalIncome,
                    signMode = RupiahSignMode.IncomePositive,
                    style = summaryValueStyle,
                    color = colors.textOnHero,
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(Spacing.space32)
                    .background(colors.heroDivider),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = stringResource(R.string.hero_net_balance_label),
                    style = type.label,
                    color = colors.textOnForestMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                RupiahAmountText(
                    amount = netBalance,
                    signMode = RupiahSignMode.Signed,
                    style = summaryValueStyle,
                    color = colors.textOnHero,
                )
            }
        }
    }
}

@Composable
fun HomeMonthTopBar(
    monthLabel: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    canGoNextMonth: Boolean = true,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgBase),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .padding(horizontal = Spacing.space4, vertical = Spacing.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space4),
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier.size(Spacing.space48),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.cd_previous_month),
                    modifier = Modifier.size(24.dp),
                    tint = colors.textPrimary,
                )
            }

            Text(
                text = monthLabel,
                style = AppTheme.type.bodyLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )

            IconButton(
                onClick = onNextMonth,
                enabled = canGoNextMonth,
                modifier = Modifier.size(Spacing.space48),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = stringResource(R.string.cd_next_month),
                    modifier = Modifier.size(24.dp),
                    tint = if (canGoNextMonth) colors.textPrimary else colors.textSecondary,
                )
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(Spacing.space48),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings),
                    contentDescription = stringResource(R.string.cd_settings),
                    modifier = Modifier.size(24.dp),
                    tint = colors.textPrimary,
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    navigationIcon: SubScreenNavigationIcon,
    onNavigationClick: () -> Unit,
    modifier: Modifier = Modifier,
    navigationEnabled: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = AppTheme.colors
    val (iconRes, cdRes) = when (navigationIcon) {
        SubScreenNavigationIcon.Back -> R.drawable.ic_back to R.string.cd_back
        SubScreenNavigationIcon.Close -> R.drawable.ic_close to R.string.cd_close
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgBase),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .padding(start = Spacing.space4, end = Spacing.space16, top = Spacing.space4, bottom = Spacing.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space4),
        ) {
            IconButton(
                onClick = onNavigationClick,
                enabled = navigationEnabled,
                modifier = Modifier.size(Spacing.space48),
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = stringResource(cdRes),
                    modifier = Modifier.size(24.dp),
                    tint = if (navigationEnabled) colors.textPrimary else colors.textDisabled,
                )
            }

            Text(
                text = title,
                style = AppTheme.type.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )

            actions()
        }
        HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
    }
}

private data class ChromePreviewSample(
    val monthLabel: String,
    val pendingTitle: String,
    val pendingSubtitle: String,
    val periodLabel: String,
    val txCountLabel: String,
    val note: String,
)

private class ChromePreviewProvider : PreviewParameterProvider<ChromePreviewSample> {
    override val values = sequenceOf(
        ChromePreviewSample(
            monthLabel = "Desember 2026",
            pendingTitle = "2 transaksi perlu dicek",
            pendingSubtitle = "Konfirmasi nominal atau kategori sebelum masuk laporan",
            periodLabel = "Total keluar · Des 2026",
            txCountLabel = "14 transaksi",
            note = "Tercatat otomatis dari notifikasi, OCR struk, dan manual",
        ),
    )
}

@Preview(name = "Chrome & Hero Light", showBackground = true, widthDp = 360)
@Preview(name = "Chrome & Hero Dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Chrome & Hero 1.3x", showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun ChromeAndHeroPreview(
    @PreviewParameter(ChromePreviewProvider::class) sample: ChromePreviewSample,
) {
    AppTheme {
        Column(
            modifier = Modifier
                .background(AppTheme.colors.bgBase)
                .padding(Spacing.space16),
            verticalArrangement = Arrangement.spacedBy(Spacing.space16),
        ) {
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
                periodLabel = sample.periodLabel,
                transactionCountLabel = sample.txCountLabel,
                totalExpense = 2_845_000L,
                comparisonNote = sample.note,
                totalIncome = 8_500_000L,
                netBalance = 5_655_000L,
            )
            PendingQueueBanner(
                title = sample.pendingTitle,
                subtitle = sample.pendingSubtitle,
                onClick = {},
            )
            TambahFab(onClick = {})
        }
    }
}
