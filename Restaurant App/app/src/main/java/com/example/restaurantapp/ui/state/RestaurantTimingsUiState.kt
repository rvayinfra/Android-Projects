package com.example.restaurantapp.ui.state

import com.example.restaurantapp.model.request.SessionTimingSlot
import com.example.restaurantapp.model.request.TimeSlot
import com.example.restaurantapp.utils.RestaurantTimings

enum class RestaurantTimingsAction { LOADING, SAVING_TIMINGS, TEMPORARY_CLOSE }

data class RestaurantTimingsUiState(
    /** Editable form values. */
    val operatingHours: List<TimeSlot> = listOf(RestaurantTimings.DEFAULT_OPERATING_SLOT),
    val sessionTimings: List<SessionTimingSlot> = RestaurantTimings.DEFAULT_SESSION_TIMINGS,

    /** Edited since the last successful save (only changed sections are sent). */
    val operatingHoursChanged: Boolean = false,
    val sessionTimingsChanged: Boolean = false,

    /** True once current timings were loaded from the server. */
    val timingsLoaded: Boolean = false,

    /** Closed state from the server or the last close/reopen call; null = not known yet. */
    val isTemporarilyClosed: Boolean? = null,
    val reopenAt: String? = null,

    /** Which call is running, or null when idle. */
    val inProgress: RestaurantTimingsAction? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null,

    /** One-shot: timings saved; the screen goes back, then calls consumeSaveCompleted(). */
    val saveCompleted: Boolean = false
) {
    val isBusy: Boolean get() = inProgress != null
}
