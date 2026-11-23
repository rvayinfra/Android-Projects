package com.example.adminapp.model.response

import com.google.gson.annotations.SerializedName

data class UploadCertificateListResponse(
    @SerializedName("UploadCertificateListResponse")
    val uploadCertificateListResponse: CertificateResponse
)

data class CertificateResponse(
    val code: String,
    val certList: List<CertificateItem>
)

data class CertificateItem(
    val fileName: String,
    val status: String
)