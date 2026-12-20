package id.jamalarjuna.pengeluaranku.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private data class ThemeSpecimenData(
    val displayAmount: String,
    val titleLarge: String,
    val titleMedium: String,
    val bodyLarge: String,
    val bodySmall: String,
    val label: String,
)

private class ThemeSpecimenProvider : PreviewParameterProvider<ThemeSpecimenData> {
    override val values: Sequence<ThemeSpecimenData> = sequenceOf(
        ThemeSpecimenData(
            displayAmount = "Rp 2.845.000",
            titleLarge = "Pengeluaran Desember 2026",
            titleMedium = "Ringkasan per kategori · Rp 640.000",
            bodyLarge = "Kopi Kenangan Kemang · -Rp 28.000",
            bodySmall = "Makan · 09:14 · Terdeteksi otomatis dari notifikasi GoPay",
            label = "PERLU DICEK · NOTIFIKASI · DESEMBER 2026",
        ),
    )
}

private data class SwatchItem(
    val name: String,
    val color: Color,
    val borderColor: Color? = null,
)

private data class CategorySwatchItem(
    val name: String,
    val accent: Color,
    val tint: Color,
)

@Composable
private fun ThemeStyleGuideContent(
    specimen: ThemeSpecimenData,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgBase)
            .verticalScroll(rememberScrollState())
            .padding(Spacing.space20),
        verticalArrangement = Arrangement.spacedBy(Spacing.space24),
    ) {
        // Header Forest Hero sesuai Style Guide
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius24)
                .background(colors.brandHero)
                .padding(Spacing.space24),
            verticalArrangement = Arrangement.spacedBy(Spacing.space8),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                Box(
                    modifier = Modifier
                        .size(Spacing.space8)
                        .clip(AppShapes.radiusPill)
                        .background(colors.accentVolt),
                )
                Box(
                    modifier = Modifier
                        .width(Spacing.space4)
                        .height(Spacing.space16)
                        .clip(AppShapes.radiusPill)
                        .background(colors.textOnHero),
                )
                Text(
                    text = "Pengeluaranku",
                    style = type.titleLarge,
                    color = colors.textOnHero,
                )
            }
            Text(
                text = "Design System Foundations (Light & Dark Mode)",
                style = type.titleMedium,
                color = colors.textOnHero,
            )
            Text(
                text = "Grid 4 dp · Margin layar 20 dp · Tipografi Manrope (tnum) · Maksimal 1 aksen volt per layar",
                style = type.bodySmall,
                color = colors.textOnForestMuted,
            )
        }

        // 1. Palet Warna Inti & Semantik
        SectionBlock(title = "1. Palet Warna Inti & Semantik") {
            val coreSwatches = listOf(
                SwatchItem("bg/base", colors.bgBase, colors.borderSubtle),
                SwatchItem("bg/surface", colors.bgSurface, colors.borderSubtle),
                SwatchItem("bg/subtle", colors.bgSubtle, colors.borderSubtle),
                SwatchItem("border/subtle", colors.borderSubtle),
                SwatchItem("brand/forest", colors.brandForest),
                SwatchItem("brand/forest-soft", colors.brandForestSoft),
                SwatchItem("brand/hero", colors.brandHero),
                SwatchItem("brand/primary-container", colors.brandPrimaryContainer),
                SwatchItem("brand/on-primary-container", colors.brandOnPrimaryContainer),
                SwatchItem("hero/divider", colors.heroDivider),
                SwatchItem("hero/pill", colors.heroPill),
                SwatchItem("accent/volt", colors.accentVolt),
                SwatchItem("accent/volt-soft", colors.accentVoltSoft),
                SwatchItem("accent/on-volt", colors.accentOnVolt),
                SwatchItem("text/primary", colors.textPrimary),
                SwatchItem("text/secondary", colors.textSecondary),
                SwatchItem("text/disabled", colors.textDisabled),
                SwatchItem("text/on-forest", colors.textOnForest, colors.borderSubtle),
                SwatchItem("text/on-forest-muted", colors.textOnForestMuted),
                SwatchItem("text/on-hero", colors.textOnHero, colors.borderSubtle),
                SwatchItem("state/expense", colors.stateExpense),
                SwatchItem("state/expense-tint", colors.stateExpenseTint),
                SwatchItem("state/income", colors.stateIncome),
                SwatchItem("state/income-tint", colors.stateIncomeTint),
                SwatchItem("state/warning", colors.stateWarning),
                SwatchItem("state/warning-dark", colors.stateWarningDark),
                SwatchItem("state/warning-tint", colors.stateWarningTint),
                SwatchItem("state/warning-border", colors.stateWarningBorder),
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                coreSwatches.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                    ) {
                        rowItems.forEach { item ->
                            ColorSwatchCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 2. Delapan Warna Kategori
        SectionBlock(title = "2. Delapan Warna Kategori (Muted, Harmonis Forest)") {
            val categories = listOf(
                CategorySwatchItem("Makan", colors.categoryMakan, colors.categoryMakanTint),
                CategorySwatchItem("Transportasi", colors.categoryTransportasi, colors.categoryTransportasiTint),
                CategorySwatchItem("Belanja", colors.categoryBelanja, colors.categoryBelanjaTint),
                CategorySwatchItem("Tagihan", colors.categoryTagihan, colors.categoryTagihanTint),
                CategorySwatchItem("Hiburan", colors.categoryHiburan, colors.categoryHiburanTint),
                CategorySwatchItem("Kesehatan", colors.categoryKesehatan, colors.categoryKesehatanTint),
                CategorySwatchItem("Pendidikan", colors.categoryPendidikan, colors.categoryPendidikanTint),
                CategorySwatchItem("Lainnya", colors.categoryLainnya, colors.categoryLainnyaTint),
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.space8)) {
                categories.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                    ) {
                        rowItems.forEach { item ->
                            CategorySwatchCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // 3. Skala Tipografi
        SectionBlock(title = "3. Skala Tipografi (Manrope · Tabular Figures)") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.radius24)
                    .background(colors.bgSurface)
                    .border(1.dp, colors.borderSubtle, AppShapes.radius24)
                    .padding(Spacing.space16),
                verticalArrangement = Arrangement.spacedBy(Spacing.space12),
            ) {
                TypeSpecimenRow("display/amount · 40 / ExtraBold · tnum", specimen.displayAmount, type.displayAmount)
                HorizontalDivider(color = colors.borderSubtle)
                TypeSpecimenRow("title/large · 24 / Bold", specimen.titleLarge, type.titleLarge)
                HorizontalDivider(color = colors.borderSubtle)
                TypeSpecimenRow("title/medium · 18 / SemiBold · tnum", specimen.titleMedium, type.titleMedium)
                HorizontalDivider(color = colors.borderSubtle)
                TypeSpecimenRow("body/large · 16 / Medium · tnum", specimen.bodyLarge, type.bodyLarge)
                HorizontalDivider(color = colors.borderSubtle)
                TypeSpecimenRow("body/small · 14 / Regular · tnum", specimen.bodySmall, type.bodySmall)
                HorizontalDivider(color = colors.borderSubtle)
                TypeSpecimenRow("label · 12 / SemiBold · +0.2 tracking", specimen.label, type.label)
            }
        }

        // 4. Grid 4 dp, Spasi, Radius & Elevasi
        SectionBlock(title = "4. Grid 4 dp, Spasi, Radius & Elevasi") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.radius24)
                    .background(colors.bgSurface)
                    .border(1.dp, colors.borderSubtle, AppShapes.radius24)
                    .padding(Spacing.space16),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                SpacingBarRow("4 dp · space/4", Spacing.space4, colors.brandForest)
                SpacingBarRow("8 dp · space/8", Spacing.space8, colors.brandForest)
                SpacingBarRow("12 dp · space/12", Spacing.space12, colors.brandForest)
                SpacingBarRow("16 dp · space/16", Spacing.space16, colors.brandForest)
                SpacingBarRow("20 dp · space/20 (margin)", Spacing.space20, colors.brandForest)
                SpacingBarRow("24 dp · space/24", Spacing.space24, colors.brandForest)
                SpacingBarRow("32 dp · space/32", Spacing.space32, colors.brandForest)
                SpacingBarRow("48 dp · target sentuh min", Spacing.space48, colors.accentVolt)
            }

            Spacer(modifier = Modifier.height(Spacing.space12))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.radius24)
                    .background(colors.bgSurface)
                    .border(1.dp, colors.borderSubtle, AppShapes.radius24)
                    .padding(Spacing.space16),
                verticalArrangement = Arrangement.spacedBy(Spacing.space12),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                ) {
                    RadiusTile(
                        label = "8 dp · Kecil",
                        shape = AppShapes.radius8,
                        background = colors.bgSubtle,
                        contentColor = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    RadiusTile(
                        label = "12 dp · Chip",
                        shape = AppShapes.radius12,
                        background = colors.bgSubtle,
                        contentColor = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                ) {
                    RadiusTile(
                        label = "16 dp · Tombol",
                        shape = AppShapes.radius16,
                        background = colors.brandForest,
                        contentColor = colors.textOnForest,
                        modifier = Modifier.weight(1f),
                    )
                    RadiusTile(
                        label = "24 dp · Kartu",
                        shape = AppShapes.radius24,
                        background = colors.bgBase,
                        contentColor = colors.textPrimary,
                        borderColor = colors.borderSubtle,
                        modifier = Modifier.weight(1f),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = AppElevation.fab.elevation,
                            shape = AppShapes.radiusPill,
                            ambientColor = AppElevation.fab.shadowColor,
                            spotColor = AppElevation.fab.shadowColor,
                        )
                        .clip(AppShapes.radiusPill)
                        .background(colors.accentVolt)
                        .padding(vertical = Spacing.space12, horizontal = Spacing.space16),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "999 dp · Pill / FAB (elevation/fab)",
                        style = type.label,
                        color = colors.accentOnVolt,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionBlock(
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
private fun ColorSwatchCard(
    item: SwatchItem,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .clip(AppShapes.radius12)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius12)
            .padding(Spacing.space8),
        verticalArrangement = Arrangement.spacedBy(Spacing.space8),
    ) {
        val swatchModifier = Modifier
            .fillMaxWidth()
            .height(Spacing.space32)
            .clip(AppShapes.radius8)
            .background(item.color)
            .let { mod ->
                if (item.borderColor != null) {
                    mod.border(1.dp, item.borderColor, AppShapes.radius8)
                } else {
                    mod
                }
            }
        Box(modifier = swatchModifier)
        Text(
            text = item.name,
            style = AppTheme.type.label,
            color = colors.textPrimary,
        )
    }
}

@Composable
private fun CategorySwatchCard(
    item: CategorySwatchItem,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .clip(AppShapes.radius12)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius12)
            .padding(Spacing.space8),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Spacing.space24)
                .clip(AppShapes.radius8)
                .background(item.tint),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Spacing.space8)
                .clip(AppShapes.radiusPill)
                .background(item.accent),
        )
        Text(
            text = item.name,
            style = AppTheme.type.label,
            color = colors.textPrimary,
        )
    }
}

@Composable
private fun TypeSpecimenRow(
    caption: String,
    sample: String,
    textStyle: androidx.compose.ui.text.TextStyle,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.space4)) {
        Text(
            text = caption,
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
        )
        Text(
            text = sample,
            style = textStyle,
            color = AppTheme.colors.textPrimary,
        )
    }
}

@Composable
private fun SpacingBarRow(
    label: String,
    size: Dp,
    barColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        Box(
            modifier = Modifier
                .width(size)
                .height(Spacing.space12)
                .clip(AppShapes.radius8)
                .background(barColor),
        )
        Text(
            text = label,
            style = AppTheme.type.bodySmall,
            color = AppTheme.colors.textPrimary,
        )
    }
}

@Composable
private fun RadiusTile(
    label: String,
    shape: Shape,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .let { mod ->
                if (borderColor != null) mod.border(1.dp, borderColor, shape) else mod
            }
            .padding(vertical = Spacing.space12, horizontal = Spacing.space12),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = AppTheme.type.label,
            color = contentColor,
        )
    }
}

@Preview(
    name = "Theme Light",
    showBackground = true,
    widthDp = 412,
    heightDp = 1600,
)
@Preview(
    name = "Theme Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 1600,
)
@Preview(
    name = "Theme Font 1.3x",
    showBackground = true,
    fontScale = 1.3f,
    widthDp = 412,
    heightDp = 1800,
)
@Composable
private fun ThemePreview(
    @PreviewParameter(ThemeSpecimenProvider::class) specimen: ThemeSpecimenData,
) {
    AppTheme {
        Surface(color = AppTheme.colors.bgBase) {
            ThemeStyleGuideContent(specimen = specimen)
        }
    }
}
