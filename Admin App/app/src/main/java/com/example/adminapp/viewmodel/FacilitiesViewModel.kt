package com.example.adminapp.viewmodel

import com.example.adminapp.utils.extensions.errorMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.request.ApprovalData
import com.example.adminapp.model.request.ApprovalRequest
import com.example.adminapp.model.request.FacilitiesApprovalRequest
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.FacilitiesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FacilitiesViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IFacilitiesViewModel {

    override val facilitiesUiState = MutableStateFlow(FacilitiesUiState())

    override fun updateFacility(update: (FacilitiesUiState) -> FacilitiesUiState) {
        facilitiesUiState.update(update)
    }

    override fun submitFacilities(businessId: String) {
        viewModelScope.launch {
            val state = facilitiesUiState.value

            val missingFields = mutableListOf<String>()
            if (state.seatingCapacity.isNullOrEmpty()) missingFields.add("Seating Capacity")
            if (state.restaurantCleanliness.isNullOrEmpty()) missingFields.add("Restaurant Cleanliness")
            if (state.carParkingCapacity.isNullOrEmpty()) missingFields.add("Car Parking Capacity")
            if (state.restroomCleanliness.isNullOrEmpty()) missingFields.add("Restroom Cleanliness")
            if (state.restaurantAmbiance.isNullOrEmpty()) missingFields.add("Restaurant Ambiance")

            if (missingFields.isNotEmpty()) {
                val message = "Please select: ${missingFields.joinToString(", ")}"
                facilitiesUiState.update {
                    it.copy(errorMessage = message)
                }
                return@launch
            }

            facilitiesUiState.update { it.copy(isLoading = true, errorMessage = null, isSuccess = false) }
            val approvalData = ApprovalData().apply {
                aC = facilitiesUiState.value.airConditioning
                kitchenHygiene = facilitiesUiState.value.kitchenHygiene
                purifiedWater = facilitiesUiState.value.purifiedWater
                seatCapacity = facilitiesUiState.value.seatingCapacity
                restRoomCapacity = facilitiesUiState.value.restroomCleanliness
                carParkingCapacity = facilitiesUiState.value.carParkingCapacity
                restaurantCleanliness = facilitiesUiState.value.restaurantCleanliness
                ambiance = facilitiesUiState.value.restaurantAmbiance
            }
            val approvalRequest = ApprovalRequest(approvalData = approvalData)
            val facilitiesApprovalRequest = FacilitiesApprovalRequest(approvalRequest)
            try {
                val response = repository.submitFacilitiesAndAmenities(
                    businessId = businessId,
                    facilitiesApprovalRequest = facilitiesApprovalRequest
                )

                if (response.isSuccessful) {
                    facilitiesUiState.update {
                        it.copy(isLoading = false, isSuccess = true)
                    }
                } else {
                    facilitiesUiState.update {
                        it.copy(isLoading = false, errorMessage = response.errorMessage("Failed to save facilities"))
                    }
                }
            } catch (e: Exception) {
                facilitiesUiState.update {
                    it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Unknown error")
                }
            }
        }
    }

    override fun markSuccessHandled() {
        facilitiesUiState.update { it.copy(isSuccess = false) }
    }
}

interface IFacilitiesViewModel {
    val facilitiesUiState: MutableStateFlow<FacilitiesUiState>
    fun updateFacility(update: (FacilitiesUiState) -> FacilitiesUiState)
    fun submitFacilities(businessId: String)

    /** Call after navigating on success, so returning to the screen doesn't navigate again. */
    fun markSuccessHandled()
}