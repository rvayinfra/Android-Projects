package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class UpdateETAResponse(

	@field:SerializedName("Response")
	val response: ETAResponse? = null
)

data class ETAResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
