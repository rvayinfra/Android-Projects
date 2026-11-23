package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class SignInResponse(

	@field:SerializedName("CustomerSignInResponse")
	val customerSignInResponse: CustomerSignInResponse? = null
)

data class CustomerSignInResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("userId")
	val userId: String? = null,

	@field:SerializedName("deviceId")
	val deviceId: String? = null
)
