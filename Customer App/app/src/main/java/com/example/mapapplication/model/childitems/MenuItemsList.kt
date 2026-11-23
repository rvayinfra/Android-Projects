package com.example.mapapplication.model.childitems

import android.graphics.Bitmap

/*@Parcelize
data class MenuItemsList(var id : String?, var name: String?, var description: String?,  var image: Bitmap
                     ) : Parcelable*/
data class MenuItemsList(var code : Int?, var businessId: String?, val menuItemList: MenuItemList?, val message: String?)
data class MenuItemList(
    val categories: List<CategoriesItem?>?)
data class CategoriesItem(
    val name: String?,
    val subcategories: List<SubcategoriesItem?>?)
data class SubcategoriesItem(
    val name: String? = null,
    val itemList: List<ItemList?>?)
data class ItemList(
    var isAvailable: Boolean,
    var itemType: String?,
    var image: Bitmap? = null,
    var quantity: String,
    val halfPlateQuantity: Any?,
    val menuType: String?,
    val description: String?,
    val isHalfPlateEnabled: Boolean = false,
    val halfPlateDescription: Any?,
    val price: Double?,
    val name: String?,
    val ingredients: String?,
    val menuId: String?,
    val halfPlatePrice: Double?,
    val category: String?,
    val subcategory: String?,
    val imageId : String?,

    // ✅ Coil-friendly image URL
    //val imageUrl: String? = null
)