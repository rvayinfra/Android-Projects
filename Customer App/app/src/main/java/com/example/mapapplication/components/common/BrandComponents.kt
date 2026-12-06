package com.example.mapapplication.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTextStyles

/* Components of the new design (orange brand, pill shapes). */

val PillShape = RoundedCornerShape(percent = 50)

/**
 * Orange pill button with a trailing arrow, e.g. "Get OTP →".
 * Spec: height 56, radius 28, fill Brand Orange, no shadow; Poppins SemiBold 19 black,
 * 10 gap to the arrow. While [loading] it shows a spinner and ignores taps.
 */
@Composable
fun BrandButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    showArrow: Boolean = true,
) {
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.Brand,
            contentColor = AppColors.Black
        ),
        elevation = null,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = AppColors.Black,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, style = AppTextStyles.ButtonLabel)
            if (showArrow) {
                // The Material glyph has ~4 dp of padding inside its 24 dp box,
                // so 6 + 4 gives the spec's 10 dp gap.
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = AppColors.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Pill-shaped mobile number input with a "+91" prefix.
 * The prefix is display-only: the API still receives the 10-digit number.
 */
@Composable
fun PhoneNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Enter your mobile number",
    countryCode: String = "+91",
    maxLength: Int = 10,
    isError: Boolean = false,
) {
    val textStyle = AppTextStyles.PhoneInput
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(maxLength)) },
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(AppColors.Black),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        decorationBox = { inner ->
            // Spec: height 58, radius 29, border 1.5 black, white fill, inner padding 0 16.
            Row(
                modifier = Modifier
                    .background(AppColors.White, PillShape)
                    .border(
                        width = 1.5.dp,
                        color = if (isError) AppColors.Error else AppColors.Black,
                        shape = PillShape
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(countryCode, style = AppTextStyles.CountryCode)
                // Spec chevron is 14 x 8 with a 7 gap; at 28 dp the Material glyph is
                // ~11 x 8 with ~8.5 dp of built-in padding, so no extra spacer before it.
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = AppColors.Black,
                    modifier = Modifier.size(28.dp)
                )
                // 12 dp right padding in the spec, minus the glyph's own padding.
                Spacer(Modifier.width(4.dp))
                Box(
                    Modifier
                        .width(1.5.dp)
                        .height(26.dp)
                        .background(AppColors.Black)
                )
                Spacer(Modifier.width(12.dp))
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = textStyle,
                            color = AppColors.PlaceholderGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            }
        }
    )
}
