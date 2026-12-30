package com.example.adminapp.utils

import com.example.adminapp.model.data.RestaurantSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Client-side checks and helpers for the restaurant timing APIs. All times are India time. */
object RestaurantTimings {

    private const val MINUTES_PER_DAY = 24 * 60
    private val HH_MM = Regex("""^([01]\d|2[0-3]):[0-5]\d$""")

    val INDIA_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    /** Limit set by the backend, fixed sessions included. */
    const val MAX_SESSIONS = 10

    /** Values accepted in `weeklyOff`. */
    val WEEK_DAYS = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")

    /** Starting values for "Add custom session": the gap between the default Late Night and Breakfast. */
    val NEW_CUSTOM_SESSION = RestaurantSession(
        key = null, name = "", open = "04:00", close = "06:00", enabled = true, custom = true
    )

    fun isValidTime(time: String): Boolean = HH_MM.matches(time)

    /** True when the session ends on the next day, e.g. 18:00–02:00. */
    fun endsNextDay(open: String, close: String): Boolean =
        isValidTime(open) && isValidTime(close) && minutes(close) < minutes(open)

    fun toHhMm(hour: Int, minute: Int): String = "%02d:%02d".format(Locale.US, hour, minute)

    /** "HH:mm" → (hour, minute); falls back to 00:00 for bad input. */
    fun parseHhMm(time: String): Pair<Int, Int> =
        if (isValidTime(time)) time.substring(0, 2).toInt() to time.substring(3, 5).toInt() else 0 to 0

    /** "18:30" → "6:30 PM". */
    fun displayTime(time: String): String {
        val (hour, minute) = parseHhMm(time)
        val hour12 = if (hour % 12 == 0) 12 else hour % 12
        return "%d:%02d %s".format(Locale.US, hour12, minute, if (hour < 12) "AM" else "PM")
    }

    /** Like [displayTime], but "6 PM" on the hour. */
    fun shortTime(time: String): String = displayTime(time).replace(":00", "")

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

    /** Half-open [start, end) in minutes; an overnight session ends past 1440. */
    private fun range(slot: RestaurantSession): IntRange {
        val start = minutes(slot.open)
        var end = minutes(slot.close)
        if (end <= start) end += MINUTES_PER_DAY
        return start until end
    }

    private fun overlaps(a: IntRange, b: IntRange): Boolean =
        a.first <= b.last && b.first <= a.last

    /** Sessions repeat daily, so also compare against the other session shifted by a day each way. */
    private fun overlapsDaily(a: RestaurantSession, b: RestaurantSession): Boolean {
        val ra = range(a)
        val rb = range(b)
        return listOf(0, MINUTES_PER_DAY, -MINUTES_PER_DAY).any { shift ->
            overlaps(ra, (rb.first + shift)..(rb.last + shift))
        }
    }

    /** Same rules as the backend. Returns an error message, or null if the timings are valid. */
    fun validateMenuTimings(sessions: List<RestaurantSession>, weeklyOff: Set<String>): String? {
        if (sessions.size > MAX_SESSIONS) return "A restaurant can have at most $MAX_SESSIONS sessions."
        sessions.forEach { s ->
            if (s.name.isBlank()) return "Enter a name for the custom session."
            if (!isValidTime(s.open) || !isValidTime(s.close)) return "${s.name}: times must be in HH:mm format."
            if (s.open == s.close) return "${s.name}: open and close times must differ."
        }
        sessions.groupBy { it.name.trim().lowercase(Locale.ROOT) }.values.firstOrNull { it.size > 1 }?.let {
            return "A session named ${it.first().name.trim()} already exists. Pick another name."
        }

        val on = sessions.filter { it.enabled }
        if (on.isEmpty()) return "At least one session should be turned on."
        for (i in on.indices) for (j in i + 1 until on.size) {
            if (overlapsDaily(on[i], on[j])) {
                return "${on[i].name} ${on[i].open}–${on[i].close} and " +
                    "${on[j].name} ${on[j].open}–${on[j].close} overlap."
            }
        }

        if (weeklyOff.containsAll(WEEK_DAYS)) return "A restaurant cannot be off on all seven days."
        return null
    }

    /** Formats epoch millis as the backend's reopenAt, e.g. "2026-12-07T09:00:00.000+05:30". */
    fun formatReopenAt(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US)
            .apply { timeZone = INDIA_TIME_ZONE }
            .format(Date(epochMillis))
}
