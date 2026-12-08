package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

/**
 * Response of the restaurant timing APIs (operatingHours, temporarilyClosed, sessionTimings).
 * Same envelope as onboarding: {"OnBoardBusinessResponse": {code, id, message}}.
 */
data class BusinessSettingsResponse(

	@field:SerializedName("OnBoardBusinessResponse")
	val onBoardBusinessResponse: OnBoardBusinessResponse? = null
) {
	companion object {
		const val CODE_OPERATING_HOURS_UPDATED = "38"
		const val CODE_TEMPORARY_CLOSE_UPDATED = "39"
		const val CODE_SESSION_TIMINGS_UPDATED = "42"
	}
}
