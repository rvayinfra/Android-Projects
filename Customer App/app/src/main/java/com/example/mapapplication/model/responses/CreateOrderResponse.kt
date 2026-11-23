package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class CreateOrderResponse(

	@field:SerializedName("CreateOrderResponse")
	val createOrderResponse: CreateOrderResponseBody? = null,
)
	data class CreateOrderResponseBody(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("coupon")
	val coupon: String? = null,

	@field:SerializedName("orderId")
	val orderId: String? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null,

	@field:SerializedName("businessName")
	val businessName: String? = null,

	@field:SerializedName("discount")
	val discount: Any? = null,

	@field:SerializedName("finalPrice")
	val finalPrice: Any? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("customerName")
	val customerName: String? = null,

	@field:SerializedName("verificationCode")
	val verificationCode: Int? = null,

	@field:SerializedName("paymentId")
	val paymentId: String? = null,

	@field:SerializedName("price")
	val price: Any? = null,

	@field:SerializedName("customerId")
	val customerId: String? = null,

	@field:SerializedName("items")
	val items: List<ItemsItem?>? = null
)

/*data class ItemsItem(

	@field:SerializedName("quantity")
	val quantity: Int? = null,

	@field:SerializedName("pricePerItem")
	val pricePerItem: Any? = null,

	@field:SerializedName("price")
	val price: Any? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: String? = null
)*/
