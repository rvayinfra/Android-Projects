package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.MenuQualityCheckUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuQualityCheckViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IMenuQualityCheckViewModel {

    override val menuQualityUiState = MutableStateFlow(MenuQualityCheckUiState())

    override fun updateState(update: (MenuQualityCheckUiState) -> MenuQualityCheckUiState) {
        menuQualityUiState.update(update)
    }

    override fun submitMenuQualityChecklist(businessId: String) {
        viewModelScope.launch {
            val state = menuQualityUiState.value

            val missing = mutableListOf<String>()
            if (state.itemNameChecked != "YES") missing.add("Item Name")
            if (state.priceChecked != "YES") missing.add("Price")
            if (state.quantityChecked != "YES") missing.add("Quantity")
            if (state.descriptionChecked != "YES") missing.add("Description")

            if (missing.isNotEmpty()) {
                updateState {
                    it.copy(errorMessage = "Please check: ${missing.joinToString(", ")}")
                }
                return@launch
            }

            updateState { it.copy(isLoading = true, errorMessage = null, isSuccess = false) }

            try {
                val response = repository.secondLevelApprovalRequest(businessId)

                if (response.isSuccessful) {
                    updateState { it.copy(isLoading = false, isSuccess = true) }
                } else {
                    val error = response.body()?.onBoardBusinessResponse?.message ?: "Failed"
                    updateState { it.copy(isLoading = false, errorMessage = error) }
                }
            } catch (e: Exception) {
                updateState {
                    it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Unknown error")
                }
            }
        }
    }
}

interface IMenuQualityCheckViewModel {
    val menuQualityUiState: MutableStateFlow<MenuQualityCheckUiState>
    fun updateState(update: (MenuQualityCheckUiState) -> MenuQualityCheckUiState)
    fun submitMenuQualityChecklist(businessId: String)
}