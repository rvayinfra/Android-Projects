package com.example.adminapp.ui.state


data class FacilitiesUiState(
    //val kitchenHygiene: String = "NO",
    val kitchenHygiene: String? = null,
    val airConditioning: String = "NO",
    val purifiedWater: String = "NO",
    val seatingCapacity: String? = null,
    val restaurantCleanliness: String? = null,
    val carParkingCapacity: String? = null,
    val restroomCleanliness: String? = null,
    val restaurantAmbiance: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    /** The two tick boxes are optional; everything else must be filled. */
    val canSubmit: Boolean
        get() = listOf(
            kitchenHygiene, seatingCapacity, restaurantCleanliness,
            carParkingCapacity, restroomCleanliness, restaurantAmbiance
        ).none { it.isNullOrBlank() }
}
