package com.example.restaurantapp.utils.extensions

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.restaurantapp.model.data.SummarySection
import com.example.restaurantapp.model.response.BillingOrderSummaryResponse
import com.example.restaurantapp.model.response.ListItem
import com.example.restaurantapp.model.response.OrderSummaryResponse
import com.example.restaurantapp.ui.state.ReportRow
import com.example.restaurantapp.utils.enums.ReportPeriodType
import com.example.restaurantapp.utils.enums.SummaryType
import java.time.YearMonth
import java.time.format.DateTimeFormatter


/*fun BillingOrderSummaryResponse.toSummarySections(): List<SummarySection> {
    val response = orderSummaryResponse ?: return emptyList()

    val orders = response.orders
    val cancellations = response.cancellations

    return listOf(
        SummarySection(
            type = SummaryType.ORDERS,
            items = listOf(
                "Orders" to (response.ordersCount ?: 0).toString(),
                "Total Sales" to (orders?.totalSales?.toString() ?: "0"),
                "Commission (10%)" to (orders?.commission?.toString() ?: "0"),
                "GST on Food (5%)" to (orders?.gst?.toString() ?: "0"),
                "GST on Commission (18%)" to (orders?.commissionGst?.toString() ?: "0")
            )
        ),
        SummarySection(
            type = SummaryType.CANCELLATIONS,
            items = listOf(
                "Cancelled Orders" to (response.cancelledOrdersCount ?: 0).toString(),
                "Total Cancellations" to (cancellations?.totalSales?.toString() ?: "0")
            )
        )
    )
}*/


fun BillingOrderSummaryResponse.toSummaryItems(): List<Pair<String, String>> {
    val response = orderSummaryResponse ?: return emptyList()

    val orders = response.orders
    val cancellations = response.cancellations

    return listOf(
        "Orders" to (response.ordersCount ?: 0).toString(),
        "Cancelled Orders" to (response.cancelledOrdersCount ?: 0).toString(),

        "Total Sales" to (orders?.totalSales?.toString() ?: "0"),
        "Commission (10%)" to (orders?.commission?.toString() ?: "0"),
        "GST on Food (5%)" to (orders?.gst?.toString() ?: "0"),
        "GST on Commission (18%)" to (orders?.commissionGst?.toString() ?: "0"),

        "Total Cancellations" to (cancellations?.totalSales?.toString() ?: "0"),
        "Platform Deductions" to (cancellations?.commission?.toString() ?: "0"),

        "Payout" to (orders?.payout?.toString() ?: "0")
    )
}

fun OrderSummaryResponse.isNoData(): Boolean {
    return (ordersCount ?: 0) == 0 &&
            (cancelledOrdersCount ?: 0) == 0
}

fun ListItem.toReportRow(): ReportRow {
    val periodValue = period ?: "-"

    val type = when {
        periodValue.matches(Regex("\\d{4}-\\d{2}")) ->
            ReportPeriodType.MONTH

        periodValue.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) ->
            ReportPeriodType.DAY

        else ->
            ReportPeriodType.DAY
    }

    return ReportRow(
        date = periodValue,
        orders = ordersCount?.toString() ?: "0",
        sales = orders?.totalSales?.toString() ?: "0",
        payout = orders?.payout?.toString() ?: "0",
        type = type
    )
}

@RequiresApi(Build.VERSION_CODES.O)
fun String.toDisplayMonth(): String {
    return try {
        YearMonth.parse(this, DateTimeFormatter.ofPattern("yyyy-MM"))
            .format(DateTimeFormatter.ofPattern("MMM yyyy"))
    } catch (e: Exception) {
        this
    }
}

/*fun ListItem.toReportRow(): ReportRow {
    val isMonth = period?.contains(" ") == true

    return ReportRow(
        date = period ?: "-",
        orders = ordersCount?.toString() ?: "0",
        sales = orders?.totalSales?.toString() ?: "0",
        payout = orders?.payout?.toString() ?: "0",
        type = if (isMonth) ReportPeriodType.MONTH else ReportPeriodType.DAY
    )
}*/
