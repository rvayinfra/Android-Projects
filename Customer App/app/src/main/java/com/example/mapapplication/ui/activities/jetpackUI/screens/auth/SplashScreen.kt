package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import kotlinx.coroutines.delay

private const val SPLASH_DELAY_MS = 3000L

/**
 * Same logic as the old SplashActivity: read the logged-in flag, wait 3 seconds,
 * then go to the map (logged in) or to login.
 */
@Composable
fun SplashRoute(
    onLoggedIn: () -> Unit,
    onNotLoggedIn: () -> Unit,
) {
    val currentOnLoggedIn by rememberUpdatedState(onLoggedIn)
    val currentOnNotLoggedIn by rememberUpdatedState(onNotLoggedIn)

    LaunchedEffect(Unit) {
        val isLoggedIn = SharedPrefManager.getBooleanPreference(Constants.IS_LOGGED_IN)
        delay(SPLASH_DELAY_MS)
        if (isLoggedIn) currentOnLoggedIn() else currentOnNotLoggedIn()
    }

    SplashScreen()
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.LegacyYellow)
            .systemBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = "Rvay",
            color = AppColors.TextPrimary,
            fontSize = 50.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 40.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    SplashScreen()
}
