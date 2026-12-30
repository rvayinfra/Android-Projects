package com.example.adminapp.viewmodel

import com.example.adminapp.utils.extensions.errorMessage
import com.example.adminapp.utils.extensions.formatPrice
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.data.MenuItem
import com.example.adminapp.model.request.MenuItemAddRequest
import com.example.adminapp.model.request.MenuItemRequest
import com.example.adminapp.model.request.MenuItemUpdateRequest
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.MenuDetailsUiState
import com.example.adminapp.model.data.ALL_DAY_SESSION
import com.example.adminapp.model.data.toRestaurantSession
import com.example.adminapp.model.response.MenuTimingsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MenuDetailsViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IMenuDetailsViewModel {

    private val _uiState = MutableStateFlow(MenuDetailsUiState())
    override val uiState: StateFlow<MenuDetailsUiState> = _uiState.asStateFlow()

    override fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    override fun updateDescription(desc: String) {
        _uiState.update { it.copy(description = desc) }
    }

    override fun updateIngredients(ing: String) {
        _uiState.update { it.copy(ingredients = ing) }
    }

    override fun updateCategory(cat: String) {
        _uiState.update { it.copy(category = cat) }
    }

    /**
     * ALL_DAY is exclusive: choosing it clears the specific sessions, and choosing a
     * specific session clears ALL_DAY. With none chosen the form is not complete.
     */
    override fun toggleSession(session: String) {
        _uiState.update { state ->
            val current = state.sessions
            val next = when {
                session in current -> current - session
                session == ALL_DAY_SESSION -> setOf(ALL_DAY_SESSION)
                else -> current - ALL_DAY_SESSION + session
            }
            state.copy(sessions = next)
        }
    }

    override fun loadSessions(businessId: String) {
        if (_uiState.value.isLoadingSessions) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSessions = true, sessionsError = null) }
            try {
                val timings = repository.getSessionTimings(businessId).body()?.menuTimings
                if (timings?.code != MenuTimingsResponse.CODE_RETRIEVED) {
                    throw Exception(timings?.message)
                }
                _uiState.update {
                    it.copy(
                        restaurantSessions = timings.sessionTimings.orEmpty()
                            .mapNotNull { s -> s?.toRestaurantSession() },
                        isLoadingSessions = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoadingSessions = false, sessionsError = e.message ?: "Couldn't load sessions")
                }
            }
        }
    }

    /** Null when nothing is chosen, so Gson leaves the field out of the body. */
    private fun MenuDetailsUiState.sessionAvailabilityForApi(): List<String>? =
        sessions.takeIf { it.isNotEmpty() }?.toList()

    override fun updateQuantity(quantity: Int) {
        _uiState.update { it.copy(quantity = quantity) }
    }

    override fun updatePrice(price: String) {
        _uiState.update { it.copy(price = price) }
    }

    override fun toggleVeg() {
        _uiState.update { it.copy(isVeg = !it.isVeg) }
    }

    override fun toggleItemAvailable() {
        _uiState.update { it.copy(isItemAvailable = !it.isItemAvailable) }
    }

    override fun setImage(uri: Uri) {
        _uiState.update { it.copy(imageUri = uri) }
    }

    override fun toggleHalfPlateEnabled() {
        _uiState.update { it.copy(isHalfPlateEnabled = !it.isHalfPlateEnabled) }
    }

    override fun updateHalfPlateQuantity(quantity: Int) {
        _uiState.update { it.copy(halfPlateQuantity = quantity) }
    }

    override fun updateHalfPlatePrice(price: String) {
        _uiState.update { it.copy(halfPlatePrice = price) }
    }

    override fun updateHalfPlateDescription(desc: String) {
        _uiState.update { it.copy(halfPlateDescription = desc) }
    }

    override fun setExistingMenuItem(item: MenuItem) {
        // Keep what was typed when the screen is shown again or the menu is reloaded.
        if (_uiState.value.loadedItemId == item.id && _uiState.value.hasChanges) return
        val itemSessions = item.sessionAvailability.orEmpty()
            .filter { it.isNotBlank() }.map { it.uppercase(Locale.ROOT) }.toSet()
        _uiState.update {
            it.copy(
                name = item.name,
                description = item.description.orEmpty(),
                ingredients = item.ingredients.orEmpty(),
                category = item.category.orEmpty(),
                // Unknown (not returned by the list API) stays empty, so an update
                // omits the field and the server keeps the current value.
                sessions = itemSessions,
                savedSessions = itemSessions,
                quantity = item.quantity?.toIntOrNull() ?: 0,
                price = formatPrice(item.price),
                isItemAvailable = item.isAvailable ?: true,
                isVeg = item.menutype?.equals("VEG", ignoreCase = true) ?: true,
                isHalfPlateEnabled = item.isHalfPlateEnabled ?: false,
                halfPlateQuantity = item.halfPlateQuantity?.toIntOrNull() ?: 0,
                halfPlatePrice = formatPrice(item.halfPlatePrice),
                halfPlateDescription = item.halfPlateDescription.orEmpty(),
                menuType = item.menutype.orEmpty(),
                loadedItemId = item.id
            ).let { state -> state.copy(savedValues = state.formValues()) }
        }
    }


   /* override fun addMenuItem(
        businessId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ui = _uiState.value

        val request = MenuItemAddRequest(
            menuItemRequest = MenuItemRequest(
                isAvailable = ui.isItemAvailable,
                itemType = ui.itemType,
                quantity = ui.quantity.toString(),
                price = ui.price.toDoubleOrNull() ?: 0.0,
                name = ui.name,
                menutype = if (ui.isVeg) "VEG" else "NON_VEG",
                description = ui.description,
                ingredients = ui.ingredients,
                category = ui.category,
                subcategory = ui.subCategory,
                isHalfPlateEnabled = ui.isHalfPlateEnabled,
                halfPlateQuantity = if (ui.isHalfPlateEnabled) ui.halfPlateQuantity.toString() else "",
                halfPlatePrice = if (ui.isHalfPlateEnabled) ui.halfPlatePrice else "",
                halfPlateDescription = if (ui.isHalfPlateEnabled) ui.halfPlateDescription else ""
            )
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val response = repository.addMenuItem(businessId, request)
                if (response.isSuccessful){
                //val menuItemId = response.menuItemUpdateResponse?.menuItemId
                val menuItemId = response.body()?.menuItemUpdateResponse?.menuItemId

                if (menuItemId != null) {
                    ui.imageUri?.let {
                        uploadMenuImage(menuItemId, businessId, it, context)
                    }
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "No menuItemId returned") }
                    onError("Menu item creation failed")
                }
                    }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Unknown error") }
                onError(e.message ?: "Failed to add menu item")
            }
        }
    }*/


    override fun addMenuItem(
        businessId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ui = _uiState.value

        val request = MenuItemAddRequest(
            menuItemRequest = MenuItemRequest(
                isAvailable = ui.isItemAvailable,
                quantity = ui.quantity.toString(),
                price = ui.price.toDoubleOrNull() ?: 0.0,
                name = ui.name,
                menutype = if (ui.isVeg) "VEG" else "NON_VEG",
                description = ui.description,
                ingredients = ui.ingredients,
                category = ui.category,
                sessionAvailability = ui.sessionAvailabilityForApi(),
                isHalfPlateEnabled = ui.isHalfPlateEnabled,
                halfPlateQuantity = if (ui.isHalfPlateEnabled)
                    ui.halfPlateQuantity.toString() else "",
                halfPlatePrice = if (ui.isHalfPlateEnabled)
                    ui.halfPlatePrice.toDoubleOrNull() ?: 0.0 else "",
                halfPlateDescription = if (ui.isHalfPlateEnabled)
                    ui.halfPlateDescription else ""
            )
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                // STEP 1: Add menu item
                val response = repository.addMenuItem(businessId, request)

                if (!response.isSuccessful) {
                    throw Exception(response.errorMessage("Failed to add menu item"))
                }

                // Refusals (e.g. code 70, session turned off) are HTTP 200 with a message and no id.
                val result = response.body()?.menuItemUpdateResponse
                val menuItemId = result?.menuItemId
                    ?: throw Exception(result?.message ?: "Menu item ID not returned")

                // STEP 2: Upload image and WAIT until completion
                // The item exists now, so a failed photo must not lead to adding it a second time.
                ui.imageUri?.let { uri ->
                    try {
                        uploadMenuImage(
                            menuItemId = menuItemId,
                            businessId = businessId,
                            uri = uri,
                            context = context
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        onError("The item was added, but its photo was not uploaded. Edit the item to try again.")
                    }
                }

                // STEP 3: Done
                _uiState.update {
                    it.copy(isLoading = false)
                }

                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to add menu item"
                    )
                }

                onError(e.message ?: "Failed to add menu item")
            }
        }
    }




    private suspend fun uploadMenuImage(
        menuItemId: String,
        businessId: String,
        uri: Uri,
        context: Context
    ) {
        withContext(Dispatchers.IO) {

            // Copy selected image into app cache
            val file = File.createTempFile(
                "menu_image_",
                ".jpg",
                context.cacheDir
            )

            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: throw Exception("Unable to read selected image")

                inputStream.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                val requestFile = file.asRequestBody(
                    "image/*".toMediaTypeOrNull()
                )

                val part = MultipartBody.Part.createFormData(
                    "image1",
                    file.name,
                    requestFile
                )

                // Wait for upload API response
                val response = repository.uploadMenuImage(
                    menuItemId,
                    businessId,
                    part
                )

                if (!response.isSuccessful) {
                    throw Exception(response.errorMessage("Image upload failed"))
                }

                Log.d(
                    "ImageUpload",
                    "Image uploaded successfully for item: $menuItemId"
                )

            } finally {
                file.delete()
            }
        }
    }






 //   private fun uploadMenuImage(menuItemId: String, businessId: String, uri: Uri, context: Context) {
//        viewModelScope.launch {
//            try {
//                val file = File(getRealPathFromUri(context, uri))
//                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
//                val part = MultipartBody.Part.createFormData("image1", file.name, requestFile)
//
//                val response = repository.uploadMenuImage(menuItemId, businessId, part)
//
//                if (response.isSuccessful) {
//                    val responseBody = response.body()
//
//                    Toast.makeText(context, "Image Upload Status : ${response.body()?.firstOrNull()?.status}", Toast.LENGTH_LONG).show()
//
//                    if (responseBody != null && responseBody.isNotEmpty()) {
//                        Log.d("ImageUpload", "✅ Uploaded: ${responseBody[0].fileName} - ${responseBody[0].status}")
//                    } else {
//                        Log.e("ImageUpload", "⚠️ Upload returned empty response")
//                        //Toast.makeText(context, "Image Upload failed ", Toast.LENGTH_LONG).show()
//                    }
//                } else {
//                    val errorBody = response.errorBody()?.string()
//                    Toast.makeText(context, "Image Upload failed $errorBody", Toast.LENGTH_LONG).show()
//                    Log.e("ImageUpload", " Upload failed: $errorBody")
//
//                    if (errorBody?.contains("Business unit not found", ignoreCase = true) == true) {
//                        Log.e("ImageUpload", " Business unit not found")
//                    }
//                }
//            } catch (e: Exception) {
//                Log.e("ImageUpload", " Exception during image upload", e)
//                Toast.makeText(context, "Image Upload failed ${e.message}", Toast.LENGTH_LONG).show()
//            }
//        }
//    }

  /*  override fun updateMenuItem(
        businessId: String,
        menuItemId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ui = _uiState.value

        val request = MenuItemUpdateRequest(
            menuItemRequest = MenuItemRequest(
                id = menuItemId,
                name = ui.name,
                description = ui.description,
                ingredients = ui.ingredients,
                category = ui.category,
                subcategory = ui.subCategory,
                itemType = ui.itemType,
                quantity = ui.quantity.toString(),
                price = ui.price.toDoubleOrNull() ?: 0.0,
                menutype = if (ui.isVeg) "VEG" else "NON_VEG",
                isAvailable = ui.isItemAvailable,
                isHalfPlateEnabled = ui.isHalfPlateEnabled,
                halfPlateDescription = if (ui.isHalfPlateEnabled) ui.halfPlateDescription else "",
                halfPlateQuantity = if (ui.isHalfPlateEnabled) ui.halfPlateQuantity.toString() else "",
                halfPlatePrice = if (ui.isHalfPlateEnabled) ui.halfPlatePrice else ""
            )
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val response = repository.updateMenuItem(businessId, request)
                if (response.isSuccessful) {
                    ui.imageUri?.let {
                        uploadMenuImage(menuItemId, businessId, it, context)
                    }
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                } else {
                    val error = response.errorBody()?.string() ?: "Failed to update"
                    _uiState.update { it.copy(isLoading = false, error = error) }
                    onError(error)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Unknown error") }
                onError(e.message ?: "Failed to update menu item")
            }
        }
    }*/


    override fun updateMenuItem(
        businessId: String,
        menuItemId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ui = _uiState.value

        val request = MenuItemUpdateRequest(
            menuItemRequest = MenuItemRequest(
                id = menuItemId,
                name = ui.name,
                description = ui.description,
                ingredients = ui.ingredients,
                category = ui.category,
                quantity = ui.quantity.toString(),
                price = ui.price.toDoubleOrNull() ?: 0.0,
                menutype = if (ui.isVeg) "VEG" else "NON_VEG",
                isAvailable = ui.isItemAvailable,
                sessionAvailability = ui.sessionAvailabilityForApi(),
                isHalfPlateEnabled = ui.isHalfPlateEnabled,
                halfPlateDescription = if (ui.isHalfPlateEnabled)
                    ui.halfPlateDescription else "",
                halfPlateQuantity = if (ui.isHalfPlateEnabled)
                    ui.halfPlateQuantity.toString() else "",
                halfPlatePrice = if (ui.isHalfPlateEnabled)
                    ui.halfPlatePrice.toDoubleOrNull() ?: 0.0 else ""
            )
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                // STEP 1: Update menu item
                val response = repository.updateMenuItem(
                    businessId,
                    request
                )

                if (!response.isSuccessful) {
                    throw Exception(response.errorMessage("Failed to update menu item"))
                }

                // Refusals (e.g. code 70, session turned off) are HTTP 200 too.
                val result = response.body()?.menuItemUpdateResponse
                if (result?.code != MENU_ITEM_UPDATED) {
                    throw Exception(result?.message ?: "Failed to update menu item")
                }

                // STEP 2: Upload image only if a new image was selected
                ui.imageUri?.let { uri ->
                    uploadMenuImage(
                        menuItemId = menuItemId,
                        businessId = businessId,
                        uri = uri,
                        context = context
                    )
                }

                // STEP 3: Both operations succeeded
                _uiState.update {
                    it.copy(isLoading = false)
                }

                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to update menu item"
                    )
                }

                onError(e.message ?: "Failed to update menu item")
            }
        }
    }

    override fun deleteMenuItem(
        businessId: String,
        menuItemId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isDeleting = true, error = null) }

            try {
                val response = repository.deleteMenuItem(businessId, menuItemId)

                if (!response.isSuccessful) {
                    throw Exception(response.errorMessage("Failed to delete menu item"))
                }

                _uiState.update { it.copy(isLoading = false, isDeleting = false) }
                onSuccess()

            } catch (e: Exception) {
                val message = e.message ?: "Failed to delete menu item"
                _uiState.update {
                    it.copy(isLoading = false, isDeleting = false, error = message)
                }
                onError(message)
            }
        }
    }

    fun getRealPathFromUri(context: Context, uri: Uri): String {
        var path = ""
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = context.contentResolver.query(uri, projection, null, null, null)
        if (cursor != null) {
            val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor.moveToFirst()
            path = cursor.getString(columnIndex)
            cursor.close()
        }
        return path
    }
}

private const val MENU_ITEM_UPDATED = "51"

interface IMenuDetailsViewModel{
    val uiState: StateFlow<MenuDetailsUiState>
    fun updateName(name: String)
    fun updateDescription(desc: String)
    fun updateIngredients(ing: String)
    fun updateCategory(cat: String)
    /** Loads the restaurant's sessions to choose from. */
    fun loadSessions(businessId: String)
    /** [session] is a session key or ALL_DAY. */
    fun toggleSession(session: String)
    fun updateQuantity(quantity: Int)
    fun updatePrice(price: String)
    fun toggleVeg()
    fun toggleItemAvailable()
    fun setImage(uri: Uri)
    fun toggleHalfPlateEnabled()
    fun updateHalfPlateQuantity(quantity: Int)
    fun updateHalfPlatePrice(price: String)
    fun updateHalfPlateDescription(desc: String)
    fun addMenuItem(
        businessId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    )
    /** Fills the form with an item. Does nothing if that item is already in it. */
    fun setExistingMenuItem(item: MenuItem)
    fun updateMenuItem(
        businessId: String,
        menuItemId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    )
    fun deleteMenuItem(
        businessId: String,
        menuItemId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    )
}