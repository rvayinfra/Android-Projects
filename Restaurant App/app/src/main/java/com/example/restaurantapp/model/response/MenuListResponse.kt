package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class MenuListResponse(

    @field:SerializedName("MenuListResonse")
    val menuListResonse: MenuListResonse? = null
)

data class MenuListResonse(

    @field:SerializedName("code")
    val code: String? = null,

    @field:SerializedName("businessId")
    val businessId: String? = null,

    @field:SerializedName("menuItemList")
    val menuItemList: MenuItemList? = null,

    @field:SerializedName("message")
    val message: String? = null
)

data class ItemListItem(

    @field:SerializedName("isAvailable")
    val isAvailable: Boolean? = null,

    @field:SerializedName("itemType")
    val itemType: String? = null,

    @field:SerializedName("images")
    val images: List<ImagesItem?>? = null,

    @field:SerializedName("quantity")
    val quantity: String? = null,

    @field:SerializedName("halfPlateQuantity")
    val halfPlateQuantity: Any? = null,

    @field:SerializedName("menutype")
    val menutype: String? = null,

    @field:SerializedName("description")
    val description: String? = null,

    @field:SerializedName("isHalfPlateEnabled")
    val isHalfPlateEnabled: Boolean? = null,

    @field:SerializedName("halfPlateDescription")
    val halfPlateDescription: String? = null,

    @field:SerializedName("price")
    val price: Any? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("ingredients")
    val ingredients: String? = null,

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("halfPlatePrice")
    val halfPlatePrice: Any? = null,

    @field:SerializedName("category")
    val category: String? = null,

    @field:SerializedName("subcategory")
    val subcategory: String? = null
)

data class SubcategoriesItem(

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("itemList")
    val itemList: List<ItemListItem?>? = null
)

data class CategoriesItem(

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("subcategories")
    val subcategories: List<SubcategoriesItem?>? = null
)

data class MenuItemList(

    @field:SerializedName("categories")
    val categories: List<CategoriesItem?>? = null
)

data class ImagesItem(

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("type")
    val type: String? = null
)