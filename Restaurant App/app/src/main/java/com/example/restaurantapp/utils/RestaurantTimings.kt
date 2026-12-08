package com.example.restaurantapp.utils

import com.example.restaurantapp.model.request.SessionTimingSlot
import com.example.restaurantapp.model.request.TimeSlot
import com.example.restaurantapp.utils.enums.MenuSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Client-side checks and helpers for the restaurant timing APIs. All times are India time. */
object RestaurantTimings {

    private const val MINUTES_PER_DAY = 24 * 60
    private val HH_MM = Regex("""^([01]\d|2[0-3]):[0-5]\d$""")

    val INDIA_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    /** Starting slot shown when the restaurant has no operating hours yet. */
    val DEFAULT_OPERATING_SLOT = TimeSlot("08:00", "22:00")

    /** What the backend uses when a restaurant has no session timings of its own. */
    val DEFAULT_SESSION_TIMINGS = listOf(
        SessionTimingSlot(MenuSession.BREAKFAST.name, "06:00", "11:00"),
        SessionTimingSlot(MenuSession.LUNCH.name, "11:30", "16:00"),
        SessionTimingSlot(MenuSession.DINNER.name, "18:30", "23:30"),
    )

    fun isValidTime(time: String): Boolean = HH_MM.matches(time)

    /** True when the slot ends on the next day, e.g. 18:00–02:00. */
    fun endsNextDay(open: String, close: String): Boolean =
        isValidTime(open) && isValidTime(close) && minutes(close) < minutes(open)

    /** Adds minutes to "HH:mm", wrapping past midnight. */
    fun plusMinutes(time: String, add: Int): String {
        val total = ((minutes(time) + add) % MINUTES_PER_DAY + MINUTES_PER_DAY) % MINUTES_PER_DAY
        return toHhMm(total / 60, total % 60)
    }

    fun toHhMm(hour: Int, minute: Int): String = "%02d:%02d".format(Locale.US, hour, minute)

    /** "HH:mm" → (hour, minute); falls back to 00:00 for bad input. */
    fun parseHhMm(time: String): Pair<Int, Int> =
        if (isValidTime(time)) time.substring(0, 2).toInt() to time.substring(3, 5).toInt() else 0 to 0

    /** "2026-12-07T09:00:00.000+05:30" → "07 Dec 2026, 09:00 AM" (India time); input returned if unparsable. */
    fun displayReopenAt(reopenAt: String): String {
        val parsed = listOf("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mmXXX")
            .firstNotNullOfOrNull { pattern ->
                try {
                    SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(reopenAt)
                } catch (_: Exception) {
                    null
                }
            } ?: return reopenAt
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            .apply { timeZone = INDIA_TIME_ZONE }
            .format(parsed)
    }

    private fun minutes(time: String): Int =
        time.substring(0, 2).toInt() * 60 + time.substring(3, 5).toInt()

    /** Half-open [start, end) in minutes; an overnight slot ends past 1440. */
    private fun range(slot: TimeSlot): IntRange {
        val start = minutes(slot.open)
        var end = minutes(slot.close)
        if (end <= start) end += MINUTES_PER_DAY
        return start until end
    }

    private fun overlaps(a: IntRange, b: IntRange): Boolean =
        a.first <= b.last && b.first <= a.last

    /** Slots repeat daily, so also compare against the other slot shifted by a day each way. */
    private fun overlapsDaily(a: TimeSlot, b: TimeSlot): Boolean {
        val ra = range(a)
        val rb = range(b)
        return listOf(0, MINUTES_PER_DAY, -MINUTES_PER_DAY).any { shift ->
            overlaps(ra, (rb.first + shift)..(rb.last + shift))
        }
    }

    /** Returns an error message, or null if the slots are valid. */
    fun validateOperatingHours(slots: List<TimeSlot>): String? {
        if (slots.isEmpty()) return "Add at least one operating slot."
        slots.forEach { slot ->
            if (!isValidTime(slot.open) || !isValidTime(slot.close)) {
                return "Times must be in HH:mm format (got ${slot.open}–${slot.close})."
            }
            if (slot.open == slot.close) {
                return "Slot ${slot.open}–${slot.close} must have different open and close times."
            }
        }
        for (i in slots.indices) for (j in i + 1 until slots.size) {
            if (overlapsDaily(slots[i], slots[j])) {
                return "Slots ${slots[i].open}–${slots[i].close} and " +
                    "${slots[j].open}–${slots[j].close} overlap."
            }
        }
        return null
    }

    /** Returns an error message, or null if the session timings are valid. */
    fun validateSessionTimings(timings: List<SessionTimingSlot>): String? {
        if (timings.isEmpty()) return "Add at least one session timing."
        val allowed = setOf(MenuSession.BREAKFAST.name, MenuSession.LUNCH.name, MenuSession.DINNER.name)
        timings.forEach { t ->
            if (t.session !in allowed) return "Unknown session \"${t.session}\"."
            if (!isValidTime(t.open) || !isValidTime(t.close)) {
                return "${t.session}: times must be in HH:mm format."
            }
            if (t.open == t.close) return "${t.session}: open and close times must differ."
        }
        val duplicate = timings.groupBy { it.session }.entries.firstOrNull { it.value.size > 1 }
        if (duplicate != null) return "${duplicate.key} is listed more than once."
        return null
    }

    /** Formats epoch millis as the backend's reopenAt, e.g. "2026-12-07T09:00:00.000+05:30". */
    fun formatReopenAt(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US)
            .apply { timeZone = INDIA_TIME_ZONE }
            .format(Date(epochMillis))
}
