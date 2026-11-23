package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class FirstLevelApprovalResponse(

	@field:SerializedName("OnBoardBusinessResponse")
	val onBoardBusinessResponse: OnBoardBusinessResponse? = null
)
