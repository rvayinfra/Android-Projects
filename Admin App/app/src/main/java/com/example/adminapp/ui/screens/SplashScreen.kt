package com.example.adminapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.adminapp.R
import com.example.adminapp.components.SystemBarStyle
import com.example.adminapp.components.SystemBars
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.SplashTitle
import kotlinx.coroutines.delay

private const val SPLASH_DURATION_MS = 2000L

/** Launch screen: shows for about 2 seconds, then calls [onFinished]. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)

    SystemBars(SystemBarStyle.SPLASH)
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        currentOnFinished()
    }

    SplashContent()
}

/** Centred on the full screen, which puts the logo at y 366 and the title at y 484 on 412 x 915. */
@Composable
private fun SplashContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandAmber),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_rvay),
            contentDescription = "rVay",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(width = 260.dp, height = 102.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Admin App",
            style = SplashTitle,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
private fun SplashScreenPreview() {
    SplashContent()
}
