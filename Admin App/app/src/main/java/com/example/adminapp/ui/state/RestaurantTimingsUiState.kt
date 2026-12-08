package com.example.adminapp.ui.state

import com.example.adminapp.model.request.SessionTimingSlot
import com.example.adminapp.model.request.TimeSlot
import com.example.adminapp.utils.RestaurantTimings

enum class RestaurantTimingsAction { LOADING, SAVING_TIMINGS, TEMPORARY_CLOSE }

data class RestaurantTimingsUiState(
    /** Editable form values. */
    val operatingHours: List<TimeSlot> = listOf(RestaurantTimings.DEFAULT_OPERATING_SLOT),
    val sessionTimings: List<SessionTimingSlot> = RestaurantTimings.DEFAULT_SESSION_TIMINGS,

    /** Edited since the last successful save (edit mode only sends changed sections). */
    val operatingHoursChanged: Boolean = false,
    val sessionTimingsChanged: Boolean = false,

    /** True once current timings were loaded from the server (edit mode). */
    val timingsLoaded: Boolean = false,

    /** Closed state from the server or the last close/reopen call; null = not known yet. */
    val isTemporarilyClosed: Boolean? = null,
    val reopenAt: String? = null,

    /** Which call is running, or null when idle. */
    val inProgress: RestaurantTimingsAction? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null,

    /** One-shot: timings saved; the screen navigates on, then calls consumeSaveCompleted(). */
    val saveCompleted: Boolean = false
) {
    val isBusy: Boolean get() = inProgress != null
}
