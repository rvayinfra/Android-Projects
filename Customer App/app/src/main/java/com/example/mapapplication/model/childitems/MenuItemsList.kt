package com.example.mapapplication.model.childitems

import android.graphics.Bitmap

/*@Parcelize
data class MenuItemsList(var id : String?, var name: String?, var description: String?,  var image: Bitmap
                     ) : Parcelable*/
data class MenuItemsList(var code : Int?, var businessId: String?, val menuItemList: MenuItemList?, val message: String?)
data class MenuItemList(
    val categories: List<CategoriesItem?>?)
data class SessionTiming(
    val session: String,
    val open: String?,
    val close: String?
)

/** "LUNCH" -> "Lunch", "ALL_DAY" -> "All day" */
fun String.toSessionLabel(): String =
    lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }

data class CategoriesItem(
    val name: String?,
    val itemList: List<ItemList?>?)
data class ItemList(
    var isAvailable: Boolean,
    var image: Bitmap? = null,
    var quantity: String,
    val halfPlateQuantity: String?,
    val menuType: String?,
    val description: String?,
    val isHalfPlateEnabled: Boolean = false,
    val halfPlateDescription: String?,
    val price: Double?,
    val name: String?,
    val ingredients: String?,
    val menuId: String?,
    val halfPlatePrice: Double?,
    val category: String?,
    /** Sessions the item is served in: BREAKFAST, LUNCH, DINNER or ALL_DAY */
    val sessionAvailability: List<String>,
    val imageId : String?,

    // ✅ Coil-friendly image URL
    //val imageUrl: String? = null
)