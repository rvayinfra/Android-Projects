package com.example.adminapp.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.appThemeColor

/*@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = appThemeColor,
    contentColor: Color = Color.Black,
    cornerRadius: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(vertical = 12.dp),
    textPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(cornerRadius),
        contentPadding = contentPadding,
        modifier = modifier
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(textPadding))
    }
}*/


@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = appThemeColor,
    contentColor: Color = Color.Black,
    cornerRadius: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(vertical = 12.dp),
    textPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = Color.LightGray,
            disabledContentColor = Color.DarkGray
        ),
        shape = RoundedCornerShape(cornerRadius),
        contentPadding = contentPadding,
        modifier = modifier
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )

            Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
            text = if (isLoading) "Please wait..." else text,
            modifier = Modifier.padding(textPadding)
        )
    }
}

@Preview
@Composable
fun PreviewPrimaryButton(){
    PrimaryButton(
        text = "Submit",
        onClick = {}
    )
}