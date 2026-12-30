package com.example.adminapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.navigation.AppNavGraph
import com.example.adminapp.navigation.LocalScreenPadding
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.screens.SplashScreen
import com.example.adminapp.ui.theme.AdminAppTheme
import com.example.adminapp.utils.Session
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Every screen pads for the system bars itself, see paddedComposable in AppNavGraph.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            AdminAppTheme {
                // Null while the splash is showing. Saved, so rotation doesn't replay the splash
                // or change the start of an existing back stack.
                var startDestination by rememberSaveable { mutableStateOf<String?>(null) }
                val start = startDestination

                if (start == null) {
                    // Outside the Scaffold, so it fills the screen behind the system bars.
                    SplashScreen(
                        onFinished = {
                            startDestination =
                                if (Session.isLoggedIn()) "mainRoot" else Screen.Login.route
                        }
                    )
                } else {
                    val navController = rememberNavController()
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        CompositionLocalProvider(LocalScreenPadding provides innerPadding) {
                            AppNavGraph(
                                navController = navController,
                                startDestination = start
                            )
                        }
                    }
                }
            }
        }
    }
}
