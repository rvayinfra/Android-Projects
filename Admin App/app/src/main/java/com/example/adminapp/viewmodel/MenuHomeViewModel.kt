package com.example.adminapp.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.MenuUiState
import com.example.adminapp.utils.ReviewStore
import com.example.adminapp.utils.extensions.errorMessage
import com.example.adminapp.utils.extensions.toMenuItems
import com.example.adminapp.utils.extensions.toSessions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** A restaurant's menu: used by the Menu screen and by Proofread Menu. */
@HiltViewModel
class MenuHomeViewModel @Inject constructor(
    private val repository: SecureRepository,
    private val reviewStore: ReviewStore
) : ViewModel(), IMenuHomeViewModel {
    private val _uiState = MutableStateFlow(MenuUiState())
    override val uiState: StateFlow<MenuUiState> = _uiState

    override val reviews: StateFlow<Map<String, Set<String>>> = reviewStore.reviews

    // Cache: menuItemId → (imageId, bitmap)
    private val imageCache = mutableMapOf<String, CachedImage>()

    data class CachedImage(
        val imageId: String,
        val bitmap: Bitmap
    )

    override fun onBottomNavSelected(index: Int) {
        _uiState.update { it.copy(selectedBottomIndex = index) }
    }

    override fun fetchMenuList(businessId: String) {
        viewModelScope.launch {
            try {
                val response = repository.getMenuList(businessId)
                if (!response.isSuccessful) throw Exception(response.errorMessage(LOAD_FAILED))
                val menu = response.body()
                _uiState.update {
                    it.copy(
                        menuItems = menu?.toMenuItems().orEmpty(),
                        sessions = menu?.toSessions().orEmpty(),
                        isLoaded = true,
                        error = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: LOAD_FAILED) }
            }
        }
    }

    override fun downloadAndCacheMenuImage(menuItemId: String, imageId: String?, businessId: String) {
        // Nothing to load, or already loaded.
        if (imageId.isNullOrEmpty() || imageCache[menuItemId]?.imageId == imageId) return

        viewModelScope.launch {
            try {
                val response =
                    repository.downloadMenuImage(menuItemId, imageId, businessId)
                if (!response.isSuccessful) return@launch

                val bitmap = withContext(Dispatchers.IO) {
                    response.body()?.byteStream()?.use { BitmapFactory.decodeStream(it) }
                } ?: return@launch

                imageCache[menuItemId] = CachedImage(imageId, bitmap)

                _uiState.update { state ->
                    state.copy(
                        imageMap = state.imageMap + (menuItemId to bitmap)
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) { }
        }
    }

    override fun clearImageForItem(menuItemId: String) {
        imageCache.remove(menuItemId)
        _uiState.update { it.copy(imageMap = it.imageMap - menuItemId) }
    }

    override fun submitForReview(businessId: String) = reviewStore.submit(businessId)

    override fun markProofread(businessId: String, menuItemId: String) =
        reviewStore.markProofread(businessId, menuItemId)

    override fun approve(businessId: String, onSuccess: (String) -> Unit) {
        if (_uiState.value.isApproving) return
        _uiState.update { it.copy(isApproving = true, approveError = null) }

        viewModelScope.launch {
            try {
                val response = repository.secondLevelApprovalRequest(businessId)
                if (!response.isSuccessful) throw Exception(response.errorMessage(APPROVE_FAILED))
                _uiState.update { it.copy(isApproving = false) }
                // Home ends the review once the server lists the restaurant as onboarded.
                onSuccess(response.body()?.onBoardBusinessResponse?.message ?: "Restaurant approved")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isApproving = false, approveError = e.message ?: APPROVE_FAILED)
                }
            }
        }
    }

    private companion object {
        const val LOAD_FAILED = "Failed to load the menu"
        const val APPROVE_FAILED = "Approval failed"
    }
}

interface IMenuHomeViewModel{
    val uiState: StateFlow<MenuUiState>

    /** Restaurants in review: business id to the ids of its proofread menu items. */
    val reviews: StateFlow<Map<String, Set<String>>>
    fun onBottomNavSelected(index: Int)
    fun fetchMenuList(businessId: String)
    fun downloadAndCacheMenuImage(menuItemId: String,imageId: String?, businessId: String)
    fun clearImageForItem(menuItemId: String)

    /** Moves the restaurant from the Approved tab to Review. */
    fun submitForReview(businessId: String)
    fun markProofread(businessId: String, menuItemId: String)

    /** Final approval: the restaurant becomes onboarded. */
    fun approve(businessId: String, onSuccess: (String) -> Unit)
}
