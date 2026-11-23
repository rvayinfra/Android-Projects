package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class AdminCreateResponse(

	@field:SerializedName("UserSignUpResponse")
	val userSignUpResponse: UserSignUpResponse? = null
)
