package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class ManagersCreateResponse(

	@field:SerializedName("UserSignUpResponse")
	val userSignUpResponse: UserSignUpResponse? = null
)

data class UserSignUpResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
