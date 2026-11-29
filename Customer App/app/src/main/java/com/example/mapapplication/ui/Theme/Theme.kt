package com.example.mapapplication.ui.Theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * App-wide design tokens. Every new Compose screen should read colors from here
 * (or from MaterialTheme) instead of hard-coding them, so the redesign only needs
 * to change values in this file.
 *
 * Current values reproduce the existing XML look (res/values/colors.xml).
 */
object AppColors {
    val Brand = Color(0xFFFFFF00)          // @color/yellow – buttons, splash, progress
    val OnBrand = Color(0xFF000000)        // text on brand-colored surfaces
    val Background = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF000000)
    val TextSecondary = Color(0xFF808080)  // @color/grey
    val Error = Color(0xFFFF0000)          // @color/red
    val Link = Color(0xFF008000)           // @color/green
    val FieldBorder = Color(0xFFD3D3D3)    // @color/light_grey
    val OtpBorder = Color(0xFFCCCCCC)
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
