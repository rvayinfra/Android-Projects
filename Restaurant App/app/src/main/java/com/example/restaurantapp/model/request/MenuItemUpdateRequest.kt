package com.example.restaurantapp.model.request

import com.google.gson.annotations.SerializedName

data class MenuItemUpdateRequest(

	@field:SerializedName("MenuItemRequest")
	val menuItemRequest: MenuItemRequest? = null
)

/**
 * Body for both addMenuItem and updateMenuItem (add omits [id]).
 * Null fields are not serialized: leaving [sessionAvailability] out means
 * ALL_DAY on add and "keep current value" on update.
 */
data class MenuItemRequest(

	@field:SerializedName("isAvailable")
	val isAvailable: Boolean? = null,

	@field:SerializedName("quantity")
	val quantity: String? = null,

	@field:SerializedName("halfPlateQuantity")
	val halfPlateQuantity: String? = null,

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

	/** ["ALL_DAY"], or keys of sessions that are turned on. */
	@field:SerializedName("sessionAvailability")
	val sessionAvailability: List<String>? = null
)
