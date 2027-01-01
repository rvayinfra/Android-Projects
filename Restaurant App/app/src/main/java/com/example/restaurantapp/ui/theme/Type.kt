package com.example.restaurantapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.restaurantapp.R

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)

/** Bundled fonts from the design specs. Poppins: headings and buttons. Noto Sans: body and inputs. */
val Poppins = FontFamily(Font(R.font.poppins_medium, FontWeight.Medium))
val NotoSans = FontFamily(Font(R.font.noto_sans_regular, FontWeight.Normal))

/** Makes a text box exactly as tall as its line height, with the text centred, as in the specs. */
private val SpecLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private fun poppinsMedium(size: Int, lineHeight: Int, color: Color = Color.Black) = TextStyle(
    fontFamily = Poppins,
    fontWeight = FontWeight.Medium,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
    color = color,
    lineHeightStyle = SpecLineHeight
)

private fun notoSans(size: Int, lineHeight: Int, color: Color = Color.Black) = TextStyle(
    fontFamily = NotoSans,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
    color = color,
    lineHeightStyle = SpecLineHeight
)

// Header and bottom menu
val HeaderName = poppinsMedium(16, 24)
val TabLabel = poppinsMedium(14, 20)
val NavLabel = poppinsMedium(13, 20)
val BadgeLabel = poppinsMedium(12, 18, Color.White)

// Empty lists and search
val EmptyHeading = poppinsMedium(20, 28)
val EmptyMessage = notoSans(16, 24, SecondaryTextGrey)
val FieldText = notoSans(16, 24)

// Order card
val CardTitle = poppinsMedium(17, 24)
val CardText = notoSans(14, 22)
val CardLabel = poppinsMedium(15, 22)
val OtpDigit = poppinsMedium(18, 26)
val FieldErrorText = notoSans(13, 20, ErrorRed)
