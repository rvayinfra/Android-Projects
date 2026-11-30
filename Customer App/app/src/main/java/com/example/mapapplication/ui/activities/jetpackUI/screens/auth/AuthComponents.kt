package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.R
import com.example.mapapplication.ui.Theme.AppColors

/** Branding assets of the auth screens (logo, tagline, feature icons), in one place. */
private object AuthBranding {
    /** The logo PNG is 1012x390; the height sets the size and the width follows. */
    @Composable
    fun Logo() {
        Image(
            painter = painterResource(R.drawable.ic_logo_rvay),
            contentDescription = "Rvay",
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(72.dp)
        )
    }

    const val TAGLINE = "Pre-order. Save Time."

    val features = listOf(
        Feature(R.drawable.ic_feature_trusted, "Trusted\nRestaurants"),
        Feature(R.drawable.ic_feature_ready, "Ready on\nArrival"),
        Feature(R.drawable.ic_feature_skip_queue, "Skip the\nQueue"),
    )
}

private data class Feature(val iconRes: Int, val label: String)

/**
 * Orange header + white rounded sheet, shared by Login and OTP.
 * Handles status bar, navigation bar and keyboard insets.
 *
 * [headerHeightFraction]: minimum share of the screen height for the orange header
 * (0.4f = 40%). It is not applied while the keyboard is open, so the sheet keeps
 * room for the inputs. Null = the header is as tall as its content.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScaffold(
    showFeatures: Boolean,
    onBack: (() -> Unit)? = null,
    headerHeightFraction: Float? = null,
    sheetContent: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Brand)
    ) {
        val imeVisible = WindowInsets.isImeVisible
        val headerMinHeight =
            if (headerHeightFraction != null && !imeVisible) maxHeight * headerHeightFraction else null

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            AuthHeader(showFeatures = showFeatures, onBack = onBack, minHeight = headerMinHeight)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(AppColors.Background)
                    .navigationBarsPadding(),
                content = sheetContent
            )
        }
    }
}

@Composable
private fun AuthHeader(showFeatures: Boolean, onBack: (() -> Unit)?, minHeight: Dp?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (minHeight != null) Modifier.heightIn(min = minHeight) else Modifier)
            .statusBarsPadding()
            .padding(top = 16.dp, bottom = 28.dp)
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AppColors.Background)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Back", tint = AppColors.TextPrimary)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthBranding.Logo()
            Spacer(Modifier.height(4.dp))
            TaglinePill(AuthBranding.TAGLINE)

            if (showFeatures) {
                Spacer(Modifier.height(32.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AuthBranding.features.forEach { FeatureTile(it) }
                }
            }
        }
    }
}

@Composable
private fun TaglinePill(text: String) {
    Text(
        text = text,
        color = AppColors.TaglineText,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 2.sp,
        modifier = Modifier
            .background(AppColors.TaglineBackground, RoundedCornerShape(percent = 50))
            .padding(horizontal = 16.dp, vertical = 5.dp)
    )
}

@Composable
private fun FeatureTile(feature: Feature) {
    Column(
        modifier = Modifier.width(100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(2.dp, RoundedCornerShape(16.dp))
                .background(AppColors.Background, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(feature.iconRes),
                contentDescription = null,
                tint = Color.Unspecified, // keep the drawable's own colors (e.g. white tick on the trusted icon)
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = feature.label,
            color = AppColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}
