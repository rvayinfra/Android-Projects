package com.example.mapapplication.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.ui.Theme.AppColors

/*
 * Generic components shared by all screens, plus the "Legacy" components that
 * reproduce the pre-redesign XML look. Legacy ones are used only by screens that
 * have no new design yet (SignUp) and can be deleted once those are redesigned.
 * New-design components live in BrandComponents.kt.
 */

private val LegacyFieldShape = RoundedCornerShape(5.dp)
private val LegacyFieldHeight = 50.dp
private val LegacyFieldTextStyle = TextStyle(color = AppColors.TextPrimary, fontSize = 16.sp)

/** Small red validation message shown under a field. */
@Composable
fun FieldError(text: String, visible: Boolean, modifier: Modifier = Modifier) {
    if (visible) {
        Text(text = text, color = AppColors.Error, fontSize = 10.sp, modifier = modifier)
    }
}

/** Centered spinner drawn over the screen while a request is running. */
@Composable
fun LoadingOverlay(visible: Boolean, color: Color = AppColors.Brand) {
    if (visible) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = color)
        }
    }
}

// -------------------- Legacy (pre-redesign) --------------------

/** Full-width black button with white text; sits on the orange (#FFA900) page background. */
@Composable
fun LegacyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.Black,
            contentColor = AppColors.White
        )
    ) {
        Text(text)
    }
}

/**
 * Single-line bordered input, matching @drawable/phone_number_background.
 * [digitsOnly] + [maxLength] reproduce XML `inputType="number"` and `maxLength`.
 */
@Composable
fun LegacyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    digitsOnly: Boolean = false,
    maxLength: Int = Int.MAX_VALUE,
) {
    BasicTextField(
        value = value,
        onValueChange = { input ->
            val filtered = if (digitsOnly) input.filter(Char::isDigit) else input
            onValueChange(filtered.take(maxLength))
        },
        singleLine = true,
        textStyle = LegacyFieldTextStyle,
        cursorBrush = SolidColor(AppColors.TextPrimary),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (digitsOnly) KeyboardType.Number else KeyboardType.Text
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(LegacyFieldHeight),
        decorationBox = { innerTextField ->
            LegacyFieldContainer {
                if (value.isEmpty()) {
                    Text(hint, style = LegacyFieldTextStyle, color = AppColors.LegacyTextSecondary)
                }
                innerTextField()
            }
        }
    )
}

/** A field-styled box that is tapped instead of typed into (e.g. date of birth). */
@Composable
fun LegacyClickableField(
    value: String,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(LegacyFieldHeight)
            .clickable(onClick = onClick)
    ) {
        LegacyFieldContainer {
            if (value.isEmpty()) {
                Text(hint, style = LegacyFieldTextStyle, color = AppColors.LegacyTextSecondary)
            } else {
                Text(value, style = LegacyFieldTextStyle)
            }
        }
    }
}

@Composable
private fun LegacyFieldContainer(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background, LegacyFieldShape)
            .border(1.dp, AppColors.LegacyFieldBorder, LegacyFieldShape)
            .padding(start = 20.dp, end = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}
