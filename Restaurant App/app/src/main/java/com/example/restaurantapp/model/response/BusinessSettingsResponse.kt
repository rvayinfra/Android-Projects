package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

/**
 * Response of the temporarilyClosed API.
 * Envelope: {"OnBoardBusinessResponse": {code, id, message}}.
 */
data class BusinessSettingsResponse(

	@field:SerializedName("OnBoardBusinessResponse")
	val onBoardBusinessResponse: OnBoardBusinessResponse? = null
) {
	companion object {
		const val CODE_TEMPORARY_CLOSE_UPDATED = "39"
	}
}

data class OnBoardBusinessResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("message")
	val message: String? = null
)
