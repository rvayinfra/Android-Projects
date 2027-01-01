package com.example.restaurantapp.utils

import com.example.restaurantapp.model.response.ItemsItem
import com.example.restaurantapp.model.response.OrdersListItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Turns order data into the text shown on the order cards. All times are India time. */
object OrderFormat {

    private val INDIA = RestaurantTimings.INDIA_TIME_ZONE

    private fun format(pattern: String, millis: Long): String =
        SimpleDateFormat(pattern, Locale.US).apply { timeZone = INDIA }.format(Date(millis))

    /** 250.0 → "₹250", 99.5 → "₹99.50" */
    fun rupees(amount: Any?): String {
        val value = amount?.toString()?.toDoubleOrNull() ?: return "₹--"
        return if (value % 1.0 == 0.0) "₹${value.toLong()}"
        else "₹" + String.format(Locale.US, "%.2f", value)
    }

    fun total(order: OrdersListItem): String = rupees(order.finalPrice ?: order.price)

    /** "1 x Chicken Biryani (Half), 2 x Coffee" */
    fun itemsSummary(order: OrdersListItem): String =
        order.items.orEmpty().filterNotNull().joinToString(", ") { item ->
            "${item.quantity ?: 0} x ${item.name.orEmpty()}" +
                if (item.isHalfPlate == true) " (Half)" else ""
        }

    /** "Chicken Biryani, Half" */
    fun itemName(item: ItemsItem): String =
        item.name.orEmpty() + if (item.isHalfPlate == true) ", Half" else ""

    /** "9000000002" or "+919000000002" → "90000 00002" */
    fun phone(number: String): String {
        val digits = number.filter { it.isDigit() }
        val local = if (digits.length == 12 && digits.startsWith("91")) digits.drop(2) else digits
        return if (local.length == 10) "${local.take(5)} ${local.drop(5)}" else number
    }

    /** "Arriving 1:45 PM, in 30 min" */
    fun arrival(eta: OrderEta?): String {
        if (eta == null) return "Arrival time not available"
        if (eta.minutes <= 0) return "Arriving now"
        val hours = eta.minutes / 60
        val minutes = eta.minutes % 60
        val remaining = listOfNotNull(
            if (hours > 0) "$hours hr" else null,
            if (minutes > 0) "$minutes min" else null
        ).joinToString(" ")
        return "Arriving ${format("h:mm a", eta.arrivesAt)}, in $remaining"
    }

    /** "Completed 1:05 PM", with the date when it wasn't today. */
    fun completed(order: OrdersListItem): String {
        val millis = completedMillis(order) ?: return "Completed"
        val now = Calendar.getInstance(INDIA)
        val then = Calendar.getInstance(INDIA).apply { timeInMillis = millis }
        val today = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
        return "Completed " + format(if (today) "h:mm a" else "d MMM, h:mm a", millis)
    }

    /** Epoch millis of `completedDateTime`: a number, or ISO-8601 text (UTC when it has no zone). */
    fun completedMillis(order: OrdersListItem): Long? {
        val value = order.completedDateTime ?: return null
        if (value is Number) return value.toLong()
        // SimpleDateFormat reads "123456" after the dot as 123456 ms, so keep three digits.
        val text = value.toString().replace(Regex("""(\.\d{3})\d+"""), "$1")
        return listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss"
        ).firstNotNullOfOrNull { pattern ->
            try {
                SimpleDateFormat(pattern, Locale.US)
                    .apply { timeZone = TimeZone.getTimeZone("UTC") }
                    .parse(text)?.time
            } catch (_: Exception) {
                null
            }
        }
    }
}

/** Last arrival estimate: [minutes] left when it was fetched, and the clock time that gives. */
data class OrderEta(val minutes: Int, val arrivesAt: Long)
