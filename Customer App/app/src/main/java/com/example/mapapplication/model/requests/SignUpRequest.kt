package com.example.mapapplication.model.requests

import com.google.gson.annotations.SerializedName

data class SignUpRequest(
	@SerializedName("CustomerSignUpRequest")
	var customerSignUpRequest: CustomerSignUpRequest? = null
)

data class CustomerSignUpRequest(
	var firstName: String? = null,
	var lastName: String? = null,
	var mobileNumber: Long? = null,
	var dateOfBirth: String? = null,
	var email: String? = null
)

