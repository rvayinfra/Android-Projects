package com.example.adminapp.ui.state

import android.net.Uri
import com.example.adminapp.model.data.ALL_DAY_SESSION
import com.example.adminapp.model.data.RestaurantSession

data class MenuDetailsUiState(
    val name: String = "",
    val description: String = "",
    val ingredients: String = "",
    val category: String = "",
    // Empty = not specified: the field is left out of the request
    // (server uses ALL_DAY on add, keeps the current value on update).
    val sessions: Set<String> = setOf(ALL_DAY_SESSION),
    /** Sessions the item was saved with: still offered if they were turned off since. */
    val savedSessions: Set<String> = emptySet(),
    /** The restaurant's sessions, on and off. */
    val restaurantSessions: List<RestaurantSession> = emptyList(),
    val isLoadingSessions: Boolean = false,
    val sessionsError: String? = null,
    val quantity: Int = 0,
    /** As typed, e.g. "180" or "99.50". */
    val price: String = "",
    val isItemAvailable: Boolean = true,
    val isVeg: Boolean = true,
    val isHalfPlateEnabled: Boolean = false,
    val halfPlateQuantity: Int = 0,
    val halfPlatePrice: String = "",
    val halfPlateDescription: String = "",
    val menuType : String = "",
    val imageUri: Uri? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val error: String? = null,
    /** The existing item in the form, or null when adding or not loaded yet. */
    val loadedItemId: String? = null,
    /** [formValues] as last saved on the server. */
    val savedValues: List<Any?>? = null
) {
    /** Everything the user can change. */
    fun formValues(): List<Any?> = listOf(
        name, description, category, price, isVeg,
        isHalfPlateEnabled, halfPlatePrice.takeIf { isHalfPlateEnabled }, sessions, imageUri
    )

    val hasChanges: Boolean
        get() = savedValues != null && savedValues != formValues()

    val isComplete: Boolean
        get() = name.isNotBlank() && category.isNotBlank() && price.isPrice() &&
            (!isHalfPlateEnabled || halfPlatePrice.isPrice()) &&
            // An item the server returned without sessions keeps what it has.
            (sessions.isNotEmpty() || (loadedItemId != null && savedSessions.isEmpty()))

    private fun String.isPrice() = (toDoubleOrNull() ?: 0.0) > 0
}