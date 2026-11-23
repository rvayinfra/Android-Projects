package com.example.mapapplication.model.requests

import com.google.gson.annotations.SerializedName

data class CreateOrderRequest(

	@field:SerializedName("CreateOrderRequest")
	var createOrderRequest: CreateOrderRequestBody? = null,
)
	data class CreateOrderRequestBody(

	@field:SerializedName("coupon")
	var coupon: String? = null,

	@field:SerializedName("price")
	var price: Double? = null,

	@field:SerializedName("customerId")
	var customerId: String? = null,

	@field:SerializedName("businessId")
	var businessId: String? = null,

	@field:SerializedName("businessName")
	var businessName: String? = null,

	@field:SerializedName("discount")
	var discount: Double? = null,

	@field:SerializedName("finalPrice")
	var finalPrice: Double? = null,

	@field:SerializedName("items")
	var items: List<ItemsItem?>? = null,

	@field:SerializedName("customerName")
	var customerName: String? = null
)

data class ItemsItem(

	@field:SerializedName("quantity")
	val quantity: Int? = null,

	@field:SerializedName("pricePerItem")
	val pricePerItem: Double? = null,

	@field:SerializedName("price")
	val price: Double? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("ishalfPlate")
	val isHalfPlate: Boolean = false

)
