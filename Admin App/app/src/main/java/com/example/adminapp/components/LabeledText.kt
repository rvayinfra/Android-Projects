package com.example.adminapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LabeledText(
    modifier: Modifier = Modifier,
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    textColor : Color = Color.Black
) {
    Text(
        text = text,
        style = style,
        modifier = modifier,
        color = textColor
    )
}

@Preview
@Composable
fun PreviewLabeledText(){
    Box(modifier = Modifier.background(Color.White)) {
        LabeledText(
            text = "Restaurant Details"
        )
    }
}