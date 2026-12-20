package id.jamalarjuna.pengeluaranku.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.jamalarjuna.pengeluaranku.R

val ManropeFontFamily = FontFamily(
    Font(R.font.manrope_extralight, FontWeight.ExtraLight),
    Font(R.font.manrope_light, FontWeight.Light),
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

@Immutable
data class AppTypography(
    val displayAmount: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val bodyLarge: TextStyle,
    val bodySmall: TextStyle,
    val label: TextStyle,
)

val DefaultAppTypography = AppTypography(
    displayAmount = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum",
    ),
    titleLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum",
    ),
    bodyLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    label = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
    ),
)

val PengeluarankuTypography = Typography(
    displayLarge = DefaultAppTypography.displayAmount,
    displayMedium = DefaultAppTypography.displayAmount,
    displaySmall = DefaultAppTypography.displayAmount,
    headlineLarge = DefaultAppTypography.titleLarge,
    headlineMedium = DefaultAppTypography.titleLarge,
    headlineSmall = DefaultAppTypography.titleLarge,
    titleLarge = DefaultAppTypography.titleLarge,
    titleMedium = DefaultAppTypography.titleMedium,
    titleSmall = DefaultAppTypography.titleMedium,
    bodyLarge = DefaultAppTypography.bodyLarge,
    bodyMedium = DefaultAppTypography.bodySmall,
    bodySmall = DefaultAppTypography.bodySmall,
    labelLarge = DefaultAppTypography.label,
    labelMedium = DefaultAppTypography.label,
    labelSmall = DefaultAppTypography.label,
)
