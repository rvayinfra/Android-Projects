package com.example.adminapp.viewmodel

import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.OverviewUiState
import com.example.adminapp.utils.extensions.errorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IOverviewViewModel {

    override val uiState = MutableStateFlow(OverviewUiState())

    override fun fetchOverviewDetails(businessId: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val response = repository.getBusinessDetails(businessId)
                if (response.isSuccessful) {
                    val business = response.body()?.businessResponse?.business
                    uiState.update {
                        it.copy(
                            business = business,
                            isLoading = false,
                            errorMessage = if (business == null) "Restaurant details not found" else null
                        )
                    }
                    business?.images?.firstOrNull()?.id?.let { loadPhoto(businessId, it) }
                } else {
                    uiState.update {
                        it.copy(errorMessage = response.errorMessage("Failed to fetch"), isLoading = false)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Unknown error", isLoading = false)
                }
            }
        }
    }

    /** Without a photo the screen shows the fork and knife tile, so a failure needs no message. */
    private suspend fun loadPhoto(businessId: String, imageId: String) {
        try {
            val response = repository.downloadBusinessImage(businessId, imageId)
            val photo = withContext(Dispatchers.IO) {
                response.body()?.byteStream()?.use { BitmapFactory.decodeStream(it) }
            }
            uiState.update { it.copy(photo = photo) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    override fun acceptBusiness(businessId: String) = submit {
        val response = repository.firstLevelApprovalRequest(businessId)
        val body = response.body()?.onBoardBusinessResponse
        when {
            !response.isSuccessful -> fail(response.errorMessage("Approval failed"))
            body?.code == "14" -> uiState.update {
                it.copy(isAcceptSuccess = true, responseMessage = body.message)
            }
            // "26" is a refusal; its message says why.
            body?.code == "26" -> fail(body.message ?: "Approval failed")
            else -> fail("Unexpected response code")
        }
    }

    override fun declineBusiness(businessId: String) = submit {
        val response = repository.firstLevelRejectResponse(businessId)
        if (response.isSuccessful) {
            uiState.update { it.copy(isDeclineSuccess = true) }
        } else {
            fail(response.errorMessage("Rejection failed"))
        }
    }

    private fun submit(call: suspend () -> Unit) {
        if (uiState.value.isSubmitting) return
        uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                call()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail(e.localizedMessage ?: "Unknown error")
            } finally {
                uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    private fun fail(message: String) = uiState.update { it.copy(errorMessage = message) }

    override fun resetAcceptFlags() {
        uiState.update {
            it.copy(
                isAcceptSuccess = false,
                isDeclineSuccess = false,
                responseMessage = null
            )
        }
    }
}

interface IOverviewViewModel {
    val uiState: StateFlow<OverviewUiState>
    fun fetchOverviewDetails(businessId: String)
    fun acceptBusiness(businessId: String)
    fun declineBusiness(businessId: String)
    fun resetAcceptFlags()
}
