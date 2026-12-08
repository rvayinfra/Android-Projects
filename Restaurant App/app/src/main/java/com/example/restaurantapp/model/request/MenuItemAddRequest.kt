package com.example.restaurantapp.model.request

import com.google.gson.annotations.SerializedName

/** Uses the shared [MenuItemRequest] body (declared in MenuItemUpdateRequest.kt), without `id`. */
data class MenuItemAddRequest(

	@field:SerializedName("MenuItemRequest")
	val menuItemRequest: MenuItemRequest? = null
)
