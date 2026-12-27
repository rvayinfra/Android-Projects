package com.example.adminapp.viewmodel

import com.example.adminapp.utils.extensions.errorMessage
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.LicenceUploadUiState
import com.example.adminapp.utils.enums.LicenceType
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class LicenceUploadViewModel @Inject constructor(
    private val repository: SecureRepository,
    @ApplicationContext private val context: Context
) : ViewModel(), ILicenceUploadViewModel {

    override val licenceUiState = MutableStateFlow(LicenceUploadUiState())

    override fun updateFile(type: LicenceType, uri: Uri?) {
        licenceUiState.update {
            when (type) {
                LicenceType.FOOD -> it.copy(foodUri = uri)
                LicenceType.GST -> it.copy(gstUri = uri)
                LicenceType.TRADE -> it.copy(tradeUri = uri)
                LicenceType.WATER -> it.copy(waterUri = uri)
                LicenceType.PEST -> it.copy(pestUri = uri)
            }
        }
    }

    override fun uploadCertificates(businessId: String) {
        viewModelScope.launch {
            val state = licenceUiState.value
            if (listOf(
                    state.foodUri,
                    state.gstUri,
                    state.tradeUri,
                    state.waterUri,
                    state.pestUri
                ).any { it == null }
            ) {
                licenceUiState.update { it.copy(errorMessage = "Please upload all certificates.") }
                return@launch
            }

            licenceUiState.update { it.copy(isLoading = true, errorMessage = null, isSuccess = false) }

            try {
                val foodFile = uriToFile(state.foodUri!!)
                val gstFile = uriToFile(state.gstUri!!)
                val tradeFile = uriToFile(state.tradeUri!!)
                val waterFile = uriToFile(state.waterUri!!)
                val pestFile = uriToFile(state.pestUri!!)

                val foodPart = prepareFilePart("FoodLicenseCerficate_1234", foodFile)
                val gstPart = prepareFilePart("GSTCertificate_345", gstFile)
                val tradePart = prepareFilePart("TradeLicense_890", tradeFile)
                val waterPart = prepareFilePart("WaterLicense_567", waterFile)
                val pestPart = prepareFilePart("PestControl_000", pestFile)

                val response = repository.uploadCertificates(
                    businessId = businessId,
                    foodLicense = foodPart,
                    gstCertificate = gstPart,
                    tradeLicense = tradePart,
                    waterLicense = waterPart,
                    pestControl = pestPart
                )

                if (response.isSuccessful && response.body() != null) {
                    licenceUiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            successHandled = false,
                            response = response.body(),
                            businessId = businessId
                        )
                    }
                } else {
                    licenceUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = response.errorMessage("Upload failed")
                        )
                    }
                }

            } catch (e: Exception) {
                licenceUiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Unknown error"
                    )
                }
            }
        }
    }

    override fun markSuccessHandled() {
        licenceUiState.update {
            it.copy(successHandled = true)
        }
    }

    override fun clearFile(type: LicenceType) {
        licenceUiState.update {
            when (type) {
                LicenceType.FOOD -> it.copy(foodUri = null)
                LicenceType.GST -> it.copy(gstUri = null)
                LicenceType.TRADE -> it.copy(tradeUri = null)
                LicenceType.WATER -> it.copy(waterUri = null)
                LicenceType.PEST -> it.copy(pestUri = null)
            }
        }
    }

    private fun prepareFilePart(partName: String, file: File): MultipartBody.Part {
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    private fun uriToFile(uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
        inputStream?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        return tempFile
    }
}

interface ILicenceUploadViewModel {
    val licenceUiState: MutableStateFlow<LicenceUploadUiState>
    fun updateFile(type: LicenceType, uri: Uri?)
    fun uploadCertificates(businessId: String)
    fun markSuccessHandled()
    fun clearFile(type: LicenceType)
}