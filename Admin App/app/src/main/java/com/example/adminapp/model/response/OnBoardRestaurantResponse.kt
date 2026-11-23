package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class OnBoardRestaurantResponse(

	@field:SerializedName("OnBoardBusinessResponse")
	val onBoardBusinessResponse: OnBoardBusinessResponse? = null
)

data class OnBoardBusinessResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
