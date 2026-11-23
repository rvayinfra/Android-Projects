package com.example.restaurantapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun LabeledText(
    modifier: Modifier = Modifier,
    text: String,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: TextUnit = 16.sp,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    textColor : Color = Color.Black,
) {
    Text(
        text = text,
        style = style.copy(fontWeight = fontWeight),
        modifier = modifier,
        color = textColor,
        fontSize = fontSize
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