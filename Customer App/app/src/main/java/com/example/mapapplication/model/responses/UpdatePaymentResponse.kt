package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class UpdatePaymentResponse(

	@field:SerializedName("Response")
	val response: PaymentResponse? = null
)

data class PaymentResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
