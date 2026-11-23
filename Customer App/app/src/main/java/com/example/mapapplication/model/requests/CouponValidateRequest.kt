package com.example.mapapplication.model.requests

import com.google.gson.annotations.SerializedName

data class CouponValidateRequest(

	@field:SerializedName("CouponValidationRequest")
    var couponValidationRequest: CouponValidationRequest? = null
)

data class CouponValidationRequest(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("orderAmount")
	val orderAmount: Double? = null
)
