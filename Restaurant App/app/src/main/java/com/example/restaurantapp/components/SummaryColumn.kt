package com.example.restaurantapp.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.model.data.SummarySection

@Composable
fun SummaryColumn(
    modifier: Modifier = Modifier,
    section: SummarySection
) {
    Column(modifier = modifier) {

        section.items.forEach { (title, value) ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                SummaryBox(
                    title = title,
                    value = value,
                    weightValue = 1f
                )
              //  Spacer(Modifier.height(16.dp))
            }
        }
    }
}