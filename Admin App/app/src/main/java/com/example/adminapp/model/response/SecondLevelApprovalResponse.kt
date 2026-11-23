package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class SecondLevelApprovalResponse(

	@field:SerializedName("OnBoardBusinessResponse")
	val onBoardBusinessResponse: OnBoardBusinessResponse? = null
)
