package com.antigravity.fivegonly.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Strict Material 3 Non-Dark Light Color Scheme
private val LightColorScheme = lightColorScheme(
    primary = PrimaryIndigo,
    onPrimary = SurfaceWhite,
    primaryContainer = PrimaryIndigoContainer,
    onPrimaryContainer = OnPrimaryIndigoContainer,
    background = SurfaceCanvas,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceTonal,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    error = AlertRose,
    onError = SurfaceWhite
)

@Composable
fun FiveGOnlyTheme(
    content: @Composable () -> Unit
) {
    // Strictly enforce Light Color Scheme (non-dark)
    val colorScheme = LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = SurfaceCanvas.toArgb()
            window.navigationBarColor = SurfaceWhite.toArgb()
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            // Ensure status bar & nav bar icons are dark and crisp on light background
            windowInsetsController.isAppearanceLightStatusBars = true
            windowInsetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
