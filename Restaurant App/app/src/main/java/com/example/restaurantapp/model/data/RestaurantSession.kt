package com.example.restaurantapp.model.data

import com.example.restaurantapp.model.request.SessionTimingSlot
import com.example.restaurantapp.model.response.SessionTiming
import java.util.Locale

/** `sessionAvailability` value for items served whenever the restaurant is open. */
const val ALL_DAY_SESSION = "ALL_DAY"

/** One menu session of a restaurant (Breakfast, Lunch, … or a custom one). */
data class RestaurantSession(
    /** Server key, e.g. EVENING_SNACKS. Null for a custom session that isn't saved yet. */
    val key: String?,
    val name: String,
    /** "HH:mm" India time. */
    val open: String,
    val close: String,
    val enabled: Boolean,
    val custom: Boolean
) {
    fun toRequest() = SessionTimingSlot(
        session = key,
        name = name.trim().takeIf { custom },
        open = open,
        close = close,
        enabled = enabled
    )
}

/** Null when the server left out the key or a time. */
fun SessionTiming.toRestaurantSession(): RestaurantSession? {
    val key = session?.uppercase(Locale.ROOT) ?: return null
    return RestaurantSession(
        key = key,
        name = name?.takeIf { it.isNotBlank() } ?: sessionLabel(key),
        open = open ?: return null,
        close = close ?: return null,
        enabled = enabled != false,
        custom = custom == true
    )
}

/** Fallback label when only the key is known: "EVENING_SNACKS" → "Evening Snacks". */
fun sessionLabel(key: String): String =
    key.split('_').filter { it.isNotEmpty() }.joinToString(" ") { word ->
        word.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase(Locale.ROOT) }
    }
