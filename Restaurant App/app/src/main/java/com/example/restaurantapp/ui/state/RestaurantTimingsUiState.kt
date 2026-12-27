package com.example.restaurantapp.ui.state

import com.example.restaurantapp.model.data.RestaurantSession

enum class RestaurantTimingsAction { LOADING, SAVING_TIMINGS, TEMPORARY_CLOSE }

data class RestaurantTimingsUiState(
    /** Editable form values, filled from the server. */
    val sessions: List<RestaurantSession> = emptyList(),
    /** Day names, e.g. SUNDAY. */
    val weeklyOff: Set<String> = emptySet(),

    /** Edited since the last load or save. */
    val timingsChanged: Boolean = false,

    /** True once current timings were loaded. Saving needs this: custom sessions not sent are deleted. */
    val timingsLoaded: Boolean = false,
    val loadError: String? = null,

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
