package id.jamalarjuna.pengeluaranku.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val colors = AppTheme.colors
    val scale = size / 64.dp
    Row(
        modifier = modifier
            .size(size)
            .clip(AppShapes.radius24)
            .background(colors.heroPill)
            .border(1.dp, colors.heroDivider, AppShapes.radius24)
            .clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp * scale, Alignment.CenterHorizontally),
    ) {
        Box(
            modifier = Modifier
                .size(14.dp * scale)
                .clip(AppShapes.radiusPill)
                .background(colors.accentVolt),
        )
        Box(
            modifier = Modifier
                .width(8.dp * scale)
                .height(28.dp * scale)
                .clip(AppShapes.radiusPill)
                .background(colors.textOnHero),
        )
    }
}

@Composable
fun BrandSplashLockup(
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.app_name),
    tagline: String = stringResource(R.string.brand_tagline),
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .clip(AppShapes.radius24)
            .background(colors.brandHero)
            .padding(horizontal = Spacing.space32, vertical = Spacing.space24),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.space20),
    ) {
        BrandMark()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.space8),
        ) {
            Text(
                text = title,
                style = AppTheme.type.titleLarge,
                color = colors.textOnHero,
                textAlign = TextAlign.Center,
            )
            Text(
                text = tagline,
                style = AppTheme.type.bodySmall,
                color = colors.textOnForestMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun HomeLoadingSkeleton(
    modifier: Modifier = Modifier,
    loadingLabel: String = stringResource(R.string.loading_transactions),
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.space16),
    ) {
        // Hero card skeleton (08_Home_Loading)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius24)
                .background(colors.bgSurface)
                .border(1.dp, colors.borderSubtle, AppShapes.radius24)
                .padding(Spacing.space20)
                .clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            SkeletonBar(width = 140.dp, height = 12.dp, color = colors.borderSubtle)
            SkeletonBar(
                width = 220.dp,
                height = 36.dp,
                color = colors.borderSubtle,
                shape = AppShapes.radius12,
            )
            SkeletonBar(width = 240.dp, height = 12.dp, color = colors.bgSubtle)
            HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(AppShapes.radius8)
                        .background(colors.bgSubtle),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(AppShapes.radius8)
                        .background(colors.bgSubtle),
                )
            }
        }

        // Category summary skeleton
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius16)
                .background(colors.bgSurface)
                .border(1.dp, colors.borderSubtle, AppShapes.radius16)
                .padding(Spacing.space16)
                .clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            SkeletonBar(width = 120.dp, height = 12.dp, color = colors.bgSubtle)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(AppShapes.radius8)
                    .background(colors.borderSubtle),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(AppShapes.radius8)
                    .background(colors.bgSubtle),
            )
        }

        // Transaction list skeleton (2 rows)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius16)
                .background(colors.bgSurface)
                .border(1.dp, colors.borderSubtle, AppShapes.radius16)
                .clearAndSetSemantics {},
        ) {
            SkeletonTransactionRow(
                titleWidth = 128.dp,
                subtitleWidth = 84.dp,
                amountWidth = 64.dp,
                showDivider = true,
            )
            SkeletonTransactionRow(
                titleWidth = 104.dp,
                subtitleWidth = 72.dp,
                amountWidth = 56.dp,
                showDivider = false,
            )
        }

        Text(
            text = loadingLabel,
            style = AppTheme.type.label,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SkeletonBar(
    width: Dp,
    height: Dp,
    color: androidx.compose.ui.graphics.Color,
    shape: androidx.compose.ui.graphics.Shape = AppShapes.radius8,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(shape)
            .background(color),
    )
}

@Composable
private fun SkeletonTransactionRow(
    titleWidth: Dp,
    subtitleWidth: Dp,
    amountWidth: Dp,
    showDivider: Boolean,
) {
    val colors = AppTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(AppShapes.radius12)
                    .background(colors.bgSubtle),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                SkeletonBar(width = titleWidth, height = 12.dp, color = colors.borderSubtle)
                SkeletonBar(width = subtitleWidth, height = 10.dp, color = colors.bgSubtle)
            }
            SkeletonBar(width = amountWidth, height = 12.dp, color = colors.borderSubtle)
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
        }
    }
}

@Preview(name = "Brand & Skeleton Light", showBackground = true, widthDp = 360)
@Preview(name = "Brand & Skeleton Dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Brand & Skeleton 1.3x", showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun BrandAndSkeletonPreview() {
    AppTheme {
        Column(
            modifier = Modifier
                .background(AppTheme.colors.bgBase)
                .padding(Spacing.space20),
            verticalArrangement = Arrangement.spacedBy(Spacing.space20),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandMark()
            BrandSplashLockup(modifier = Modifier.fillMaxWidth())
            HomeLoadingSkeleton()
        }
    }
}
