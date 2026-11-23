package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class CouponValidateResponse(

	@field:SerializedName("Response")
	val response: Response? = null
)

data class Response(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
