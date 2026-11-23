package com.example.restaurantapp.model.request

import com.google.gson.annotations.SerializedName

data class BillingOrderSummaryRequest(

	@field:SerializedName("OrderSummaryRequest")
	val orderSummaryRequest: OrderSummaryRequest? = null
)

data class OrderSummaryRequest(

	@field:SerializedName("fromDate")
	val fromDate: String? = null,

	@field:SerializedName("toDate")
	val toDate: String? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null
)
