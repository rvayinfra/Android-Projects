package com.example.restaurantapp.model.request

import com.google.gson.annotations.SerializedName

/** A daily slot in "HH:mm" India time. `close` earlier than `open` means it runs past midnight. */
data class TimeSlot(

	@field:SerializedName("open")
	val open: String,

	@field:SerializedName("close")
	val close: String
)

// ---- PUT business/operatingHours/{businessId} ----

data class OperatingHoursUpdateRequest(

	@field:SerializedName("OperatingHoursRequest")
	val operatingHoursRequest: OperatingHoursRequest
)

data class OperatingHoursRequest(

	@field:SerializedName("operatingHours")
	val operatingHours: List<TimeSlot>
)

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

	@field:SerializedName("sessionTimings")
	val sessionTimings: List<SessionTimingSlot>
)

data class SessionTimingSlot(

	/** BREAKFAST, LUNCH or DINNER. */
	@field:SerializedName("session")
	val session: String,

	@field:SerializedName("open")
	val open: String,

	@field:SerializedName("close")
	val close: String
)
