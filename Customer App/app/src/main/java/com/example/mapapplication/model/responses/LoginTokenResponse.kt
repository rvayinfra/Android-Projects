package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class LoginTokenResponse(

	@field:SerializedName("LoginResponse")
	val loginResponse: LoginResponse? = null
)

data class LoginResponse(

	@field:SerializedName("token")
	val token: String? = null
)
