package com.example.mapapplication.model.requests

import com.google.gson.annotations.SerializedName

data class LoginTokenRequest(

	@field:SerializedName("LoginRequest")
	val loginRequest: LoginRequest? = null
)

data class LoginRequest(

	@field:SerializedName("password")
	var password: String? = null,

	@field:SerializedName("username")
	var username: String? = null
)
