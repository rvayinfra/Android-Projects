package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class LogInResponse(

	@field:SerializedName("LoginResponse")
	val loginResponse: Response? = null
)

data class Response(

	@SerializedName("token")
	val token: String? = null,

	@SerializedName("code")
	val code: String? = null,

	@SerializedName("message")
	val message: String? = null
)
