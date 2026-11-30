package com.example.mapapplication.ui.Theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * App-wide design tokens. New Compose screens read colors from here (or from
 * MaterialTheme) instead of hard-coding them.
 *
 * Brand values are picked from the new Login/OTP design screenshots.
 * "Legacy" values are the pre-redesign XML colors, still used by screens that
 * have no new design yet (Splash, SignUp).
 */
object AppColors {
    // ---- New design ----
    val Brand = Color(0xFFFFAA00)            // orange header + primary buttons
    val OnBrand = Color(0xFF111111)          // text/icons on orange
    val Background = Color(0xFFFFFFFF)       // white sheet
    val TextPrimary = Color(0xFF111111)
    val TextSecondary = Color(0xFF6B6B6B)
    val InputBorder = Color(0xFF2B2B2B)
    val InputBorderFocused = Color(0xFF000000)
    val TaglineBackground = Color(0xFF000000)
    val TaglineText = Color(0xFFFFFFFF)
    val Error = Color(0xFFFF0000)

    // ---- Legacy (pre-redesign) ----
    val LegacyYellow = Color(0xFFFFFF00)     // @color/yellow
    val LegacyTextSecondary = Color(0xFF808080) // @color/grey
    val LegacyLink = Color(0xFF008000)       // @color/green
    val LegacyFieldBorder = Color(0xFFD3D3D3) // @color/light_grey
}

private val AppLightColorScheme = lightColorScheme(
    primary = AppColors.Brand,
    onPrimary = AppColors.OnBrand,
    background = AppColors.Background,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Background,
    onSurface = AppColors.TextPrimary,
    error = AppColors.Error,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppLightColorScheme,
        content = content
    )
}
