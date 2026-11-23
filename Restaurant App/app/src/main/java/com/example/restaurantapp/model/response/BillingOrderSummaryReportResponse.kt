package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class BillingOrderSummaryReportResponse(

	@field:SerializedName("List")
	val list: List<ListItem?>? = null
)

data class ListItem(

	@field:SerializedName("cancellations")
	val cancellations: Cancellations? = null,

	@field:SerializedName("period")
	val period: String? = null,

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
