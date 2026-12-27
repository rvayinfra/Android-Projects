package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

/** Response of GET and PUT business/sessionTimings/{businessId}. */
data class MenuTimingsResponse(

	@field:SerializedName("MenuTimingsResponse")
	val menuTimings: MenuTimings? = null
) {
	companion object {
		const val CODE_RETRIEVED = "69"
		const val CODE_UPDATED = "42"
	}
}

data class MenuTimings(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("sessionTimings")
	val sessionTimings: List<SessionTiming?>? = null,

	/** Day names, e.g. ["SUNDAY"]. */
	@field:SerializedName("weeklyOff")
	val weeklyOff: List<String?>? = null
)
