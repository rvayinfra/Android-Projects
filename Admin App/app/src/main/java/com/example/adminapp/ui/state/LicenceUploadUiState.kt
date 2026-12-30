package com.example.adminapp.ui.state

import android.net.Uri
import com.example.adminapp.utils.enums.LicenceType

enum class LicenceFileStatus { SELECTED, UPLOADING, FAILED }

/** The image chosen for one certificate. [progress] is the percentage sent, while uploading. */
data class LicenceFile(
    val uri: Uri,
    val name: String,
    val status: LicenceFileStatus = LicenceFileStatus.SELECTED,
    val progress: Int = 0
)

data class LicenceUploadUiState(
    /** Certificates without an image are not in the map. */
    val files: Map<LicenceType, LicenceFile> = emptyMap(),
    val businessId: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val successHandled: Boolean = false,
    val errorMessage: String? = null
) {
    val canSubmit: Boolean
        get() = LicenceType.entries.all { files[it]?.status == LicenceFileStatus.SELECTED }
}
