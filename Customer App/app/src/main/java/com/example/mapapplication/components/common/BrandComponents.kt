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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.ui.Theme.AppColors

/* Components of the new design (orange brand, pill shapes). */

val PillShape = RoundedCornerShape(percent = 50)

/**
 * Orange pill button with a trailing arrow, e.g. "Get OTP →".
 * While [loading] it shows a spinner and ignores taps.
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
            contentColor = AppColors.OnBrand
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = AppColors.OnBrand,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            if (showArrow) {
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Filled.ArrowForward, contentDescription = null)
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
    val textStyle = TextStyle(color = AppColors.TextPrimary, fontSize = 17.sp)
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(maxLength)) },
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(AppColors.Brand),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .background(AppColors.Background, PillShape)
                    .border(
                        width = 1.5.dp,
                        color = if (isError) AppColors.Error else AppColors.InputBorder,
                        shape = PillShape
                    )
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(countryCode, style = textStyle)
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = AppColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(AppColors.InputBorder)
                )
                Spacer(Modifier.width(10.dp))
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = textStyle, color = AppColors.TextSecondary, maxLines = 1)
                    }
                    inner()
                }
            }
        }
    )
}
