package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.request.SessionTimingSlot
import com.example.adminapp.model.request.TimeSlot
import com.example.adminapp.model.response.BusinessSettingsResponse
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.RestaurantTimingsAction
import com.example.adminapp.ui.state.RestaurantTimingsUiState
import com.example.adminapp.utils.RestaurantTimings
import com.example.adminapp.utils.enums.MenuSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

/**
 * Restaurant timing settings: operating hours, meal session timings, and temporary close/reopen.
 * Used by RestaurantTimingsScreen (onboarding + edit) and the Profile tab's availability card.
 */
@HiltViewModel
class RestaurantTimingsViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IRestaurantTimingsViewModel {

    private val _uiState = MutableStateFlow(RestaurantTimingsUiState())
    override val uiState: StateFlow<RestaurantTimingsUiState> = _uiState.asStateFlow()

    // ---------- loading (edit mode) ----------

    /** Pre-fills the form with the restaurant's current operating hours and session timings (getBusiness). */
    override fun loadCurrentTimings(businessId: String) {
        if (_uiState.value.timingsLoaded || _uiState.value.isBusy) return

        viewModelScope.launch {
            _uiState.update { it.copy(inProgress = RestaurantTimingsAction.LOADING) }
            try {
                val response = repository.getBusinessDetails(businessId)
                val business = response.body()?.businessResponse?.business

                val hours = business?.operatingHours.orEmpty().filterNotNull().mapNotNull { s ->
                    val open = s.open ?: return@mapNotNull null
                    val close = s.close ?: return@mapNotNull null
                    TimeSlot(open, close)
                }
                val sessionsFromServer = business?.sessionTimings.orEmpty().filterNotNull().mapNotNull { t ->
                    val session = t.session ?: return@mapNotNull null
                    val open = t.open ?: return@mapNotNull null
                    val close = t.close ?: return@mapNotNull null
                    SessionTimingSlot(session.uppercase(), open, close)
                }
                // Keep BREAKFAST, LUNCH, DINNER order; fill any missing one with the backend default.
                val sessions = RestaurantTimings.DEFAULT_SESSION_TIMINGS.map { default ->
                    sessionsFromServer.firstOrNull { it.session == default.session } ?: default
                }

                _uiState.update {
                    it.copy(
                        // Older restaurants have no hours yet: keep the default slot in the form.
                        operatingHours = if (it.operatingHoursChanged || hours.isEmpty()) it.operatingHours else hours,
                        sessionTimings = if (it.sessionTimingsChanged) it.sessionTimings else sessions,
                        timingsLoaded = response.isSuccessful && business != null,
                        isTemporarilyClosed = business?.temporarilyClosed ?: it.isTemporarilyClosed,
                        reopenAt = if (business != null) business.reopenAt else it.reopenAt,
                        inProgress = null
                    )
                }
            } catch (_: Exception) {
                // Not fatal: the defaults stay in the form.
                _uiState.update { it.copy(inProgress = null) }
            }
        }
    }

    override fun syncAvailability(temporarilyClosed: Boolean?, reopenAt: String?) {
        if (temporarilyClosed == null) return
        _uiState.update {
            // Don't overwrite while a close/reopen call is running.
            if (it.inProgress == RestaurantTimingsAction.TEMPORARY_CLOSE) it
            else it.copy(isTemporarilyClosed = temporarilyClosed, reopenAt = reopenAt)
        }
    }

    // ---------- form edits ----------

    override fun addOperatingSlot() {
        _uiState.update { s ->
            // Suggest a slot starting where the last one closes.
            val start = s.operatingHours.lastOrNull()?.close ?: RestaurantTimings.DEFAULT_OPERATING_SLOT.open
            s.copy(
                operatingHours = s.operatingHours + TimeSlot(start, RestaurantTimings.plusMinutes(start, 4 * 60)),
                operatingHoursChanged = true
            )
        }
    }

    override fun removeOperatingSlot(index: Int) {
        _uiState.update { s ->
            if (s.operatingHours.size <= 1 || index !in s.operatingHours.indices) s
            else s.copy(
                operatingHours = s.operatingHours.filterIndexed { i, _ -> i != index },
                operatingHoursChanged = true
            )
        }
    }

    override fun updateOperatingSlot(index: Int, slot: TimeSlot) {
        _uiState.update { s ->
            if (index !in s.operatingHours.indices) s
            else s.copy(
                operatingHours = s.operatingHours.mapIndexed { i, old -> if (i == index) slot else old },
                operatingHoursChanged = true
            )
        }
    }

    override fun updateSessionTiming(session: MenuSession, open: String, close: String) {
        _uiState.update { s ->
            s.copy(
                sessionTimings = s.sessionTimings.map {
                    if (it.session == session.name) it.copy(open = open, close = close) else it
                },
                sessionTimingsChanged = true
            )
        }
    }

    // ---------- save ----------

    override fun saveTimings(businessId: String, onlyChanged: Boolean, includeOperatingHours: Boolean) {
        val s = _uiState.value
        if (s.isBusy) return

        val sendHours = includeOperatingHours && (!onlyChanged || s.operatingHoursChanged)
        val sendSessions = !onlyChanged || s.sessionTimingsChanged
        if (!sendHours && !sendSessions) {
            return fail("No changes to save.")
        }

        if (sendHours) RestaurantTimings.validateOperatingHours(s.operatingHours)?.let { return fail(it) }
        if (sendSessions) RestaurantTimings.validateSessionTimings(s.sessionTimings)?.let { return fail(it) }

        viewModelScope.launch {
            _uiState.update {
                it.copy(inProgress = RestaurantTimingsAction.SAVING_TIMINGS, successMessage = null, errorMessage = null)
            }
            try {
                if (sendHours) {
                    call(
                        expectedCode = BusinessSettingsResponse.CODE_OPERATING_HOURS_UPDATED,
                        fallbackError = "Failed to update operating hours"
                    ) { repository.updateOperatingHours(businessId, s.operatingHours) }
                    _uiState.update { it.copy(operatingHoursChanged = false) }
                }
                if (sendSessions) {
                    call(
                        expectedCode = BusinessSettingsResponse.CODE_SESSION_TIMINGS_UPDATED,
                        fallbackError = "Failed to update session timings"
                    ) { repository.updateSessionTimings(businessId, s.sessionTimings) }
                    _uiState.update { it.copy(sessionTimingsChanged = false) }
                }
                _uiState.update {
                    it.copy(inProgress = null, successMessage = "Timings saved.", saveCompleted = true)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(inProgress = null, errorMessage = e.message ?: "Failed to save timings") }
            }
        }
    }

    override fun consumeSaveCompleted() {
        _uiState.update { it.copy(saveCompleted = false) }
    }

    // ---------- temporary close ----------

    override fun closeTemporarily(businessId: String, reopenAtMillis: Long?) {
        if (reopenAtMillis != null && reopenAtMillis <= System.currentTimeMillis()) {
            return fail("Reopen time must be in the future.")
        }
        val reopenAt = reopenAtMillis?.let(RestaurantTimings::formatReopenAt)
        setClosed(businessId, closed = true, reopenAt = reopenAt, fallbackError = "Failed to close the restaurant")
    }

    override fun reopenNow(businessId: String) {
        setClosed(businessId, closed = false, reopenAt = null, fallbackError = "Failed to reopen the restaurant")
    }

    private fun setClosed(businessId: String, closed: Boolean, reopenAt: String?, fallbackError: String) {
        if (_uiState.value.isBusy) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(inProgress = RestaurantTimingsAction.TEMPORARY_CLOSE, successMessage = null, errorMessage = null)
            }
            try {
                val message = call(BusinessSettingsResponse.CODE_TEMPORARY_CLOSE_UPDATED, fallbackError) {
                    repository.updateTemporarilyClosed(businessId, closed, reopenAt)
                }
                _uiState.update {
                    it.copy(
                        inProgress = null,
                        isTemporarilyClosed = closed,
                        reopenAt = reopenAt,
                        successMessage = message
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(inProgress = null, errorMessage = e.message ?: fallbackError) }
            }
        }
    }

    // ---------- helpers ----------

    override fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }

    private fun fail(message: String) {
        _uiState.update { it.copy(errorMessage = message, successMessage = null) }
    }

    /** Success needs HTTP 2xx and the endpoint's success code; returns the server message. */
    private suspend fun call(
        expectedCode: String,
        fallbackError: String,
        request: suspend () -> Response<BusinessSettingsResponse>
    ): String {
        val response = request()
        if (!response.isSuccessful) {
            throw Exception(response.errorBody()?.string()?.takeIf { it.isNotBlank() } ?: fallbackError)
        }
        val body = response.body()?.onBoardBusinessResponse
        if (body?.code != expectedCode) {
            throw Exception(body?.message ?: fallbackError)
        }
        return body.message ?: "Updated successfully."
    }
}

interface IRestaurantTimingsViewModel {
    val uiState: StateFlow<RestaurantTimingsUiState>

    /** Edit mode: fills the form from getBusiness (operating hours, sessions, closed state). */
    fun loadCurrentTimings(businessId: String)

    /** Sets the closed state reported by the server (getBusiness / getBusinessList). */
    fun syncAvailability(temporarilyClosed: Boolean?, reopenAt: String?)

    fun addOperatingSlot()
    fun removeOperatingSlot(index: Int)
    fun updateOperatingSlot(index: Int, slot: TimeSlot)
    fun updateSessionTiming(session: MenuSession, open: String, close: String)

    /**
     * Saves operating hours and session timings. With [onlyChanged], untouched sections are not sent.
     * [includeOperatingHours] = false sends session timings only (create flow: hours went with onBoardBusiness).
     */
    fun saveTimings(businessId: String, onlyChanged: Boolean, includeOperatingHours: Boolean = true)
    fun consumeSaveCompleted()

    /** Closes now. With [reopenAtMillis] the backend reopens automatically at that time. */
    fun closeTemporarily(businessId: String, reopenAtMillis: Long? = null)
    fun reopenNow(businessId: String)

    fun clearMessages()
}
