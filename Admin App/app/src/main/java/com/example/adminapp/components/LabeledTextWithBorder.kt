package com.example.adminapp.components

import android.R.attr.text
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LabeledTextWithBorder(
    modifier: Modifier = Modifier,
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    backgroundColor: Color = Color.White,
    borderColor: Color = Color(0xFFBDBDBD),
    textColor: Color = Color.Black, // black text
    cornerRadius: Dp = 3.dp
) {
    Box(
        modifier = modifier
           // .background(color = backgroundColor, shape = RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {
        Text(
            text = text,
            style = style,
            color = textColor
        )
    }
}

@Preview
@Composable
fun PreviewLabeledTextWithBorder(){
        LabeledTextWithBorder(
            text = "Enter Phone Number",
            textColor = Color.White
        )
}