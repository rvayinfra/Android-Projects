package com.example.mapapplication.model.menuList

import com.google.gson.annotations.SerializedName

data class MenuListResponse(

	@field:SerializedName("MenuListResonse")
	val menuListResonse: MenuListResonse? = null
)

data class ImagesItemReseponse(

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("type")
	val type: String? = null
)

data class MenuItemListResponse(

	@field:SerializedName("categories")
	val categories: List<CategoriesItemResponse?>? = null,

	/** Sessions currently open, e.g. ["LUNCH"]. Empty when the restaurant is between sessions. */
	@field:SerializedName("activeSessions")
	val activeSessions: List<String?>? = null,

	@field:SerializedName("nextSession")
	val nextSession: SessionTimingResponse? = null,

	@field:SerializedName("sessionTimings")
	val sessionTimings: List<SessionTimingResponse?>? = null
)

data class SessionTimingResponse(

	/** BREAKFAST, LUNCH or DINNER */
	@field:SerializedName("session")
	val session: String? = null,

	/** "HH:mm" */
	@field:SerializedName("open")
	val open: String? = null,

	/** "HH:mm" */
	@field:SerializedName("close")
	val close: String? = null
)

data class ItemListItemResponse(

	@field:SerializedName("isAvailable")
	val isAvailable: Boolean? = null,

	@field:SerializedName("images")
	val images: List<ImagesItemReseponse?>? = null,

	@field:SerializedName("quantity")
	val quantity: String? = null,

	@field:SerializedName("halfPlateQuantity")
	val halfPlateQuantity: String? = null,

	@field:SerializedName("menutype")
	val menutype: String? = null,

	@field:SerializedName("description")
	val description: String? = null,

	@field:SerializedName("isHalfPlateEnabled")
	val isHalfPlateEnabled: Boolean? = false,

	@field:SerializedName("halfPlateDescription")
	val halfPlateDescription: String? = null,

	@field:SerializedName("price")
	val price: Double? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("ingredients")
	val ingredients: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("halfPlatePrice")
	val halfPlatePrice: Double? = null,

	@field:SerializedName("category")
	val category: String? = null,

	/** e.g. ["LUNCH","DINNER"]; values are BREAKFAST, LUNCH, DINNER or ALL_DAY. Null/empty is treated as ALL_DAY */
	@field:SerializedName("sessionAvailability")
	val sessionAvailability: List<String?>? = null
)

data class CategoriesItemResponse(

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("itemList")
	val itemList: List<ItemListItemResponse?>? = null
)

data class MenuListResonse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null,

	@field:SerializedName("menuItemList")
	val menuItemList: MenuItemListResponse? = null,

	@field:SerializedName("message")
	val message: String? = null
)
