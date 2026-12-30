package com.example.adminapp.viewmodel

import android.content.Context
import android.graphics.BitmapFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.HomeUiState
import com.example.adminapp.utils.ReviewStore
import com.example.adminapp.utils.SharedPrefManager
import com.example.adminapp.utils.enums.HomeTab
import com.example.adminapp.utils.enums.RestaurantStatus
import com.example.adminapp.utils.extensions.failureMessage
import com.example.adminapp.utils.extensions.toMenuItems
import com.example.adminapp.utils.extensions.toRestaurant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: SecureRepository,
    private val reviewStore: ReviewStore,
    private val savedStateHandle: SavedStateHandle
) : ViewModel(), IHomeViewModel {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true, isMasterDataLoaded = false))
    override val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Restaurants whose menu is being loaded for the item count. */
    private val loadingMenus = mutableSetOf<String>()

    override val availableRegions: List<String>
        get() = _uiState.value.availableRegions

    override val selectedRegion: String
        get() = _uiState.value.selectedRegion

    init {
        viewModelScope.launch {
            reviewStore.reviews.collect { reviews -> _uiState.update { it.copy(reviews = reviews) } }
        }
        val savedRegion = savedStateHandle.get<String>("selectedRegion")
        savedRegion?.let {
            _uiState.update { it.copy(selectedRegion = it.selectedRegion) }
        }
        //loadMasterDataAndBusinesses()
    }

    override fun loadMasterDataIfNeeded() {
        if (!_uiState.value.isMasterDataLoaded) {
            loadMasterDataAndBusinesses()
        }
    }

    private fun loadMasterDataAndBusinesses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val masterDataResponse = repository.masterDataSync()
                //val regions = masterDataResponse.body()?.regions?.filterNotNull().orEmpty()
                val masterData = masterDataResponse.body()
                val regions = masterData?.regions?.filterNotNull().orEmpty()
                val roles = masterData?.rOLES?.filterNotNull().orEmpty()

                SharedPrefManager.setObjectPreference("roles", roles)

                val previousRegion = _uiState.value.selectedRegion

                val region = when {
                    previousRegion.isNotBlank() && regions.contains(previousRegion) -> previousRegion
                    regions.isNotEmpty() -> regions.first()
                    else -> getCurrentStateFromLocation()
                }

                savedStateHandle["selectedRegion"] = region

                _uiState.update {
                    it.copy(
                        availableRegions = if (regions.isNotEmpty()) regions else listOf(region),
                        selectedRegion = region,
                        isLoading = false,
                        isMasterDataLoaded = true
                    )
                }

                loadBusinesses(region, "RESTRAUNT")

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unexpected error"
                    )
                }
            }
        }
    }

    // Fallback logic for location -> state (for now: hardcoded to Karnataka)
    private suspend fun getCurrentStateFromLocation(): String {
        // TODO: Replace with actual location handling via FusedLocationProviderClient etc.
        return "Karnataka"
    }

    override fun loadBusinesses(region: String, type: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val response = repository.getBusinessList(region, type)

                if (response.isSuccessful) {
                    val businessItems = response.body()
                        ?.businessListResponse
                        ?.businessList
                        .orEmpty()
                        .filterNotNull()

                    val mappedRestaurants = businessItems.mapNotNull { it.toRestaurant() }

                    // An onboarded restaurant's review is over.
                    mappedRestaurants.filter { r -> r.status == RestaurantStatus.ONBOARDED }
                        .forEach { r -> r.id?.let(reviewStore::remove) }

                    _uiState.update {
                        it.copy(
                            approved = mappedRestaurants.filter { r -> r.status == RestaurantStatus.APPROVED },
                            pending = mappedRestaurants.filter { r -> r.status == RestaurantStatus.PENDING },
                            onboarded = mappedRestaurants.filter { r -> r.status == RestaurantStatus.ONBOARDED },
                            isLoading = false,
                            error = null
                        )
                    }
                    // Refresh the item counts already on screen.
                    _uiState.value.menuItemIds.keys.forEach(::loadMenuItemIds)
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, error = "Error: ${response.code()}")
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unexpected error")
                }
            }
        }
    }

    override fun loadMenuItemIds(businessId: String) {
        if (!loadingMenus.add(businessId)) return
        viewModelScope.launch {
            try {
                val response = repository.getMenuList(businessId)
                val ids = response.body()?.takeIf { response.isSuccessful }?.toMenuItems()?.map { it.id }
                if (ids != null) {
                    _uiState.update { it.copy(menuItemIds = it.menuItemIds + (businessId to ids)) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // The card just shows no count.
            } finally {
                loadingMenus -= businessId
            }
        }
    }

    override fun onRegionSelected(region: String) {
        savedStateHandle["selectedRegion"] = region
        _uiState.update { it.copy(selectedRegion = region) }
        loadBusinesses(region, "RESTRAUNT")
    }

    override fun onTabSelected(tab: HomeTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    override fun onBottomNavSelected(index: Int) {
        _uiState.update { it.copy(selectedBottomIndex = index) }
    }

    override fun downloadAndCacheBusinessImage(businessId: String, imageId: String?, context: Context) {
        if (imageId.isNullOrEmpty()) return

      /*  val cacheKey = "$businessId:$imageId"
        if (_uiState.value.imageMap.containsKey(cacheKey)) return*/

        viewModelScope.launch {
            try {
                val response = repository.downloadBusinessImage(businessId, imageId)
                if (response.isSuccessful)
                {

                    val bufferedInput = BufferedInputStream(response.body()?.byteStream())
                    val bitmap = BitmapFactory.decodeStream(bufferedInput)
                    imageId.let { id ->
                        bitmap?.let {
                            _uiState.update { current ->
                                current.copy(imageMap = current.imageMap + (id to it))
                            }
                        }
                    }
                } else {
                    // Log error
                }
            } catch (e: Exception) {
                // Log error
            }
        }
    }

    override fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    override fun deleteRestaurant(
        businessId: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (_uiState.value.deletingRestaurantId != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(deletingRestaurantId = businessId) }
            try {
                val response = repository.deleteBusiness(businessId)
                if (response.isSuccessful) {
                    reviewStore.remove(businessId)
                    _uiState.update { state ->
                        state.copy(
                            approved = state.approved.filterNot { it.id == businessId },
                            pending = state.pending.filterNot { it.id == businessId },
                            onboarded = state.onboarded.filterNot { it.id == businessId },
                            deletingRestaurantId = null
                        )
                    }
                    onSuccess(
                        response.body()?.onBoardBusinessResponse?.message
                            ?: "Restaurant deleted successfully."
                    )
                } else {
                    _uiState.update { it.copy(deletingRestaurantId = null) }
                    onError(response.failureMessage("Failed to delete restaurant"))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(deletingRestaurantId = null) }
                onError(e.message ?: "Failed to delete restaurant")
            }
        }
    }
}
interface IHomeViewModel {
    val uiState: StateFlow<HomeUiState>
    val availableRegions: List<String>
    val selectedRegion: String
    fun onRegionSelected(region: String)
    fun loadBusinesses(region: String = "", type: String = "")
    fun onTabSelected(tab: HomeTab)
    fun onBottomNavSelected(index: Int)
    fun downloadAndCacheBusinessImage(businessId: String, imageId: String?,  context: Context)
    fun loadMasterDataIfNeeded()

    /** For the item count on a card. */
    fun loadMenuItemIds(businessId: String)
    fun onSearchQueryChanged(query: String)
    fun deleteRestaurant(businessId: String, onSuccess: (String) -> Unit, onError: (String) -> Unit)
}
