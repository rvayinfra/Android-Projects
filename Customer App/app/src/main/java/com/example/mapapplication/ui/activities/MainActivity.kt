package com.example.mapapplication.ui.activities

import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.mapapplication.ui.Theme.AppTheme
import com.example.mapapplication.ui.activities.jetpackUI.navigation.AppNavGraph
import com.google.android.libraries.places.api.Places

/**
 * The single host activity (launcher). Splash, Login, SignUp, OTP, Home (map) and
 * Orders are Compose destinations in [AppNavGraph]. RestaurantActivity moves in
 * here in Phase 3.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initPlaces()
        // Draw behind the system bars. AppNavGraph switches the bar icon style per screen.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            AppTheme {
                AppNavGraph()
            }
        }
    }

    /** Same as the old MapActivity.onCreate: initialize Places with the manifest API key. */
    private fun initPlaces() {
        if (Places.isInitialized()) return
        val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
        val apiKey = appInfo.metaData["com.google.android.geo.API_KEY"].toString()
        Places.initialize(applicationContext, apiKey)
    }
}
