package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class AdminListResponse(

	@field:SerializedName("BusinessUserListResponse")
	val businessUserListResponse: AdminBusinessUserListResponse? = null
)

data class AdminBusinessListItem(

	@field:SerializedName("lastName")
	val lastName: String? = null,

	@field:SerializedName("address")
	val address: String? = null,

	@field:SerializedName("gender")
	val gender: String? = null,

	@field:SerializedName("mobileNumber")
	val mobileNumber: Long? = null,

	@field:SerializedName("roles")
	val roles: List<String?>? = null,

	@field:SerializedName("businessId")
	val businessId: Any? = null,

	@field:SerializedName("dateOfBirth")
	val dateOfBirth: String? = null,

	@field:SerializedName("userName")
	val userName: String? = null,

	@field:SerializedName("firstName")
	val firstName: String? = null,

	@field:SerializedName("password")
	val password: Any? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("businessType")
	val businessType: Any? = null,

	@field:SerializedName("region")
	val region: Any? = null
)

data class AdminBusinessUserListResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("businessList")
	val businessList: List<AdminBusinessListItem?>? = null
)
