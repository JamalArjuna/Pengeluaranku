package id.jamalarjuna.pengeluaranku.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Koleksi Colors: Light mode (Figma: Pengeluaranku_Redesign)
val LightBgBase = Color(0xFFF6F5F0)
val LightBgSurface = Color(0xFFFFFFFF)
val LightBgSubtle = Color(0xFFECEBE4)
val LightBorderSubtle = Color(0xFFDFDDD4)
val LightBrandForest = Color(0xFF10382B)
val LightBrandForestSoft = Color(0xFF1F5A45)
val LightBrandHero = Color(0xFF10382B)
val LightBrandPrimaryContainer = Color(0xFFE4EFEA)
val LightBrandOnPrimaryContainer = Color(0xFF10382B)
val LightHeroDivider = Color(0xFF225241)
val LightHeroPill = Color(0xFF1B4D3C)
val LightAccentVolt = Color(0xFFD6F34B)
val LightAccentVoltSoft = Color(0xFFC5E33A)
val LightAccentOnVolt = Color(0xFF10382B)
val LightTextPrimary = Color(0xFF14201B)
val LightTextSecondary = Color(0xFF5E6B65)
val LightTextDisabled = Color(0xFFA3ADA8)
val LightTextOnForest = Color(0xFFFFFFFF)
val LightTextOnForestMuted = Color(0xFFB9CEC4)
val LightTextOnHero = Color(0xFFFFFFFF)
val LightStateExpense = Color(0xFFB23A0A)
val LightStateExpenseTint = Color(0xFFFCECE5)
val LightStateIncome = Color(0xFF127035)
val LightStateIncomeTint = Color(0xFFE7F5EC)
val LightStateWarning = Color(0xFFB45309)
val LightStateWarningDark = Color(0xFF9A4506)
val LightStateWarningTint = Color(0xFFFBF2DC)
val LightStateWarningBorder = Color(0xFFE8D5A7)
val LightCategoryMakan = Color(0xFF8B4420)
val LightCategoryMakanTint = Color(0xFFF5E9E2)
val LightCategoryTransportasi = Color(0xFF29525A)
val LightCategoryTransportasiTint = Color(0xFFE5EFF1)
val LightCategoryBelanja = Color(0xFF5F3A54)
val LightCategoryBelanjaTint = Color(0xFFF0E8EE)
val LightCategoryTagihan = Color(0xFF3D5030)
val LightCategoryTagihanTint = Color(0xFFE9EFE5)
val LightCategoryHiburan = Color(0xFF725521)
val LightCategoryHiburanTint = Color(0xFFF4EFE2)
val LightCategoryKesehatan = Color(0xFF2A5842)
val LightCategoryKesehatanTint = Color(0xFFE4F0EA)
val LightCategoryPendidikan = Color(0xFF364463)
val LightCategoryPendidikanTint = Color(0xFFE8ECF3)
val LightCategoryLainnya = Color(0xFF4D504B)
val LightCategoryLainnyaTint = Color(0xFFECECE8)

// Koleksi Colors: Dark mode (Figma: Pengeluaranku_Redesign)
val DarkBgBase = Color(0xFF0F1412)
val DarkBgSurface = Color(0xFF171F1C)
val DarkBgSubtle = Color(0xFF212C28)
val DarkBorderSubtle = Color(0xFF2D3A35)
val DarkBrandForest = Color(0xFF6FCFAE)
val DarkBrandForestSoft = Color(0xFF55BA98)
val DarkBrandHero = Color(0xFF153E30)
val DarkBrandPrimaryContainer = Color(0xFF1A3D31)
val DarkBrandOnPrimaryContainer = Color(0xFFBDEBD9)
val DarkHeroDivider = Color(0xFF275746)
val DarkHeroPill = Color(0xFF1B493A)
val DarkAccentVolt = Color(0xFFD6F34B)
val DarkAccentVoltSoft = Color(0xFFC5E33A)
val DarkAccentOnVolt = Color(0xFF10382B)
val DarkTextPrimary = Color(0xFFEDF1EE)
val DarkTextSecondary = Color(0xFF9DA9A3)
val DarkTextDisabled = Color(0xFF5F6B65)
val DarkTextOnForest = Color(0xFF092A20)
val DarkTextOnForestMuted = Color(0xFFB8CFC5)
val DarkTextOnHero = Color(0xFFF2F6F4)
val DarkStateExpense = Color(0xFFF5977B)
val DarkStateExpenseTint = Color(0xFF3C1E17)
val DarkStateIncome = Color(0xFF68D391)
val DarkStateIncomeTint = Color(0xFF153423)
val DarkStateWarning = Color(0xFFEAB354)
val DarkStateWarningDark = Color(0xFFF0C06B)
val DarkStateWarningTint = Color(0xFF352812)
val DarkStateWarningBorder = Color(0xFF5A441F)
val DarkCategoryMakan = Color(0xFFE6A885)
val DarkCategoryMakanTint = Color(0xFF342219)
val DarkCategoryTransportasi = Color(0xFF8AC2CC)
val DarkCategoryTransportasiTint = Color(0xFF182C30)
val DarkCategoryBelanja = Color(0xFFCFA1BF)
val DarkCategoryBelanjaTint = Color(0xFF2E1F2A)
val DarkCategoryTagihan = Color(0xFFA8C493)
val DarkCategoryTagihanTint = Color(0xFF202B1A)
val DarkCategoryHiburan = Color(0xFFDFBE7B)
val DarkCategoryHiburanTint = Color(0xFF312817)
val DarkCategoryKesehatan = Color(0xFF87C7A8)
val DarkCategoryKesehatanTint = Color(0xFF172E23)
val DarkCategoryPendidikan = Color(0xFFA4B4D8)
val DarkCategoryPendidikanTint = Color(0xFF1C2333)
val DarkCategoryLainnya = Color(0xFFB7BBB4)
val DarkCategoryLainnyaTint = Color(0xFF262825)

// Warna bayangan Effect Style Figma (elevation/fab & elevation/sheet)
val ElevationFabShadow = Color(0x2410382B)
val ElevationSheetShadow = Color(0x1A14201B)

@Immutable
data class AppColors(
    val bgBase: Color,
    val bgSurface: Color,
    val bgSubtle: Color,
    val borderSubtle: Color,
    val brandForest: Color,
    val brandForestSoft: Color,
    val brandHero: Color,
    val brandPrimaryContainer: Color,
    val brandOnPrimaryContainer: Color,
    val heroDivider: Color,
    val heroPill: Color,
    val accentVolt: Color,
    val accentVoltSoft: Color,
    val accentOnVolt: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val textOnForest: Color,
    val textOnForestMuted: Color,
    val textOnHero: Color,
    val stateExpense: Color,
    val stateExpenseTint: Color,
    val stateIncome: Color,
    val stateIncomeTint: Color,
    val stateWarning: Color,
    val stateWarningDark: Color,
    val stateWarningTint: Color,
    val stateWarningBorder: Color,
    val categoryMakan: Color,
    val categoryMakanTint: Color,
    val categoryTransportasi: Color,
    val categoryTransportasiTint: Color,
    val categoryBelanja: Color,
    val categoryBelanjaTint: Color,
    val categoryTagihan: Color,
    val categoryTagihanTint: Color,
    val categoryHiburan: Color,
    val categoryHiburanTint: Color,
    val categoryKesehatan: Color,
    val categoryKesehatanTint: Color,
    val categoryPendidikan: Color,
    val categoryPendidikanTint: Color,
    val categoryLainnya: Color,
    val categoryLainnyaTint: Color,
)

val LightAppColors = AppColors(
    bgBase = LightBgBase,
    bgSurface = LightBgSurface,
    bgSubtle = LightBgSubtle,
    borderSubtle = LightBorderSubtle,
    brandForest = LightBrandForest,
    brandForestSoft = LightBrandForestSoft,
    brandHero = LightBrandHero,
    brandPrimaryContainer = LightBrandPrimaryContainer,
    brandOnPrimaryContainer = LightBrandOnPrimaryContainer,
    heroDivider = LightHeroDivider,
    heroPill = LightHeroPill,
    accentVolt = LightAccentVolt,
    accentVoltSoft = LightAccentVoltSoft,
    accentOnVolt = LightAccentOnVolt,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textDisabled = LightTextDisabled,
    textOnForest = LightTextOnForest,
    textOnForestMuted = LightTextOnForestMuted,
    textOnHero = LightTextOnHero,
    stateExpense = LightStateExpense,
    stateExpenseTint = LightStateExpenseTint,
    stateIncome = LightStateIncome,
    stateIncomeTint = LightStateIncomeTint,
    stateWarning = LightStateWarning,
    stateWarningDark = LightStateWarningDark,
    stateWarningTint = LightStateWarningTint,
    stateWarningBorder = LightStateWarningBorder,
    categoryMakan = LightCategoryMakan,
    categoryMakanTint = LightCategoryMakanTint,
    categoryTransportasi = LightCategoryTransportasi,
    categoryTransportasiTint = LightCategoryTransportasiTint,
    categoryBelanja = LightCategoryBelanja,
    categoryBelanjaTint = LightCategoryBelanjaTint,
    categoryTagihan = LightCategoryTagihan,
    categoryTagihanTint = LightCategoryTagihanTint,
    categoryHiburan = LightCategoryHiburan,
    categoryHiburanTint = LightCategoryHiburanTint,
    categoryKesehatan = LightCategoryKesehatan,
    categoryKesehatanTint = LightCategoryKesehatanTint,
    categoryPendidikan = LightCategoryPendidikan,
    categoryPendidikanTint = LightCategoryPendidikanTint,
    categoryLainnya = LightCategoryLainnya,
    categoryLainnyaTint = LightCategoryLainnyaTint,
)

val DarkAppColors = AppColors(
    bgBase = DarkBgBase,
    bgSurface = DarkBgSurface,
    bgSubtle = DarkBgSubtle,
    borderSubtle = DarkBorderSubtle,
    brandForest = DarkBrandForest,
    brandForestSoft = DarkBrandForestSoft,
    brandHero = DarkBrandHero,
    brandPrimaryContainer = DarkBrandPrimaryContainer,
    brandOnPrimaryContainer = DarkBrandOnPrimaryContainer,
    heroDivider = DarkHeroDivider,
    heroPill = DarkHeroPill,
    accentVolt = DarkAccentVolt,
    accentVoltSoft = DarkAccentVoltSoft,
    accentOnVolt = DarkAccentOnVolt,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textDisabled = DarkTextDisabled,
    textOnForest = DarkTextOnForest,
    textOnForestMuted = DarkTextOnForestMuted,
    textOnHero = DarkTextOnHero,
    stateExpense = DarkStateExpense,
    stateExpenseTint = DarkStateExpenseTint,
    stateIncome = DarkStateIncome,
    stateIncomeTint = DarkStateIncomeTint,
    stateWarning = DarkStateWarning,
    stateWarningDark = DarkStateWarningDark,
    stateWarningTint = DarkStateWarningTint,
    stateWarningBorder = DarkStateWarningBorder,
    categoryMakan = DarkCategoryMakan,
    categoryMakanTint = DarkCategoryMakanTint,
    categoryTransportasi = DarkCategoryTransportasi,
    categoryTransportasiTint = DarkCategoryTransportasiTint,
    categoryBelanja = DarkCategoryBelanja,
    categoryBelanjaTint = DarkCategoryBelanjaTint,
    categoryTagihan = DarkCategoryTagihan,
    categoryTagihanTint = DarkCategoryTagihanTint,
    categoryHiburan = DarkCategoryHiburan,
    categoryHiburanTint = DarkCategoryHiburanTint,
    categoryKesehatan = DarkCategoryKesehatan,
    categoryKesehatanTint = DarkCategoryKesehatanTint,
    categoryPendidikan = DarkCategoryPendidikan,
    categoryPendidikanTint = DarkCategoryPendidikanTint,
    categoryLainnya = DarkCategoryLainnya,
    categoryLainnyaTint = DarkCategoryLainnyaTint,
)

internal val LightColorScheme = lightColorScheme(
    primary = LightBrandForest,
    onPrimary = LightTextOnForest,
    primaryContainer = LightBrandPrimaryContainer,
    onPrimaryContainer = LightBrandOnPrimaryContainer,
    secondary = LightBrandForest,
    onSecondary = LightTextOnForest,
    secondaryContainer = LightBrandPrimaryContainer,
    onSecondaryContainer = LightBrandOnPrimaryContainer,
    tertiary = LightStateWarning,
    onTertiary = LightBgSurface,
    tertiaryContainer = LightStateWarningTint,
    onTertiaryContainer = LightStateWarningDark,
    background = LightBgBase,
    onBackground = LightTextPrimary,
    surface = LightBgBase,
    onSurface = LightTextPrimary,
    surfaceVariant = LightBgSubtle,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightBgSurface,
    surfaceContainerLow = LightBgSurface,
    surfaceContainer = LightBgSurface,
    surfaceContainerHigh = LightBgSubtle,
    surfaceContainerHighest = LightBgSubtle,
    outline = LightTextSecondary,
    outlineVariant = LightBorderSubtle,
    error = LightStateExpense,
    onError = LightBgSurface,
    errorContainer = LightStateExpenseTint,
    onErrorContainer = LightStateExpense,
)

internal val DarkColorScheme = darkColorScheme(
    primary = DarkBrandForest,
    onPrimary = DarkTextOnForest,
    primaryContainer = DarkBrandPrimaryContainer,
    onPrimaryContainer = DarkBrandOnPrimaryContainer,
    secondary = DarkBrandForest,
    onSecondary = DarkTextOnForest,
    secondaryContainer = DarkBrandPrimaryContainer,
    onSecondaryContainer = DarkBrandOnPrimaryContainer,
    tertiary = DarkStateWarning,
    onTertiary = DarkBgBase,
    tertiaryContainer = DarkStateWarningTint,
    onTertiaryContainer = DarkStateWarningDark,
    background = DarkBgBase,
    onBackground = DarkTextPrimary,
    surface = DarkBgBase,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkBgSubtle,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBgSurface,
    surfaceContainerLow = DarkBgSurface,
    surfaceContainer = DarkBgSurface,
    surfaceContainerHigh = DarkBgSubtle,
    surfaceContainerHighest = DarkBgSubtle,
    outline = DarkTextSecondary,
    outlineVariant = DarkBorderSubtle,
    error = DarkStateExpense,
    onError = DarkBgBase,
    errorContainer = DarkStateExpenseTint,
    onErrorContainer = DarkStateExpense,
)
