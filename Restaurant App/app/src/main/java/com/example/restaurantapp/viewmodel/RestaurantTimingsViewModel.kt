package com.example.restaurantapp.viewmodel

import com.example.restaurantapp.utils.extensions.errorMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.model.data.RestaurantSession
import com.example.restaurantapp.model.data.toRestaurantSession
import com.example.restaurantapp.model.response.BusinessSettingsResponse
import com.example.restaurantapp.model.response.MenuTimings
import com.example.restaurantapp.model.response.MenuTimingsResponse
import com.example.restaurantapp.repository.SecureRepository
import com.example.restaurantapp.ui.state.RestaurantTimingsAction
import com.example.restaurantapp.ui.state.RestaurantTimingsUiState
import com.example.restaurantapp.utils.RestaurantTimings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Response
import java.util.Locale
import javax.inject.Inject

/**
 * Restaurant timing settings: menu sessions, weekly off days, and temporary close/reopen.
 * Used by RestaurantTimingsScreen and the Profile availability card.
 */
@HiltViewModel
class RestaurantTimingsViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IRestaurantTimingsViewModel {

    private val _uiState = MutableStateFlow(RestaurantTimingsUiState())
    override val uiState: StateFlow<RestaurantTimingsUiState> = _uiState.asStateFlow()

    // ---------- loading ----------

    override fun loadCurrentTimings(businessId: String) {
        if (_uiState.value.timingsLoaded || _uiState.value.isBusy) return

        viewModelScope.launch {
            _uiState.update { it.copy(inProgress = RestaurantTimingsAction.LOADING, loadError = null) }
            try {
                val timings = menuTimings(
                    response = repository.getSessionTimings(businessId),
                    expectedCode = MenuTimingsResponse.CODE_RETRIEVED,
                    fallbackError = LOAD_FAILED
                )
                _uiState.update { it.withTimings(timings).copy(inProgress = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(inProgress = null, loadError = e.message ?: LOAD_FAILED) }
            }
        }
    }

    private fun RestaurantTimingsUiState.withTimings(timings: MenuTimings) = copy(
        sessions = timings.sessionTimings.orEmpty().mapNotNull { it?.toRestaurantSession() },
        weeklyOff = timings.weeklyOff.orEmpty().filterNotNull().map { it.uppercase(Locale.ROOT) }.toSet(),
        timingsLoaded = true,
        timingsChanged = false
    )

    override fun syncAvailability(temporarilyClosed: Boolean?, reopenAt: String?) {
        if (temporarilyClosed == null) return
        _uiState.update {
            // Don't overwrite while a close/reopen call is running.
            if (it.inProgress == RestaurantTimingsAction.TEMPORARY_CLOSE) it
            else it.copy(isTemporarilyClosed = temporarilyClosed, reopenAt = reopenAt)
        }
    }

    // ---------- form edits ----------

    override fun updateSession(index: Int, session: RestaurantSession) {
        _uiState.update { s ->
            if (index !in s.sessions.indices) s
            else s.copy(
                sessions = s.sessions.mapIndexed { i, old -> if (i == index) session else old },
                timingsChanged = true
            )
        }
    }

    override fun addCustomSession() {
        _uiState.update { s ->
            if (s.sessions.size >= RestaurantTimings.MAX_SESSIONS) s
            else s.copy(sessions = s.sessions + RestaurantTimings.NEW_CUSTOM_SESSION, timingsChanged = true)
        }
    }

    override fun removeCustomSession(index: Int) {
        _uiState.update { s ->
            if (s.sessions.getOrNull(index)?.custom != true) s
            else s.copy(sessions = s.sessions.filterIndexed { i, _ -> i != index }, timingsChanged = true)
        }
    }

    override fun toggleWeeklyOff(day: String) {
        _uiState.update { s ->
            s.copy(
                weeklyOff = if (day in s.weeklyOff) s.weeklyOff - day else s.weeklyOff + day,
                timingsChanged = true
            )
        }
    }

    // ---------- save ----------

    override fun saveTimings(businessId: String) {
        val s = _uiState.value
        if (s.isBusy || !s.timingsLoaded) return
        if (!s.timingsChanged) {
            // Nothing to send: the server already has these timings.
            _uiState.update { it.copy(saveCompleted = true, successMessage = null, errorMessage = null) }
            return
        }
        RestaurantTimings.validateMenuTimings(s.sessions, s.weeklyOff)?.let { return fail(it) }

        viewModelScope.launch {
            _uiState.update {
                it.copy(inProgress = RestaurantTimingsAction.SAVING_TIMINGS, successMessage = null, errorMessage = null)
            }
            try {
                val timings = menuTimings(
                    response = repository.updateSessionTimings(
                        businessId = businessId,
                        timings = s.sessions.map { it.toRequest() },
                        weeklyOff = RestaurantTimings.WEEK_DAYS.filter { it in s.weeklyOff }
                    ),
                    expectedCode = MenuTimingsResponse.CODE_UPDATED,
                    fallbackError = SAVE_FAILED
                )
                _uiState.update {
                    it.withTimings(timings).copy(
                        inProgress = null,
                        successMessage = timings.message ?: "Timings saved.",
                        saveCompleted = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(inProgress = null, errorMessage = e.message ?: SAVE_FAILED) }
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
                val response = repository.updateTemporarilyClosed(businessId, closed, reopenAt)
                if (!response.isSuccessful) throw Exception(response.errorMessage(fallbackError))
                val body = response.body()?.onBoardBusinessResponse
                if (body?.code != BusinessSettingsResponse.CODE_TEMPORARY_CLOSE_UPDATED) {
                    throw Exception(body?.message ?: fallbackError)
                }
                _uiState.update {
                    it.copy(
                        inProgress = null,
                        isTemporarilyClosed = closed,
                        reopenAt = reopenAt,
                        successMessage = body.message ?: "Updated successfully."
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

    /** Refusals (e.g. code 43, overlapping sessions) come back as HTTP 200, so check the code too. */
    private fun menuTimings(
        response: Response<MenuTimingsResponse>,
        expectedCode: String,
        fallbackError: String
    ): MenuTimings {
        if (!response.isSuccessful) throw Exception(response.errorMessage(fallbackError))
        val body = response.body()?.menuTimings
        if (body?.code != expectedCode) throw Exception(body?.message ?: fallbackError)
        return body
    }

    private companion object {
        const val LOAD_FAILED = "Failed to load menu timings"
        const val SAVE_FAILED = "Failed to save menu timings"
    }
}

interface IRestaurantTimingsViewModel {
    val uiState: StateFlow<RestaurantTimingsUiState>

    /** Fills the form with the restaurant's sessions and weekly off days. */
    fun loadCurrentTimings(businessId: String)

    /** Sets the closed state reported by the server (getBusiness). */
    fun syncAvailability(temporarilyClosed: Boolean?, reopenAt: String?)

    fun updateSession(index: Int, session: RestaurantSession)
    fun addCustomSession()
    fun removeCustomSession(index: Int)
    fun toggleWeeklyOff(day: String)

    /** Saves sessions and weekly off days; completes without a call when nothing was edited. */
    fun saveTimings(businessId: String)
    fun consumeSaveCompleted()

    /** Closes now. With [reopenAtMillis] the backend reopens automatically at that time. */
    fun closeTemporarily(businessId: String, reopenAtMillis: Long? = null)
    fun reopenNow(businessId: String)

    fun clearMessages()
}
