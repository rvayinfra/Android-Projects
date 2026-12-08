package com.example.restaurantapp.utils.enums

/** Values accepted by the backend's `sessionAvailability` field. */
enum class MenuSession(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    ALL_DAY("All Day");

    companion object {
        fun fromApi(values: List<String?>?): Set<MenuSession> =
            values.orEmpty().mapNotNull { v ->
                entries.firstOrNull { it.name.equals(v, ignoreCase = true) }
            }.toSet()
    }
}
