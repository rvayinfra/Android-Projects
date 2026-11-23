package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class SignUpResponse(
	@SerializedName("CustomerSignUpResponse")
	val customerSignUpResponse: CustomerSignUpResponse? = null
)

data class CustomerSignUpResponse(
	val code: String? = null,
	val message: String? = null,
	val userId: String? = null,
	val deviceId: String? = null
)

