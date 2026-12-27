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

    @field:SerializedName("sessionAvailability")
    val sessionAvailability: List<String?>? = null
)

data class CategoriesItem(

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("itemList")
    val itemList: List<ItemListItem?>? = null
)

data class SessionTiming(

    /** Session key, e.g. BREAKFAST, or the key of a custom session. */
    @field:SerializedName("session")
    val session: String? = null,

    /** Display name, e.g. "Evening Snacks". */
    @field:SerializedName("name")
    val name: String? = null,

    /** "HH:mm" */
    @field:SerializedName("open")
    val open: String? = null,

    /** "HH:mm" */
    @field:SerializedName("close")
    val close: String? = null,

    @field:SerializedName("enabled")
    val enabled: Boolean? = null,

    /** True for sessions the restaurant added itself. */
    @field:SerializedName("custom")
    val custom: Boolean? = null
)

data class MenuItemList(

    @field:SerializedName("categories")
    val categories: List<CategoriesItem?>? = null,

    /** Sessions open right now, e.g. ["BREAKFAST"]. */
    @field:SerializedName("activeSessions")
    val activeSessions: List<String?>? = null,

    /** Only seen as null so far; Any? so an unexpected shape can't break parsing. */
    @field:SerializedName("nextSession")
    val nextSession: Any? = null,

    @field:SerializedName("sessionTimings")
    val sessionTimings: List<SessionTiming?>? = null
)

data class ImagesItem(

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("type")
    val type: String? = null
)