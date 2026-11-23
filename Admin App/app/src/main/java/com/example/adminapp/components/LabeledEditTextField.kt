package com.example.adminapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.appThemeColor


@Composable
fun LabeledEditTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "",
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable (() -> Unit))? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val textColor = if (enabled) Color.Black else Color.Gray
    val labelColor = if (enabled) Color.Black else Color.Gray
    val placeHolderColor = Color.White
    val indicatorColor = if (enabled) appThemeColor.copy(alpha = 0.6f) else Color.Gray.copy(alpha = 0.3f)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = labelColor) },
        placeholder = { Text(placeholder, color = placeHolderColor)},
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        enabled = enabled,
        colors = TextFieldDefaults.colors(
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            disabledTextColor = textColor,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = indicatorColor,
            unfocusedIndicatorColor = indicatorColor,
            disabledIndicatorColor = indicatorColor,
            cursorColor = appThemeColor,
            focusedLabelColor = labelColor,
            unfocusedLabelColor = labelColor,
            disabledLabelColor = labelColor
        )
    )
}

@Preview
@Composable
fun PreviewLabeledEditTextField(){
    Box( modifier = Modifier.background(Color.White)) {
        LabeledEditTextField(
            value = "rvay@vay.com",
            onValueChange = {},
            label = "Enter Email Id"
        )
    }
}

@Preview
@Composable
fun PreviewPasswordLabeledEditTextField(){
    Box( modifier = Modifier.background(Color.White)) {
        LabeledEditTextField(
            value = "rvay12345",
            onValueChange = {},
            label = "Enter password",
            keyboardType = KeyboardType.Password,
            trailingIcon = {
               val icon = Icons.Default.Visibility
                Icon(imageVector = icon, contentDescription = "Toggle password visibility")
            }
        )
    }
}