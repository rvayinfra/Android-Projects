package com.example.mapapplication.utility

import com.example.mapapplication.retrofit.UrlConstants.Companion.BASE_URL


object ImageUtils {
    fun getMenuImageUrl(menuId: String?, imageId: String?, businessId: String?): String? {
        if (menuId.isNullOrBlank() || imageId.isNullOrBlank() || businessId.isNullOrBlank()) return null
        return "${BASE_URL}images/menuImages?menuId=$menuId&imageId=$imageId&businessId=$businessId"
    }
}

/*
object ImageUtils {
    fun getMenuImageUrl(menuId: String?, imageId: String?, businessId: String?): String {
        return "${BASE_URL}images/menuImages?menuId=$menuId&imageId=$imageId&businessId=$businessId"
    }
}*/
