package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class FacilitiesApprovalResponse(

	@field:SerializedName("ApprovalCheckResponse")
	val approvalCheckResponse: ApprovalCheckResponse? = null
)

data class ApprovalCheckResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
