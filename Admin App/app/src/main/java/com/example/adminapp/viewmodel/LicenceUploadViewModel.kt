package com.example.adminapp.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.network.ProgressRequestBody
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.LicenceFile
import com.example.adminapp.ui.state.LicenceFileStatus
import com.example.adminapp.ui.state.LicenceUploadUiState
import com.example.adminapp.utils.enums.LicenceType
import com.example.adminapp.utils.extensions.errorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import java.io.File
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class LicenceUploadViewModel @Inject constructor(
    private val repository: SecureRepository,
    @ApplicationContext private val context: Context
) : ViewModel(), ILicenceUploadViewModel {

    override val licenceUiState = MutableStateFlow(LicenceUploadUiState())

    private var uploadJob: Job? = null

    override fun selectFile(type: LicenceType, uri: Uri) {
        viewModelScope.launch {
            val name = withContext(Dispatchers.IO) { displayName(uri) } ?: "Image selected"
            licenceUiState.update {
                it.copy(files = it.files + (type to LicenceFile(uri, name)), errorMessage = null)
            }
        }
    }

    /** Removes the image. During an upload this also stops it: all certificates go in one request. */
    override fun clearFile(type: LicenceType) {
        uploadJob?.cancel()
        uploadJob = null
        licenceUiState.update {
            it.copy(
                files = it.files.changeStatus(
                    LicenceFileStatus.UPLOADING, LicenceFileStatus.SELECTED
                ) - type,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    /** The server only takes all certificates together, so a retry sends all of them again. */
    override fun retry(businessId: String) {
        licenceUiState.update {
            it.copy(
                files = it.files.changeStatus(
                    LicenceFileStatus.FAILED, LicenceFileStatus.SELECTED
                )
            )
        }
        uploadCertificates(businessId)
    }

    override fun uploadCertificates(businessId: String) {
        val state = licenceUiState.value
        if (state.isLoading || !state.canSubmit) return

        licenceUiState.update {
            it.copy(
                files = it.files.mapValues { (_, file) ->
                    file.copy(status = LicenceFileStatus.UPLOADING, progress = 0)
                },
                isLoading = true,
                errorMessage = null,
                isSuccess = false
            )
        }

        uploadJob = viewModelScope.launch {
            val tempFiles = mutableListOf<File>()
            try {
                val parts = withContext(Dispatchers.IO) {
                    LicenceType.entries.associateWith { type ->
                        val file = File.createTempFile("upload_", ".jpg", context.cacheDir)
                        tempFiles += file
                        copyToFile(state.files.getValue(type).uri, file)
                        preparePart(type, file)
                    }
                }

                val response = repository.uploadCertificates(
                    businessId = businessId,
                    foodLicense = parts.getValue(LicenceType.FOOD),
                    gstCertificate = parts.getValue(LicenceType.GST),
                    tradeLicense = parts.getValue(LicenceType.TRADE),
                    waterLicense = parts.getValue(LicenceType.WATER),
                    pestControl = parts.getValue(LicenceType.PEST)
                )

                if (response.isSuccessful && response.body() != null) {
                    licenceUiState.update {
                        it.copy(
                            files = it.files.changeStatus(
                                LicenceFileStatus.UPLOADING, LicenceFileStatus.SELECTED
                            ),
                            isLoading = false,
                            isSuccess = true,
                            successHandled = false,
                            businessId = businessId
                        )
                    }
                } else {
                    onUploadFailed(response.errorMessage("Upload failed"))
                }
            } catch (e: CancellationException) {
                throw e // clearFile has already reset the state
            } catch (e: Exception) {
                onUploadFailed(e.localizedMessage ?: "Unknown error")
            } finally {
                tempFiles.forEach { it.delete() }
            }
        }
    }

    override fun markSuccessHandled() {
        licenceUiState.update {
            it.copy(successHandled = true)
        }
    }

    /** Certificates that were not fully sent show "Retry". */
    private fun onUploadFailed(message: String) {
        licenceUiState.update {
            it.copy(
                files = it.files.changeStatus(
                    LicenceFileStatus.UPLOADING, LicenceFileStatus.FAILED
                ),
                isLoading = false,
                errorMessage = message
            )
        }
    }

    private fun onProgress(type: LicenceType, percent: Int) {
        licenceUiState.update { state ->
            val file = state.files[type]
            if (file?.status != LicenceFileStatus.UPLOADING) return@update state
            val updated = if (percent >= 100) {
                file.copy(status = LicenceFileStatus.SELECTED, progress = 100)
            } else {
                file.copy(progress = percent)
            }
            state.copy(files = state.files + (type to updated))
        }
    }

    private fun Map<LicenceType, LicenceFile>.changeStatus(
        from: LicenceFileStatus,
        to: LicenceFileStatus
    ) = mapValues { (_, file) -> if (file.status == from) file.copy(status = to) else file }

    private fun preparePart(type: LicenceType, file: File): MultipartBody.Part {
        val body = ProgressRequestBody(file, "image/*".toMediaTypeOrNull()) { percent ->
            onProgress(type, percent)
        }
        return MultipartBody.Part.createFormData(type.partName, file.name, body)
    }

    private fun copyToFile(uri: Uri, file: File) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Could not read the selected image")
        input.use { source -> file.outputStream().use { source.copyTo(it) } }
    }

    private fun displayName(uri: Uri): String? = try {
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null }
    } catch (_: Exception) {
        null
    }
}

interface ILicenceUploadViewModel {
    val licenceUiState: MutableStateFlow<LicenceUploadUiState>
    fun selectFile(type: LicenceType, uri: Uri)
    fun clearFile(type: LicenceType)
    fun uploadCertificates(businessId: String)
    fun retry(businessId: String)
    fun markSuccessHandled()
}
