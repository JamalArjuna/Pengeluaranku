package id.jamalarjuna.pengeluaranku.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Radius {
    val radius8 = 8.dp
    val radius12 = 12.dp
    val radius16 = 16.dp
    val radius24 = 24.dp
    val radiusPill = 999.dp
}

object AppShapes {
    val radius8 = RoundedCornerShape(Radius.radius8)
    val radius12 = RoundedCornerShape(Radius.radius12)
    val radius16 = RoundedCornerShape(Radius.radius16)
    val radius24 = RoundedCornerShape(Radius.radius24)
    val radiusPill = RoundedCornerShape(Radius.radiusPill)
}

internal val PengeluarankuShapes = Shapes(
    extraSmall = AppShapes.radius8,
    small = AppShapes.radius12,
    medium = AppShapes.radius16,
    large = AppShapes.radius24,
    extraLarge = AppShapes.radius24,
)

@Immutable
data class ElevationSpec(
    val elevation: Dp,
    val blurRadius: Dp,
    val offsetY: Dp,
    val shadowColor: Color,
)

object AppElevation {
    val fab = ElevationSpec(
        elevation = 6.dp,
        blurRadius = 16.dp,
        offsetY = 6.dp,
        shadowColor = ElevationFabShadow,
    )

    // shortcut: Modifier.shadow Android tidak mendukung offsetY negatif (-4.dp); padukan hairline border/subtle di M9+
    val sheet = ElevationSpec(
        elevation = 8.dp,
        blurRadius = 20.dp,
        offsetY = (-4).dp,
        shadowColor = ElevationSheetShadow,
    )
}
