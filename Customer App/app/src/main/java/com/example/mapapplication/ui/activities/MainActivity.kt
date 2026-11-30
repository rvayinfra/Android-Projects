package com.example.mapapplication.ui.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.mapapplication.ui.Theme.AppTheme
import com.example.mapapplication.ui.activities.jetpackUI.navigation.AppNavGraph

/**
 * The single host activity (launcher). Splash, Login, SignUp and OTP are Compose
 * destinations in [AppNavGraph]. MapActivity and RestaurantActivity move in here
 * in later phases.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the system bars (orange header under the status bar). The auth screens
        // are always light, so keep dark bar icons even when the phone is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            AppTheme {
                AppNavGraph(
                    onOpenMapFromSplash = ::openMapFromSplash,
                    onOpenMapAfterOtp = ::openMapAfterOtp,
                )
            }
        }
    }

    /** Same as the old SplashActivity: open the map in a fresh task. */
    private fun openMapFromSplash() {
        startActivity(
            Intent(this, MapActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }

    /** Same as the old MainActivity.navigateToMap(). */
    private fun openMapAfterOtp() {
        startActivity(Intent(this, MapActivity::class.java))
        finish()
    }
}
