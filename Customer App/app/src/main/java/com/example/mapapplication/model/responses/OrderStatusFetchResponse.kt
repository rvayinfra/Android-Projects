package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class OrderStatusFetchResponse(

	@field:SerializedName("OrderStatusResponse")
	val orderStatusResponse: OrderStatusResponse? = null
)

data class OrderStatusResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("orderId")
	val orderId: String? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("status")
	val status: String? = null
)
