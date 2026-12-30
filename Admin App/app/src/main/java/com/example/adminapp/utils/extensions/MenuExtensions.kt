package com.example.adminapp.utils.extensions

import com.example.adminapp.model.data.ALL_DAY_SESSION
import com.example.adminapp.model.data.MenuImage
import com.example.adminapp.model.data.MenuItem
import com.example.adminapp.model.data.RestaurantSession
import com.example.adminapp.model.data.sessionLabel
import com.example.adminapp.model.data.toRestaurantSession
import com.example.adminapp.model.response.ItemListItem
import com.example.adminapp.model.response.MenuListResponse
import com.example.adminapp.utils.RestaurantTimings
import java.util.Locale

fun MenuListResponse.toMenuItems(): List<MenuItem> =
    menuListResonse?.menuItemList?.categories.orEmpty()
        .flatMap { it?.itemList.orEmpty() }
        .mapNotNull { it?.toMenuItem() }

fun MenuListResponse.toSessions(): List<RestaurantSession> =
    menuListResonse?.menuItemList?.sessionTimings.orEmpty().mapNotNull { it?.toRestaurantSession() }

private fun ItemListItem.toMenuItem(): MenuItem? {
    return MenuItem(
        id = id ?: return null,
        name = name ?: "Unknown",
        description = description,
        price = price?.toString(),
        quantity = quantity,
        ingredients = ingredients,
        category = category,
        menutype = menutype ?: "VEG",
        sessionAvailability = sessionAvailability?.filterNotNull(),
        isAvailable = isAvailable,
        isHalfPlateEnabled = isHalfPlateEnabled,
        halfPlateQuantity = halfPlateQuantity?.toString(),
        halfPlatePrice = halfPlatePrice?.toString(),
        halfPlateDescription = halfPlateDescription,
        images = images.orEmpty().filterNotNull().map {
            MenuImage(id = it.id ?: "", name = it.name ?: "", type = it.type ?: "")
        }
    )
}

/** "180.0" as "180", "99.5" as "99.50". Empty when there is no price. */
fun formatPrice(price: String?): String {
    val amount = price?.toDoubleOrNull()?.takeIf { it > 0 } ?: return ""
    return if (amount % 1.0 == 0.0) amount.toLong().toString() else "%.2f".format(Locale.US, amount)
}

/** When the item is served, e.g. "12 PM – 4 PM, 7 PM – 12 AM" or "24 Hours". */
fun MenuItem.servedTimes(sessions: List<RestaurantSession>): String {
    val keys = sessionAvailability.orEmpty().map { it.uppercase(Locale.ROOT) }
    if (ALL_DAY_SESSION in keys) return "24 Hours"
    return keys.joinToString(", ") { key ->
        sessions.firstOrNull { it.key == key }
            ?.let { "${RestaurantTimings.shortTime(it.open)} – ${RestaurantTimings.shortTime(it.close)}" }
            ?: sessionLabel(key)
    }
}
