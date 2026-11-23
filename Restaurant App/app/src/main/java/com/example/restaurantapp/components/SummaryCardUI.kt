package com.example.restaurantapp.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.model.data.SummarySection
import com.example.restaurantapp.utils.enums.SummaryType


/*@Composable
fun SummaryCardUI(sections: List<SummarySection>) {

    val ordersSection = sections.find { it.type == SummaryType.ORDERS }
    val cancellationsSection = sections.find { it.type == SummaryType.CANCELLATIONS }

    if (ordersSection == null && cancellationsSection == null) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            ordersSection?.let {
                SummaryColumn(
                    modifier = Modifier.weight(1f),
                    section = it
                )
            } ?: Spacer(Modifier.weight(1f))

            cancellationsSection?.let {
                SummaryColumn(
                    modifier = Modifier.weight(1f),
                    section = it
                )
            } ?: Spacer(Modifier.weight(1f))
        }

        Text(
            text = "Remains the same",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}*/

/*@Composable
fun SummaryCardUI(sections: List<SummarySection>) {

    val ordersSection = sections.find { it.title == "Orders" }
    val cancellationsSection = sections.find { it.title == "Cancellations" }

    // ⛔ Nothing to show yet
    if (ordersSection == null && cancellationsSection == null) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            ordersSection?.let {
                SummaryColumn(
                    modifier = Modifier.weight(1f),
                    section = it
                )
            } ?: Spacer(Modifier.weight(1f))

            cancellationsSection?.let {
                SummaryColumn(
                    modifier = Modifier.weight(1f),
                    section = it
                )
            } ?: Spacer(Modifier.weight(1f))
        }

        Text(
            text = "Remains the same",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}*/

/*@Composable
fun SummaryCardUI(sections: List<SummarySection>) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // LEFT COLUMN → Orders (5 rows)
            SummaryColumn(
                modifier = Modifier.weight(1f),
                section = sections.first { it.title == "Orders" }
            )

            // RIGHT COLUMN → Cancellations (2 rows)
            SummaryColumn(
                modifier = Modifier.weight(1f),
                section = sections.first { it.title == "Cancellations" }
            )
        }

        Text(
            text = "Remains the same",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}*/

@Composable
fun SummaryCardUI(items: List<Pair<String, String>>) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(20.dp)) {

                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryBox(pair[0].first, pair[0].second, 1f)

                        Spacer(Modifier.width(12.dp))

                        if (pair.size > 1) {
                            SummaryBox(pair[1].first, pair[1].second, 1f)
                        } else {
                            Spacer(Modifier.weight(1f))
                        }

                    }
                    Spacer(Modifier.height(16.dp))
                }

                Text(
                    text = "Remains the same",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
            }
        }
    }
}
