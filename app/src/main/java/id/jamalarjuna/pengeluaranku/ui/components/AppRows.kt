package id.jamalarjuna.pengeluaranku.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

enum class TransactionRowType {
    Expense,
    Income,
    Transfer,
    Pending,
}

sealed interface SettingRowType {
    data class Navigation(val value: String? = null) : SettingRowType
    data class Toggle(
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
    ) : SettingRowType
    data class StatusActive(val badgeLabel: String? = null) : SettingRowType
    data class StatusWarning(val badgeLabel: String? = null) : SettingRowType
}

@Composable
fun TransactionRow(
    type: TransactionRowType,
    merchant: String,
    meta: String,
    amount: Long,
    modifier: Modifier = Modifier,
    avatarLabel: String? = null,
    categoryContainerColor: Color? = null,
    categoryContentColor: Color? = null,
    sourceBadge: SourceBadgeType? = SourceBadgeType.Notifikasi,
    statusBadge: StatusBadgeType? = if (type == TransactionRowType.Pending) StatusBadgeType.PerluDicek else null,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f

    val avatarBg = when (type) {
        TransactionRowType.Expense -> categoryContainerColor ?: colors.categoryMakanTint
        TransactionRowType.Income -> colors.stateIncomeTint
        TransactionRowType.Transfer -> colors.bgSubtle
        TransactionRowType.Pending -> colors.stateWarningTint
    }

    val avatarFg = when (type) {
        TransactionRowType.Expense -> categoryContentColor ?: colors.categoryMakan
        TransactionRowType.Income -> colors.stateIncome
        TransactionRowType.Transfer -> colors.textSecondary
        TransactionRowType.Pending -> colors.stateWarningDark
    }

    val resolvedAvatarLabel = avatarLabel ?: when (type) {
        TransactionRowType.Expense -> merchant.take(2).uppercase()
        TransactionRowType.Income -> "+"
        TransactionRowType.Transfer -> "\u21C4"
        TransactionRowType.Pending -> "!"
    }

    val amountColor = when (type) {
        TransactionRowType.Expense -> colors.stateExpense
        TransactionRowType.Income -> colors.stateIncome
        TransactionRowType.Transfer -> colors.textSecondary
        TransactionRowType.Pending -> colors.textPrimary
    }

    val signMode = when (type) {
        TransactionRowType.Expense, TransactionRowType.Pending -> RupiahSignMode.ExpenseNegative
        TransactionRowType.Income -> RupiahSignMode.IncomePositive
        TransactionRowType.Transfer -> RupiahSignMode.Plain
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .let { base ->
                    if (onClick != null) base.clickable(role = Role.Button, onClick = onClick) else base
                }
                .padding(Spacing.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(AppShapes.radius12)
                    .background(avatarBg)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = resolvedAvatarLabel,
                    style = AppTheme.type.label,
                    color = avatarFg,
                    maxLines = 1,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = merchant,
                    style = AppTheme.type.bodyLarge,
                    color = colors.textPrimary,
                    maxLines = if (isLargeFont) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                ) {
                    Text(
                        text = meta,
                        style = AppTheme.type.label,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (statusBadge != null) {
                        BadgeStatus(status = statusBadge)
                    } else if (sourceBadge != null) {
                        BadgeSource(source = sourceBadge)
                    }
                }
            }

            RupiahAmountText(
                amount = amount,
                signMode = signMode,
                style = AppTheme.type.bodyLarge,
                color = amountColor,
            )
        }

        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String,
    type: SettingRowType,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors

    val rowInteractionModifier = when (type) {
        is SettingRowType.Toggle -> Modifier.toggleable(
            value = type.checked,
            role = Role.Switch,
            onValueChange = type.onCheckedChange,
        )
        else -> if (onClick != null) {
            Modifier.clickable(role = Role.Button, onClick = onClick)
        } else {
            Modifier
        }
    }

    val horizontalGap = if (type is SettingRowType.Navigation) Spacing.space8 else Spacing.space12

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .then(rowInteractionModifier)
                .padding(Spacing.space16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(horizontalGap),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = title,
                    style = AppTheme.type.bodyLarge,
                    color = colors.textPrimary,
                )
                Text(
                    text = subtitle,
                    style = AppTheme.type.label,
                    color = colors.textSecondary,
                )
            }

            when (type) {
                is SettingRowType.Navigation -> {
                    if (!type.value.isNullOrBlank()) {
                        Text(
                            text = type.value,
                            style = AppTheme.type.label,
                            color = colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = stringResource(R.string.cd_navigate_next),
                        modifier = Modifier.size(24.dp),
                        tint = colors.textSecondary,
                    )
                }
                is SettingRowType.Toggle -> {
                    SettingPillSwitch(checked = type.checked)
                }
                is SettingRowType.StatusActive -> {
                    BadgeStatus(
                        status = StatusBadgeType.Aktif,
                        labelOverride = type.badgeLabel,
                    )
                }
                is SettingRowType.StatusWarning -> {
                    BadgeStatus(
                        status = StatusBadgeType.Nonaktif,
                        labelOverride = type.badgeLabel,
                        useWarningTone = true,
                    )
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
        }
    }
}

@Composable
private fun SettingPillSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Box(
        modifier = modifier
            .width(46.dp)
            .height(26.dp)
            .clip(AppShapes.radiusPill)
            .background(if (checked) colors.brandForest else colors.textDisabled)
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(AppShapes.radiusPill)
                .background(colors.bgSurface),
        )
    }
}

@Composable
fun SourceAppRow(
    appName: String,
    meta: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = AppTheme.colors
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .toggleable(
                    value = checked,
                    role = Role.Checkbox,
                    onValueChange = onCheckedChange,
                )
                .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = appName,
                    style = AppTheme.type.bodyLarge,
                    color = colors.textPrimary,
                    maxLines = if (isLargeFont) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    style = AppTheme.type.label,
                    color = colors.textSecondary,
                    maxLines = if (isLargeFont) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(AppShapes.radius8)
                    .background(if (checked) colors.brandForest else colors.bgBase)
                    .let { base ->
                        if (!checked) {
                            base.border(1.5.dp, colors.borderSubtle, AppShapes.radius8)
                        } else {
                            base
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = stringResource(R.string.cd_checked),
                        modifier = Modifier.size(16.dp),
                        tint = colors.textOnForest,
                    )
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
        }
    }
}

private data class RowsPreviewSample(
    val expenseMerchant: String,
    val incomeMerchant: String,
    val transferMerchant: String,
    val pendingMerchant: String,
)

private class RowsPreviewProvider : PreviewParameterProvider<RowsPreviewSample> {
    override val values = sequenceOf(
        RowsPreviewSample(
            expenseMerchant = "Kopi Kenangan",
            incomeMerchant = "Gaji · BCA",
            transferMerchant = "Top up GoPay",
            pendingMerchant = "Indomaret Kemang",
        ),
    )
}

@Preview(name = "Rows Light", showBackground = true, widthDp = 360)
@Preview(name = "Rows Dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Rows 1.3x", showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun RowsPreview(
    @PreviewParameter(RowsPreviewProvider::class) sample: RowsPreviewSample,
) {
    AppTheme {
        Column(
            modifier = Modifier
                .background(AppTheme.colors.bgBase)
                .padding(Spacing.space16),
            verticalArrangement = Arrangement.spacedBy(Spacing.space16),
        ) {
            Column(modifier = Modifier.clip(AppShapes.radius16)) {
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

            Column(modifier = Modifier.clip(AppShapes.radius16)) {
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

            Column(modifier = Modifier.clip(AppShapes.radius16)) {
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
    }
}
