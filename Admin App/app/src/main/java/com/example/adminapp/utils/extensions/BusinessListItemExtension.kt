package com.example.adminapp.utils.extensions

import com.example.adminapp.model.data.Admin
import com.example.adminapp.model.data.Restaurant
import com.example.adminapp.model.response.AdminBusinessListItem
import com.example.adminapp.model.response.BusinessListItem
import com.example.adminapp.model.response.ImagesItem
import com.example.adminapp.utils.enums.RestaurantStatus

fun BusinessListItem.toRestaurant(): Restaurant? {
    if (approvalStatus == "REJECTED") return null

    val status = when {
        approvalStatus == "APPROVED" && secondLevelApprovalStatus == "APPROVED" -> RestaurantStatus.ONBOARDED
        approvalStatus == "APPROVED" && secondLevelApprovalStatus == null -> RestaurantStatus.APPROVED
        else -> RestaurantStatus.PENDING
    }
    val firstImage = this.images?.firstOrNull()
    return Restaurant(
        id = this.id ?: "",
        name = this.name.orEmpty(),
        location = this.address?.fullAddress().orEmpty(),
        rating = 4.0f,
        status = status,
        //imageUrl = this.images?.firstOrNull()?.name,
        imageId = firstImage?.id,
        temporarilyClosed = this.temporarilyClosed == true,
        reopenAt = this.reopenAt,
        isOpenNow = this.isOpenNow
    )
}
