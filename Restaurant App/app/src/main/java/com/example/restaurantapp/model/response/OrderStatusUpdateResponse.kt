package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class OrderStatusUpdateResponse(

	@field:SerializedName("Response")
	val response: OrderUpdateResponse? = null
)

data class OrderUpdateResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
