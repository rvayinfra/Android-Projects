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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.ui.Theme.AppColors

private val FieldShape = RoundedCornerShape(5.dp)
private val FieldHeight = 50.dp
private val FieldTextStyle = TextStyle(color = AppColors.TextPrimary, fontSize = 16.sp)

/** Full-width brand button (yellow background, black text). */
@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.Brand,
            contentColor = AppColors.OnBrand
        )
    ) {
        Text(text)
    }
}

/**
 * Single-line bordered input, matching @drawable/phone_number_background.
 *
 * [digitsOnly] + [maxLength] reproduce XML `inputType="number"` and `maxLength`.
 */
@Composable
fun AppTextField(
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
        textStyle = FieldTextStyle,
        cursorBrush = SolidColor(AppColors.TextPrimary),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (digitsOnly) KeyboardType.Number else KeyboardType.Text
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(FieldHeight),
        decorationBox = { innerTextField ->
            FieldContainer {
                if (value.isEmpty()) Text(hint, style = FieldTextStyle, color = AppColors.TextSecondary)
                innerTextField()
            }
        }
    )
}

/** A field-styled box that is tapped instead of typed into (e.g. date of birth). */
@Composable
fun AppClickableField(
    value: String,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(FieldHeight)
            .clickable(onClick = onClick)
    ) {
        FieldContainer {
            if (value.isEmpty()) {
                Text(hint, style = FieldTextStyle, color = AppColors.TextSecondary)
            } else {
                Text(value, style = FieldTextStyle)
            }
        }
    }
}

@Composable
private fun FieldContainer(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background, FieldShape)
            .border(1.dp, AppColors.FieldBorder, FieldShape)
            .padding(start = 20.dp, end = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}

/** Small red validation message shown under a field. */
@Composable
fun FieldError(text: String, visible: Boolean, modifier: Modifier = Modifier) {
    if (visible) {
        Text(text = text, color = AppColors.Error, fontSize = 10.sp, modifier = modifier)
    }
}

/** Centered spinner drawn over the screen while a request is running. */
@Composable
fun LoadingOverlay(visible: Boolean) {
    if (visible) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AppColors.Brand)
        }
    }
}
