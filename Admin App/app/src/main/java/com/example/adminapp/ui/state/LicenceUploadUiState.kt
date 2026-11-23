package com.example.adminapp.ui.state

import android.net.Uri
import com.example.adminapp.model.response.UploadCertificateListResponse

data class LicenceUploadUiState(
    val foodUri: Uri? = null,
    val gstUri: Uri? = null,
    val tradeUri: Uri? = null,
    val waterUri: Uri? = null,
    val pestUri: Uri? = null,
    val businessId: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val successHandled: Boolean = false,
    val errorMessage: String? = null,
    val response: UploadCertificateListResponse? = null
)