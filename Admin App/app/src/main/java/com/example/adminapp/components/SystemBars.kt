package com.example.adminapp.components

import android.graphics.Color as AndroidColor
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import com.example.adminapp.ui.theme.appThemeColor

enum class SystemBarStyle {
    /** Transparent bars, white icons. */
    SPLASH,

    /** New design: the screen draws behind transparent bars with black icons, and handles the keyboard. */
    FULL_SCREEN,

    /** Screens not redesigned yet: yellow status bar, black navigation bar, white icons. */
    CLASSIC
}

/**
 * Applies a style to the window. Call it from one place per phase (splash, then the nav graph),
 * not from the screens: two screens overlap during a transition and would undo each other.
 *
 * MainActivity keeps the window edge-to-edge all the time. Don't switch that per screen: Compose
 * isn't told when the insets go away, so the next screen would be padded twice.
 */
@Suppress("DEPRECATION")
@Composable
fun SystemBars(style: SystemBarStyle) {
    val window = LocalActivity.current?.window ?: return

    LaunchedEffect(window, style) {
        val classic = style == SystemBarStyle.CLASSIC
        val darkIcons = style == SystemBarStyle.FULL_SCREEN

        window.statusBarColor = if (classic) appThemeColor.toArgb() else AndroidColor.TRANSPARENT
        window.navigationBarColor = if (classic) AndroidColor.BLACK else AndroidColor.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = classic
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = darkIcons
            isAppearanceLightNavigationBars = darkIcons
        }
        window.setSoftInputMode(
            if (classic) WindowManager.LayoutParams.SOFT_INPUT_ADJUST_UNSPECIFIED
            else WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )
    }
}
