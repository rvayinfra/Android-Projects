package com.example.restaurantapp.model.request

import com.google.gson.annotations.SerializedName

data class LogInRequest(

	@field:SerializedName("LoginRequest")
	var loginRequest: Request? = null
)

data class Request(

	@field:SerializedName("username")
	val username: String? = null,

	@field:SerializedName("password")
	val password: String? = null
)
