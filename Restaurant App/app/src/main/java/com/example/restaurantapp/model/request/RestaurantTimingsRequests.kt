package com.example.restaurantapp.model.request

import com.google.gson.annotations.SerializedName

// ---- PUT business/temporarilyClosed/{businessId} ----

data class TemporaryCloseUpdateRequest(

	@field:SerializedName("TemporaryCloseRequest")
	val temporaryCloseRequest: TemporaryCloseRequest
)

data class TemporaryCloseRequest(

	@field:SerializedName("closed")
	val closed: Boolean,

	/** ISO-8601 with offset, e.g. "2026-12-07T09:00:00.000+05:30". Null = no automatic reopen. */
	@field:SerializedName("reopenAt")
	val reopenAt: String? = null
)

// ---- PUT business/sessionTimings/{businessId} ----

data class SessionTimingsUpdateRequest(

	@field:SerializedName("SessionTimingsRequest")
	val sessionTimingsRequest: SessionTimingsRequest
)

data class SessionTimingsRequest(

	/** A fixed session left out keeps its values; a custom session left out is deleted. */
	@field:SerializedName("sessionTimings")
	val sessionTimings: List<SessionTimingSlot>,

	/** Day names, e.g. ["SUNDAY"]. Null keeps the current days, empty means none. */
	@field:SerializedName("weeklyOff")
	val weeklyOff: List<String>? = null
)

/** Times are "HH:mm" India time. `close` earlier than `open` means it runs past midnight. */
data class SessionTimingSlot(

	/** Session key, e.g. BREAKFAST. Null for a new custom session: the server makes the key from [name]. */
	@field:SerializedName("session")
	val session: String? = null,

	/** Sent for custom sessions only. */
	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("open")
	val open: String,

	@field:SerializedName("close")
	val close: String,

	@field:SerializedName("enabled")
	val enabled: Boolean
)
