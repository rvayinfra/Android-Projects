package com.example.restaurantapp.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.model.data.MenuImage
import com.example.restaurantapp.model.data.MenuItem
import com.example.restaurantapp.repository.SecureRepository
import com.example.restaurantapp.ui.state.MenuUiState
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
    private val imageCache = mutableMapOf<String, Bitmap>()

    override fun onBottomNavSelected(index: Int) {
        _uiState.update { it.copy(selectedBottomIndex = index) }
    }

    override fun fetchMenuList(businessId: String) {
        viewModelScope.launch {
            try {
                val response = repository.getMenuList(businessId)
                if (response.isSuccessful) {
                    val menuListResponse = response.body()

                    val menuItems: List<MenuItem> = menuListResponse?.menuListResonse?.menuItemList?.categories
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

                    menuItems.forEach { menuItem ->
                        Log.d("Menu Images size", "menu images size "+menuItem.images.size)
                        val imageId = menuItem.images.lastOrNull()?.id
                        downloadAndCacheMenuImage(menuItem.id, imageId, businessId)
                    }

                } else {
                    // handle error case if needed
                }
            } catch (e: Exception) {
                // handle exception
            }
        }
    }

    override fun downloadAndCacheMenuImage(menuItemId: String, imageId: String?, businessId: String) {
        // Skip if image already cached
        if (imageCache.containsKey(menuItemId)) return

        viewModelScope.launch {
            try {
                val response = repository.downloadMenuImage(menuItemId, imageId, businessId)
                if (response.isSuccessful) {
                    val bufferedInput = BufferedInputStream(response.body()?.byteStream())
                    val bitmap = BitmapFactory.decodeStream(bufferedInput)
                    bitmap?.let {
                        imageCache[menuItemId] = it
                        _uiState.update { currentState ->
                            currentState.copy(
                                // Assuming you added an imageMap: Map<String, Bitmap> in MenuUiState
                                imageMap = currentState.imageMap + (menuItemId to it)
                            )
                        }
                    }
                } else {
                    // Handle error, maybe update UI state to reflect failure
                }
            } catch (e: Exception) {
                // Handle exception (log or update UI state)
            }
        }
    }

    override fun approveItems() {
        // Do some business logic like syncing or updating status
    }

    override fun clearImageCache() {
        imageCache.clear()
        _uiState.update { current ->
            current.copy(imageMap = emptyMap())
        }
    }
    override fun clearImageForItem(menuItemId: String) {
        imageCache.remove(menuItemId)
        _uiState.update { current ->
            current.copy(
                imageMap = current.imageMap - menuItemId
            )
        }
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