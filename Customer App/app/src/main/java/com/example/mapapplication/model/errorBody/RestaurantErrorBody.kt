package com.example.mapapplication.model.errorBody

import com.google.gson.annotations.SerializedName

data class RestaurantErrorBody(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
