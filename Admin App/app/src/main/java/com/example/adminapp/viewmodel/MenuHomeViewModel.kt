package com.example.adminapp.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.data.MenuImage
import com.example.adminapp.model.data.MenuItem
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.HomeUiState
import com.example.adminapp.ui.state.MenuUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import javax.inject.Inject

@HiltViewModel
class MenuHomeViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IMenuHomeViewModel {
    private val _uiState = MutableStateFlow(MenuUiState())
    override val uiState: StateFlow<MenuUiState> = _uiState

    // Cache: menuItemId → (imageId, bitmap)
    private val imageCache = mutableMapOf<String, CachedImage>()

    data class CachedImage(
        val imageId: String?,
        val bitmap: Bitmap
    )

    override fun onBottomNavSelected(index: Int) {
        _uiState.update { it.copy(selectedBottomIndex = index) }
    }

    override fun fetchMenuList(businessId: String) {
        viewModelScope.launch {
            try {
                val response = repository.getMenuList(businessId)
                if (!response.isSuccessful) return@launch

                val menuListResponse = response.body()

                val menuItems: List<MenuItem> =
                    menuListResponse?.menuListResonse?.menuItemList?.categories
                        ?.flatMap { it?.subcategories ?: emptyList() }
                        ?.flatMap { it?.itemList ?: emptyList() }
                        ?.mapNotNull { item ->
                            item?.let {
                                MenuItem(
                                    id = it.id ?: return@mapNotNull null,
                                    name = it.name ?: "Unknown",
                                    description = it.description,
                                    price = it.price?.toString(),
                                    quantity = it.quantity?.toString(),
                                    ingredients = it.ingredients,
                                    category = it.category,
                                    subcategory = it.subcategory,
                                    itemType = it.itemType,
                                    menutype = it.menutype ?: "VEG",
                                    isAvailable = it.isAvailable,
                                    isHalfPlateEnabled = it.isHalfPlateEnabled,
                                    halfPlateQuantity = it.halfPlateQuantity?.toString(),
                                    halfPlatePrice = it.halfPlatePrice?.toString(),
                                    halfPlateDescription = it.halfPlateDescription,
                                    images = it.images?.mapNotNull { img ->
                                        img?.let { image ->
                                            MenuImage(
                                                id = image.id ?: "",
                                                name = image.name ?: "",
                                                type = image.type ?: ""
                                            )
                                        }
                                    } ?: emptyList()
                                )
                            }
                        } ?: emptyList()

                _uiState.update { it.copy(menuItems = menuItems) }

            } catch (_: Exception) { }
        }
    }

    override fun downloadAndCacheMenuImage(menuItemId: String, imageId: String?, businessId: String) {

        val existing = imageCache[menuItemId]

        // If same imageId already loaded → stop
        if (existing != null && existing.imageId == imageId) return

        viewModelScope.launch {
            try {
                val response =
                    repository.downloadMenuImage(menuItemId, imageId, businessId)
                if (!response.isSuccessful) return@launch

                val bitmap =
                    BitmapFactory.decodeStream(response.body()?.byteStream()) ?: return@launch

                val newCached = CachedImage(imageId, bitmap)
                imageCache[menuItemId] = newCached

                _uiState.update { state ->
                    state.copy(
                        imageMap = state.imageMap + (menuItemId to bitmap)
                    )
                }

            } catch (_: Exception) { }
        }
    }

    override fun clearImageCache() {
        imageCache.clear()
        _uiState.update { it.copy(imageMap = emptyMap()) }
    }

    override fun clearImageForItem(menuItemId: String) {
        imageCache.remove(menuItemId)
        _uiState.update { it.copy(imageMap = it.imageMap - menuItemId) }
    }

    override fun approveItems() {

    }
}

interface IMenuHomeViewModel{
    val uiState: StateFlow<MenuUiState>
    fun approveItems()
    fun onBottomNavSelected(index: Int)
    fun fetchMenuList(businessId: String)
    fun downloadAndCacheMenuImage(menuItemId: String,imageId: String?, businessId: String)
    fun clearImageCache()
    fun clearImageForItem(menuItemId: String)
}