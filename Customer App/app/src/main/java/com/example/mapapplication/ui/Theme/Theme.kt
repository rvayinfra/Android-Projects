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
    // ---- Spec palette (Login spec, section 2) ----
    val Brand = Color(0xFFFFA900)            // Brand Orange: screen background, primary buttons
    val Black = Color(0xFF000000)            // text, borders, icons, tagline pill
    val White = Color(0xFFFFFFFF)            // logo, tagline text, sheet, icon tiles
    val PlaceholderGrey = Color(0xFF6B6B6B)  // input placeholder
    val SecondaryGrey = Color(0xFF444444)    // terms / secondary copy
    val Grey800 = Color(0xFF333333)          // Cart spec: bill labels
    val BarCaptionGrey = Color(0xFFCFCFCF)   // Cart spec: "TOTAL" on the black bar
    /** Feature-tile shadow: rgba(120,70,0,0.18). */
    val TileShadow = Color(0x2E784600)
    val RowDivider = Color(0xFFF0EBDD)       // Payment Confirmation spec: line between card rows
    /** Success badge shadow: rgba(200,120,0,0.35). */
    val BadgeShadow = Color(0x59C87800)
    val DashedDivider = Color(0xFFD9D9D9)    // Account spec: dashed line between menu rows

    // ---- New design (pre-spec values, still used by other screens) ----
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
    val LegacyTextSecondary = Color(0xFF808080) // @color/grey
    val LegacyLink = Color(0xFF008000)       // @color/green
    val LegacyFieldBorder = Color(0xFFD3D3D3) // @color/light_grey
}

private val AppLightColorScheme = lightColorScheme(
    primary = AppColors.Brand,
    onPrimary = AppColors.OnBrand,
    // #FFA900 is the app's background everywhere; white is for sheets, cards and dialogs
    background = AppColors.Brand,
    onBackground = AppColors.OnBrand,
    surface = AppColors.Background,
    onSurface = AppColors.TextPrimary,
    // No tonal tint: by default Material 3 blends `primary` (our orange) into white
    // Cards/Surfaces/menus/dialogs that have elevation, making them off-white. The
    // design wants them pure white; elevation still shows as a shadow.
    surfaceTint = Color.Transparent,
    error = AppColors.Error,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppLightColorScheme,
        content = content
    )
}
