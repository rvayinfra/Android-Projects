package com.example.restaurantapp.model.data

data class MenuItem(
    val id: String,
    val name: String,
    val description: String?,
    val price: String?,
    val quantity: String?,
    val ingredients: String?,
    val category: String?,
    val subcategory: String?,
    val itemType: String?,
    val menutype: String?,
    val isAvailable: Boolean?,
    val isHalfPlateEnabled: Boolean?,
    val halfPlateQuantity: String?,
    val halfPlatePrice: String?,
    val halfPlateDescription: String?,
    val images: List<MenuImage> = emptyList()
)
data class MenuImage(
    val id: String,
    val name: String,
    val type: String
)