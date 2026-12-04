package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.mapapplication.R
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

/** Orange screen with the white rVay logo centred (new design). */
@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Brand)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_rvay),
            contentDescription = "rVay",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth(0.65f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    SplashScreen()
}
