package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class BillingOrderSummaryResponse(

	@field:SerializedName("OrderSummaryResponse")
	val orderSummaryResponse: OrderSummaryResponse? = null
)

data class OrderSummaryResponse(

	@field:SerializedName("cancellations")
	val cancellations: Cancellations? = null,

	@field:SerializedName("period")
	val period: Any? = null,

	@field:SerializedName("ordersCount")
	val ordersCount: Int? = null,

	@field:SerializedName("cancelledOrdersCount")
	val cancelledOrdersCount: Int? = null,

	@field:SerializedName("orders")
	val orders: Orders? = null,

	@field:SerializedName("ordersAmount")
	val ordersAmount: Any? = null,

	@field:SerializedName("cancelledOrdersAmount")
	val cancelledOrdersAmount: Any? = null
)

data class Orders(

	@field:SerializedName("commissionGst")
	val commissionGst: Any? = null,

	@field:SerializedName("payout")
	val payout: Any? = null,

	@field:SerializedName("gst")
	val gst: Any? = null,

	@field:SerializedName("totalSales")
	val totalSales: Any? = null,

	@field:SerializedName("commission")
	val commission: Any? = null
)

data class Cancellations(

	@field:SerializedName("commissionGst")
	val commissionGst: Any? = null,

	@field:SerializedName("payout")
	val payout: Any? = null,

	@field:SerializedName("gst")
	val gst: Any? = null,

	@field:SerializedName("totalSales")
	val totalSales: Any? = null,

	@field:SerializedName("commission")
	val commission: Any? = null
)
