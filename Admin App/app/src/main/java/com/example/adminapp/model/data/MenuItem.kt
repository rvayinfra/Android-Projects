package com.example.adminapp.model.data

/*data class MenuItem(
    val id: String,
    val name: String,
    val description: String?,
    val price: String?,   // or Double if you parse
    val images: List<MenuImage> = emptyList()
)*/
data class MenuItem(
    val id: String,
    val name: String,
    val description: String?,
    val price: String?, // Or change to Double if you can
    val quantity: String?, // Add this
    val ingredients: String?, // Add this
    val category: String?, // Add this
    val menutype: String?, // VEG/NON_VEG
    val sessionAvailability: List<String>? = null, // BREAKFAST/LUNCH/DINNER/ALL_DAY
    val isAvailable: Boolean?,
    val isHalfPlateEnabled: Boolean?,
    val halfPlateQuantity: String?, // Optional
    val halfPlatePrice: String?, // Optional
    val halfPlateDescription: String?, // Optional
    val images: List<MenuImage> = emptyList()
)
data class MenuImage(
    val id: String,
    val name: String,
    val type: String
)