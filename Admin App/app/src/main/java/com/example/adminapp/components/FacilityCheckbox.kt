package com.example.adminapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.appThemeColor

@Composable
fun FacilityCheckbox(title: String, value: String, onValueChange: (String) -> Unit) {
    val isChecked = value == "YES"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Color.Black // black text
        )
        Checkbox(
            checked = isChecked,
            onCheckedChange = { checked ->
                onValueChange(if (checked) "YES" else "NO")
            },
            colors = CheckboxDefaults.colors(
                checkedColor = appThemeColor,           // background when checked
                checkmarkColor = Color.White,          // checkmark color
                uncheckedColor = Color.Gray            // border when unchecked (optional)
            )
        )
    }
}

@Preview
@Composable
fun PreviewFacilityCheckBoxChecked(){
    Box(modifier = Modifier.background(color = Color.White)) {
        FacilityCheckbox(
            title = "Kitchen Hygiene",
            value = "YES"
        ) { }
    }
}
@Preview
@Composable
fun PreviewFacilityCheckBoxUnChecked(){
    Box(modifier = Modifier.background(color = Color.White)) {
        FacilityCheckbox(
            title = "Kitchen Hygiene",
            value = "NO"
        ) { }
    }
}