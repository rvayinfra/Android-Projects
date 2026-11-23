package com.example.adminapp.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.appThemeColor

@Composable
fun LocationField(
    location: String,
    onClickMapPicker: () -> Unit,
    onLocationChange: (String) -> Unit
) {
    Column {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClickMapPicker()
                }
        ) {

            OutlinedTextField(
                value = location,

                onValueChange = {},

                readOnly = true,
                enabled = false,

                label = {
                    Text("Location")
                },

                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Pick location",
                        tint = Color.Black
                    )
                },

                modifier = Modifier.fillMaxWidth(),

                colors = TextFieldDefaults.colors(
                    disabledTextColor = Color.Black,
                    disabledContainerColor = Color.Transparent,
                    disabledIndicatorColor = Color.Black.copy(alpha = 0.6f),
                    disabledLabelColor = Color.Black,
                    disabledTrailingIconColor = Color.Black
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Pin your location in the map",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.Gray
            ),
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

/*
@Composable
fun LocationField(location: String, onClickMapPicker: () -> Unit, onLocationChange: (String) -> Unit) {
    Column {
        OutlinedTextField(
            value = location,
            onValueChange = onLocationChange,
            label = { Text("Location") },
            trailingIcon = {
                IconButton(onClick = onClickMapPicker) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Pick location",
                        tint = Color.Black)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                disabledTextColor = Color.Black,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = appThemeColor.copy(alpha = 0.6f),   // thin look
                unfocusedIndicatorColor = Color.Black.copy(alpha = 0.6f),
                disabledIndicatorColor = Color.Black.copy(alpha = 0.3f),
                cursorColor = appThemeColor,
                focusedLabelColor = appThemeColor,
                unfocusedLabelColor = Color.Black,
                disabledLabelColor = Color.Black
            )
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Pin your location in the map",
            style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray),
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}*/
