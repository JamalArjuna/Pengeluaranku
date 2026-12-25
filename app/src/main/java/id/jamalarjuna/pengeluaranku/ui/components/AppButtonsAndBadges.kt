package id.jamalarjuna.pengeluaranku.ui.components

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

enum class AppButtonVariant {
    Primary,
    Secondary,
    Volt,
    Ghost,
    Destructive,
}

enum class SourceBadgeType {
    Notifikasi,
    OCR,
    Manual,
}

enum class StatusBadgeType {
    PerluDicek,
    MungkinDobel,
    Aktif,
    Nonaktif,
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Primary,
    enabled: Boolean = true,
    @DrawableRes leadingIconRes: Int? = null,
    forcedPressed: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = Spacing.space20, vertical = Spacing.space12),
) {
    val colors = AppTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressed = enabled && (isPressed || forcedPressed)

    val containerColor = when {
        !enabled -> colors.bgSubtle
        variant == AppButtonVariant.Primary && pressed -> colors.brandForestSoft
        variant == AppButtonVariant.Primary -> colors.brandForest
        variant == AppButtonVariant.Secondary && pressed -> colors.bgSubtle
        variant == AppButtonVariant.Secondary -> colors.bgSurface
        variant == AppButtonVariant.Volt && pressed -> colors.accentVoltSoft
        variant == AppButtonVariant.Volt -> colors.accentVolt
        variant == AppButtonVariant.Ghost && pressed -> colors.bgSubtle
        variant == AppButtonVariant.Ghost -> Color.Transparent
        variant == AppButtonVariant.Destructive -> colors.stateExpenseTint
        else -> colors.brandForest
    }

    val contentColor = when {
        !enabled -> colors.textDisabled
        variant == AppButtonVariant.Primary -> colors.textOnForest
        variant == AppButtonVariant.Secondary -> colors.textPrimary
        variant == AppButtonVariant.Volt -> colors.accentOnVolt
        variant == AppButtonVariant.Ghost -> colors.brandForest
        variant == AppButtonVariant.Destructive -> colors.stateExpense
        else -> colors.textOnForest
    }

    val borderStroke = if (enabled && variant == AppButtonVariant.Secondary) {
        BorderStroke(1.dp, colors.borderSubtle)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = Spacing.space48, minHeight = Spacing.space48)
            .clip(AppShapes.radius16)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                onClick = onClick,
            ),
        shape = AppShapes.radius16,
        color = containerColor,
        contentColor = contentColor,
        border = borderStroke,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(Spacing.space8, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIconRes != null) {
                Icon(
                    painter = painterResource(leadingIconRes),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = contentColor,
                )
            }
            val isLargeFont = LocalDensity.current.fontScale >= 1.5f
            Text(
                text = text,
                style = AppTheme.type.bodyLarge,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = if (isLargeFont) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun AppChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedContainerColor: Color = AppTheme.colors.brandForest,
    selectedContentColor: Color = AppTheme.colors.textOnForest,
) {
    val colors = AppTheme.colors
    val containerColor = when {
        !enabled -> colors.bgSubtle
        selected -> selectedContainerColor
        else -> colors.bgSubtle
    }
    val contentColor = when {
        !enabled -> colors.textDisabled
        selected -> selectedContentColor
        else -> colors.textPrimary
    }

    // Area sentuh minimal 48 dp, permukaan visual chip tetap tinggi 36 dp sesuai Figma
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = Spacing.space48, minHeight = Spacing.space48)
            .semantics { this.selected = selected }
            .clickable(
                enabled = enabled,
                role = Role.Checkbox,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .clip(AppShapes.radius12)
                .background(containerColor)
                .padding(horizontal = Spacing.space16, vertical = Spacing.space8),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = AppTheme.type.label,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun BadgeSource(
    source: SourceBadgeType,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val (bg, fg, labelRes) = when (source) {
        SourceBadgeType.Notifikasi -> Triple(
            colors.brandPrimaryContainer,
            colors.brandOnPrimaryContainer,
            R.string.badge_source_notification,
        )
        SourceBadgeType.OCR -> Triple(
            colors.categoryPendidikanTint,
            colors.categoryPendidikan,
            R.string.badge_source_ocr,
        )
        SourceBadgeType.Manual -> Triple(
            colors.bgSubtle,
            colors.textSecondary,
            R.string.badge_source_manual,
        )
    }

    BadgePill(
        text = stringResource(labelRes),
        containerColor = bg,
        contentColor = fg,
        modifier = modifier,
    )
}

@Composable
fun BadgeStatus(
    status: StatusBadgeType,
    modifier: Modifier = Modifier,
    labelOverride: String? = null,
    useWarningTone: Boolean = false,
    useErrorTone: Boolean = false,
) {
    val colors = AppTheme.colors
    val (bg, fg, labelRes) = when (status) {
        StatusBadgeType.PerluDicek -> Triple(
            colors.stateWarningTint,
            colors.stateWarningDark,
            R.string.badge_status_pending,
        )
        StatusBadgeType.MungkinDobel -> Triple(
            colors.stateExpenseTint,
            colors.stateExpense,
            R.string.badge_status_duplicate,
        )
        StatusBadgeType.Aktif -> Triple(
            colors.stateIncomeTint,
            colors.stateIncome,
            R.string.badge_status_active,
        )
        StatusBadgeType.Nonaktif -> when {
            useErrorTone -> Triple(
                colors.stateExpenseTint,
                colors.stateExpense,
                R.string.badge_status_inactive,
            )
            useWarningTone -> Triple(
                colors.stateWarningTint,
                colors.stateWarningDark,
                R.string.badge_status_inactive,
            )
            else -> Triple(
                colors.bgSubtle,
                colors.textSecondary,
                R.string.badge_status_inactive,
            )
        }
    }

    BadgePill(
        text = labelOverride ?: stringResource(labelRes),
        containerColor = bg,
        contentColor = fg,
        modifier = modifier,
    )
}

@Composable
private fun BadgePill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(AppShapes.radius8)
            .background(containerColor)
            .padding(horizontal = Spacing.space8, vertical = Spacing.space4),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = AppTheme.type.label,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private data class ButtonPreviewSample(
    val primaryLabel: String,
    val secondaryLabel: String,
    val voltLabel: String,
    val ghostLabel: String,
    val destructiveLabel: String,
)

private class ButtonPreviewProvider : PreviewParameterProvider<ButtonPreviewSample> {
    override val values = sequenceOf(
        ButtonPreviewSample(
            primaryLabel = "Simpan transaksi",
            secondaryLabel = "Ubah detail",
            voltLabel = "Scan struk",
            ghostLabel = "Nanti saja",
            destructiveLabel = "Buang transaksi",
        ),
    )
}

@Preview(name = "Buttons & Badges Light", showBackground = true)
@Preview(name = "Buttons & Badges Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Buttons & Badges 1.3x", showBackground = true, fontScale = 1.3f)
@Composable
private fun ButtonsAndBadgesPreview(
    @PreviewParameter(ButtonPreviewProvider::class) sample: ButtonPreviewSample,
) {
    AppTheme {
        Column(
            modifier = Modifier
                .background(AppTheme.colors.bgBase)
                .padding(Spacing.space16),
            verticalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                AppButton(sample.primaryLabel, onClick = {}, variant = AppButtonVariant.Primary)
                AppButton(sample.primaryLabel, onClick = {}, variant = AppButtonVariant.Primary, forcedPressed = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                AppButton(sample.primaryLabel, onClick = {}, variant = AppButtonVariant.Primary, enabled = false)
                AppButton(sample.secondaryLabel, onClick = {}, variant = AppButtonVariant.Secondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                AppButton(sample.voltLabel, onClick = {}, variant = AppButtonVariant.Volt)
                AppButton(sample.ghostLabel, onClick = {}, variant = AppButtonVariant.Ghost)
            }
            AppButton(sample.destructiveLabel, onClick = {}, variant = AppButtonVariant.Destructive)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                AppChip("Semua kategori", selected = false, onClick = {})
                AppChip("Desember 2026", selected = true, onClick = {})
                AppChip("Nonaktif", selected = false, enabled = false, onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                BadgeSource(SourceBadgeType.Notifikasi)
                BadgeSource(SourceBadgeType.OCR)
                BadgeSource(SourceBadgeType.Manual)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                BadgeStatus(StatusBadgeType.PerluDicek)
                BadgeStatus(StatusBadgeType.MungkinDobel)
                BadgeStatus(StatusBadgeType.Aktif)
                BadgeStatus(StatusBadgeType.Nonaktif)
            }
        }
    }
}
