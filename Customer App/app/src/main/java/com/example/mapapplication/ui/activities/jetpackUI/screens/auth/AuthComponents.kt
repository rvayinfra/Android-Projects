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
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mapapplication.R
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTextStyles

/**
 * Header measurements from the Login spec (390 x 844 dp reference frame).
 * Logo top 90 -> tagline top 200 -> feature row top 272 -> sheet top 424.
 */
private object AuthHeaderSpec {
    val LogoTop = 90.dp
    val LogoWidth = 250.dp
    val LogoHeight = LogoWidth * (390f / 1012f) // ~96, keeps the PNG's ratio
    val LogoToTagline = 14.dp                   // 200 - (90 + 96)
    val TaglineHeight = 30.dp
    val TaglineToFeatures = 42.dp               // 272 - (200 + 30)
    val FeaturesToSheet = 41.dp                 // 424 - (272 + 70 + 9 + 2 x 16)
    val NoFeaturesBottom = 28.dp                // OTP (no feature row); not in the Login spec

    val FeatureSideMargin = 20.dp
    val FeatureColumnWidth = 108.dp
    val TileSize = 70.dp
    val TileRadius = 22.dp
    val TileIconSize = 46.dp
    val TileToLabel = 9.dp

    val SheetTopRadius = 38.dp
}

/** Branding assets of the auth screens (logo, tagline, feature icons), in one place. */
private object AuthBranding {
    /** White logo, 1012x390 PNG, shown 250 wide. Only for use on Brand Orange. */
    @Composable
    fun Logo() {
        Image(
            painter = painterResource(R.drawable.ic_logo_rvay),
            contentDescription = "Rvay",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(AuthHeaderSpec.LogoWidth, AuthHeaderSpec.LogoHeight)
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
                    .clip(
                        RoundedCornerShape(
                            topStart = AuthHeaderSpec.SheetTopRadius,
                            topEnd = AuthHeaderSpec.SheetTopRadius
                        )
                    )
                    .background(AppColors.White)
                    .navigationBarsPadding(),
                content = sheetContent
            )
        }
    }
}

@Composable
private fun AuthHeader(showFeatures: Boolean, onBack: (() -> Unit)?, minHeight: Dp?) {
    // The spec measures the logo from the top of the screen (status bar included),
    // so subtract the real status bar height, but keep a small gap below it.
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val logoTopGap = maxOf(AuthHeaderSpec.LogoTop - statusBarTop, 16.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (minHeight != null) Modifier.heightIn(min = minHeight) else Modifier)
            .statusBarsPadding()
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 16.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AppColors.White)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Back", tint = AppColors.Black)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(top = logoTopGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthBranding.Logo()
            Spacer(Modifier.height(AuthHeaderSpec.LogoToTagline))
            TaglinePill(AuthBranding.TAGLINE)

            if (showFeatures) {
                Spacer(Modifier.height(AuthHeaderSpec.TaglineToFeatures))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AuthHeaderSpec.FeatureSideMargin),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AuthBranding.features.forEach { FeatureTile(it) }
                }
                Spacer(Modifier.height(AuthHeaderSpec.FeaturesToSheet))
            } else {
                Spacer(Modifier.height(AuthHeaderSpec.NoFeaturesBottom))
            }
        }
    }
}

/** Black pill, same width as the logo; text spans ~200 dp (see AppTextStyles.Tagline). */
@Composable
private fun TaglinePill(text: String) {
    Box(
        modifier = Modifier
            .size(AuthHeaderSpec.LogoWidth, AuthHeaderSpec.TaglineHeight)
            .background(AppColors.Black, RoundedCornerShape(AuthHeaderSpec.TaglineHeight / 2)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = AppTextStyles.Tagline,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun FeatureTile(feature: Feature) {
    Column(
        modifier = Modifier.width(AuthHeaderSpec.FeatureColumnWidth),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(AuthHeaderSpec.TileSize)
                .tileShadowAndFill(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(feature.iconRes),
                contentDescription = null,
                tint = Color.Unspecified, // keep the drawable's own colors (e.g. white tick on the trusted icon)
                modifier = Modifier.size(AuthHeaderSpec.TileIconSize)
            )
        }
        Spacer(Modifier.height(AuthHeaderSpec.TileToLabel))
        Text(
            text = feature.label,
            style = AppTextStyles.FeatureLabel,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * White rounded tile with the spec shadow "0 5 12 rgba(120,70,0,0.18)": y-offset 5,
 * blur 12 (Android shadow radius ~9.5 gives a similar blur), warm brown tint.
 * Compose's elevation shadow can't do an offset or tint, so this draws it directly.
 * Hardware canvases draw this shadow on API 28+; older devices show the tile without it.
 */
private fun Modifier.tileShadowAndFill(): Modifier = drawBehind {
    val radius = AuthHeaderSpec.TileRadius.toPx()
    drawIntoCanvas { canvas ->
        val paint = Paint()
        paint.asFrameworkPaint().apply {
            isAntiAlias = true
            color = AppColors.White.toArgb()
            setShadowLayer(9.5.dp.toPx(), 0f, 5.dp.toPx(), AppColors.TileShadow.toArgb())
        }
        canvas.drawRoundRect(0f, 0f, size.width, size.height, radius, radius, paint)
    }
}
