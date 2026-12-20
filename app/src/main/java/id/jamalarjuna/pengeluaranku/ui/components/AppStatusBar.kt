package id.jamalarjuna.pengeluaranku.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppStatusBarStyle {
    Light,
    Dark,
    OnForest,
}

@Composable
fun AppStatusBarEffect(style: AppStatusBarStyle) {
    val view = LocalView.current
    val isDarkTheme = isSystemInDarkTheme()
    if (view.isInEditMode) return

    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        when (style) {
            AppStatusBarStyle.Light -> {
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
            AppStatusBarStyle.Dark -> {
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
            AppStatusBarStyle.OnForest -> {
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !isDarkTheme
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
