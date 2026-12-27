package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

/**
 * Response of the temporarilyClosed API.
 * Same envelope as onboarding: {"OnBoardBusinessResponse": {code, id, message}}.
 */
data class BusinessSettingsResponse(

	@field:SerializedName("OnBoardBusinessResponse")
	val onBoardBusinessResponse: OnBoardBusinessResponse? = null
) {
	companion object {
		const val CODE_TEMPORARY_CLOSE_UPDATED = "39"
	}
}
