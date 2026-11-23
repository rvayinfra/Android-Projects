package com.example.restaurantapp.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.ui.state.ReportRow
import com.example.restaurantapp.utils.enums.ReportPeriodType
import com.example.restaurantapp.utils.extensions.toDisplayMonth
import com.example.restaurantapp.utils.sealed.HistorySelection
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter


@Composable
fun ReportTable(
    rows: List<ReportRow>,
    onDateClick: (ReportRow) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))
            .padding(16.dp)
    ) {

        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Date")
            Text("Orders")
            Text("Sales")
            Text("Payout")
        }

        Spacer(Modifier.height(12.dp))

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
               /* Text(
                    text = row.date,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        onDateClick(row)
                    }
                )*/

                /*above code is for displaying month wise directlt from the response*/
               /* Below code is for displaying month wise in a nice UI */
                Text(
                    text = if (row.type == ReportPeriodType.MONTH)
                        row.date.toDisplayMonth()
                    else
                        row.date,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        onDateClick(row)
                    }
                )

                Text(row.orders)
                Text(row.sales)
                Text(row.payout)
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

/*
@Composable
fun ReportTable(rows: List<ReportRow>) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())     // 👈 scrollable
            .border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))
            .padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Date")
            Text("Orders")
            Text("Sales")
            Text("Payout")
        }

        Spacer(Modifier.height(12.dp))

        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(row.date)
                Text(row.orders)
                Text(row.sales)
                Text(row.payout)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}*/
