package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class FetchETAResponse(

	@field:SerializedName("OrderResponse")
	val orderResponse: OrderResponse? = null
)

data class OrderResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("order")
	val order: Order? = null
)

data class Order(

	@field:SerializedName("coupon")
	val coupon: Any? = null,

	@field:SerializedName("orderId")
	val orderId: String? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null,

	@field:SerializedName("businessName")
	val businessName: String? = null,

	@field:SerializedName("orderStatus")
	val orderStatus: String? = null,

	@field:SerializedName("discount")
	val discount: Any? = null,

	@field:SerializedName("finalPrice")
	val finalPrice: Any? = null,

	@field:SerializedName("createdDateTime")
	val createdDateTime: String? = null,

	@field:SerializedName("completedDateTime")
	val completedDateTime: Any? = null,

	@field:SerializedName("verifiedDateTime")
	val verifiedDateTime: Any? = null,

	@field:SerializedName("customerName")
	val customerName: String? = null,

	@field:SerializedName("verificationCode")
	val verificationCode: Int? = null,

	@field:SerializedName("rejectedDateTime")
	val rejectedDateTime: Any? = null,

	@field:SerializedName("preparedDateTime")
	val preparedDateTime: Any? = null,

	@field:SerializedName("eta")
	val eta: Any? = null,

	@field:SerializedName("etaUpdatedTime")
	val etaUpdatedTime: String? = null,

	@field:SerializedName("rejectedReason")
	val rejectedReason: Any? = null,

	@field:SerializedName("paymentId")
	val paymentId: String? = null,

	@field:SerializedName("price")
	val price: Any? = null,

	@field:SerializedName("customerId")
	val customerId: String? = null,

	@field:SerializedName("acceptedDateTime")
	val acceptedDateTime: Any? = null,

	@field:SerializedName("items")
	val items: List<ItemsItem?>? = null,

	@field:SerializedName("paymentStatus")
	val paymentStatus: String? = null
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
