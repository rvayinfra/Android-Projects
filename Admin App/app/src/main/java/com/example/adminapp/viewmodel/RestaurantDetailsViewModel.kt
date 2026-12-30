package com.example.adminapp.viewmodel

import com.example.adminapp.utils.extensions.errorMessage
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.data.OwnerDetails
import com.example.adminapp.model.data.RestaurantDetails
import com.example.adminapp.model.data.RestaurantLocationState
import com.example.adminapp.model.request.Location
import com.example.adminapp.model.request.OnBoardBusinessRequest
import com.example.adminapp.model.request.OnBoardRestaurantRequest
import com.example.adminapp.model.request.OwnerInfo
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.OnBoardingUIState
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class RestaurantDetailsViewModel @Inject constructor(
    private val apiRepository: SecureRepository,
    @ApplicationContext private val context: Context
) : ViewModel(),
    IRestaurantDetailsViewModelInterface,
    IOwnerDetailsViewModelInterface {

    override val locationState = MutableStateFlow<RestaurantLocationState?>(RestaurantLocationState())
    override val restaurantDetails = MutableStateFlow<RestaurantDetails?>(RestaurantDetails())
    override val ownerDetails = MutableStateFlow<OwnerDetails?>(OwnerDetails())
    override val onboardingUiState = MutableStateFlow(OnBoardingUIState())
    override val restaurantImageUri = MutableStateFlow<Uri?>(null)

    /** True once a place was confirmed on the map; otherwise the position comes from the typed address. */
    private var isLocationPinned = false

    override fun setRestaurantImage(uri: Uri) {
        restaurantImageUri.value = uri
    }
    override fun setSelectedLocation(latLng: LatLng, address: Address?) {
        isLocationPinned = true
        locationState.value = RestaurantLocationState(latLng, address)
        updateRestaurantDetails(
            restaurantDetails.value?.copy(
                location = address?.getAddressLine(0) ?: "",
                district = address?.subAdminArea
                    ?: address?.locality
                    ?: address?.subLocality
                    ?: "",
                state = address?.adminArea ?: "",
                pinCode = address?.postalCode ?: "",
                country = address?.countryName ?:"",
            )
        )
    }
    override fun updateRestaurantDetails(updated: RestaurantDetails?) {
        restaurantDetails.value = updated
    }
    override fun updateOwnerDetails(updated: OwnerDetails?) {
        ownerDetails.value = updated
    }

    override fun onBoardRestaurantAPI() {
        viewModelScope.launch {
            onboardingUiState.value = onboardingUiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isSuccess = false
            )

            val restaurant = restaurantDetails.value

            if (restaurant == null) {
                onboardingUiState.value = onboardingUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Missing restaurant details"
                )
                return@launch
            }

            // Look up the typed address when nothing was pinned, or when the country is missing
            if (!isLocationPinned || restaurant.country.isBlank()) {
                val fullAddress = listOfNotNull(
                    restaurant.location,
                    restaurant.district,
                    restaurant.state,
                    restaurant.pinCode,
                    restaurant.country.takeIf { it.isNotBlank() } // optional
                ).joinToString(", ")

                val resolvedAddress = getAddressFromLocationName(context, fullAddress)

                if (resolvedAddress != null) {
                    val pinnedLatLng = locationState.value?.latLng?.takeIf { isLocationPinned }
                    val resolvedLatLng = pinnedLatLng
                        ?: LatLng(resolvedAddress.latitude, resolvedAddress.longitude)

                    // Update location state and restaurant details
                    locationState.value = RestaurantLocationState(
                        latLng = resolvedLatLng,
                        address = resolvedAddress
                    )

                    // Update country only if missing
                    if (restaurant.country.isBlank()) {
                        val updatedDetails = restaurant.copy(
                            country = resolvedAddress.countryName ?: ""
                        )
                        updateRestaurantDetails(updatedDetails)
                    }
                } else {
                    onboardingUiState.value = onboardingUiState.value.copy(
                        isLoading = false,
                        errorMessage = "Unable to resolve location. Please select from map."
                    )
                    return@launch
                }
            }

            val request = buildOnBoardRestaurantRequest()
            if (request == null) {
                onboardingUiState.value = onboardingUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Missing required data"
                )
                return@launch
            }

            try {
                val response = apiRepository.onBoardRestaurant(request)
                val body = response.body()?.onBoardBusinessResponse
                val id = body?.id
                Log.d("Response", "businessId = $id, code = ${body?.code}")

                // The backend answers validation errors with a code + message and no id
                // (e.g. code 04).
                if (!response.isSuccessful || id.isNullOrBlank()) {
                    val error = body?.message
                        ?: response.errorMessage("Failed to create restaurant")
                    onboardingUiState.value = onboardingUiState.value.copy(
                        isLoading = false,
                        errorMessage = error
                    )
                    return@launch
                }

                uploadRestaurantImage(businessId = id, restaurantImageUri.value)
                onboardingUiState.value = onboardingUiState.value.copy(
                    isLoading = false,
                    isSuccess = true,
                    successHandled = false,
                    businessId = id
                )
            } catch (e: Exception) {
                onboardingUiState.value = onboardingUiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Unknown error"
                )
            }
        }
    }

    private fun uploadRestaurantImage(businessId: String?, imageUri: Uri?) {
        viewModelScope.launch {
            try {
                val image1Part = withContext(Dispatchers.IO) {
                    prepareImagePart(context, "image1", imageUri)
                }

                val response = apiRepository.uploadBusinessImage(
                    businessId = businessId,image1Part
                )

                if (response.isSuccessful) {
                    Log.d("ImageUpload", "Success: ${response.body()}")
                } else {
                    Log.e("ImageUpload", "Error: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("ImageUpload", "Exception: ${e.message}")
            }
        }
    }

    fun prepareImagePart(context: Context, partName: String, uri: Uri?): MultipartBody.Part? {
        if (uri == null) return null

        val mimeType = context.contentResolver.getType(uri) ?: "image/*"
        // A copy, because a gallery or camera photo often has no file path of its own.
        val file = getFileFromUri(context, uri)

        if (file.length() == 0L) {
            Log.e("ImageUpload", "Could not read the photo: $uri")
            return null
        }

        val requestFile = file.asRequestBody(mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }
    /*fun prepareImagePart(partName: String, uri: Uri?): MultipartBody.Part? {
        if (uri == null) return null
        val path = getRealPathFromUri(context, uri)
        val file = File(path)
        if (!file.exists()) return null
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }*/
    fun getRealPathFromUri(context: Context, uri: Uri?): String {
        var path = ""
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = uri?.let { context.contentResolver.query(it, projection, null, null, null) }
        if (cursor != null) {
            val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor.moveToFirst()
            path = cursor.getString(columnIndex)
            cursor.close()
        }
        return path
    }
    override fun markOnboardingSuccessHandled() {
        onboardingUiState.value = onboardingUiState.value.copy(successHandled = true)
    }

    private fun buildOnBoardRestaurantRequest(): OnBoardRestaurantRequest? {
        val owner = ownerDetails.value
        val restaurant = restaurantDetails.value
        val location = locationState.value

        if (owner == null || restaurant == null || location == null) return null

        val ownerInfo = OwnerInfo(owner.name, owner.phone, owner.email)
        val loc = Location(location.latLng?.latitude, location.latLng?.longitude)

        val address = com.example.adminapp.model.request.Address().apply {
            this.location = loc
            this.line1 = restaurant.location
            this.district = restaurant.district
            this.state = restaurant.state
            this.pincode = restaurant.pinCode
            this.country = restaurant.country
        }

        val onBoardBusinessRequest = OnBoardBusinessRequest().apply {
            this.ownerInfo = ownerInfo
            this.name = restaurant.name
            this.address = address
            this.type = "RESTRAUNT"
            this.phoneNo = restaurant.phone
        }

        return OnBoardRestaurantRequest().apply {
            this.onBoardBusinessRequest = onBoardBusinessRequest
        }
    }
    suspend fun getAddressFromLocationName(context: Context, addressStr: String): Address? {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                geocoder.getFromLocationName(addressStr, 1)?.firstOrNull()
            } catch (e: Exception) {
                null
            }
        }
    }

    fun getFileFromUri(context: Context, uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, "upload_restaurant_image.jpg")
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return file
    }
}

interface IRestaurantDetailsViewModelInterface {
    val locationState: MutableStateFlow<RestaurantLocationState?>
    val restaurantDetails: MutableStateFlow<RestaurantDetails?>
    fun setSelectedLocation(latLng: LatLng, address: Address?)
    fun updateRestaurantDetails(updated: RestaurantDetails?)
    fun setRestaurantImage(uri: Uri)
    val restaurantImageUri : MutableStateFlow<Uri?>
}

interface IOwnerDetailsViewModelInterface {
    val ownerDetails: MutableStateFlow<OwnerDetails?>
    val onboardingUiState : StateFlow<OnBoardingUIState>
    fun updateOwnerDetails(updated: OwnerDetails?)
    fun onBoardRestaurantAPI()
    fun markOnboardingSuccessHandled()
}