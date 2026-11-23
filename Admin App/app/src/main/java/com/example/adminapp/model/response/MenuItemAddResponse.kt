package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class MenuItemAddResponse(

	@field:SerializedName("MenuItemUpdateResponse")
	val menuItemUpdateResponse: MenuItemUpdateResponse? = null
)

data class MenuItemUpdateResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("menuItemId")
	val menuItemId: String? = null
)
