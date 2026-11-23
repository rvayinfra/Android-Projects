package com.example.adminapp.model.request

import com.google.gson.annotations.SerializedName

data class ManagersCreateRequest(

	@field:SerializedName("UserSignUpRequest")
	val userSignUpRequest: UserSignUpRequest? = null
)

data class UserSignUpRequest(

	@field:SerializedName("firstName")
	val firstName: String? = null,

	@field:SerializedName("lastName")
	val lastName: Any? = null,

	@field:SerializedName("password")
	val password: String? = null,

	@field:SerializedName("gender")
	val gender: String? = null,

	@field:SerializedName("mobileNumber")
	val mobileNumber: String? = null,

	@field:SerializedName("roles")
	val roles: List<String?>? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null,

	@field:SerializedName("dateOfBirth")
	val dateOfBirth: String? = null,

	@field:SerializedName("userName")
	val userName: String? = null,

	@field:SerializedName("businessType")
	val businessType: String? = null,

	@field:SerializedName("region")
	val region: String? = null
)
