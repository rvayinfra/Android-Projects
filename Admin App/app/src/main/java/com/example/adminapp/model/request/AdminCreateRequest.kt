package com.example.adminapp.model.request

import com.google.gson.annotations.SerializedName

data class AdminCreateRequest(

	@field:SerializedName("UserSignUpRequest")
	val userSignUpRequest: UserSignUpRequest? = null
)

