package com.example.mapapplication.model.requests

import com.google.gson.annotations.SerializedName

data class UpdateETARequest(

	@field:SerializedName("ETARequest")
	val eTARequest: ETARequest? = null
)

data class ETARequest(

	@field:SerializedName("eta")
	val eta: Any? = null,

	@field:SerializedName("orderId")
	val orderId: String? = null,

	@field:SerializedName("etaUpdateTime")
	val etaUpdateTime: String? = null
)
