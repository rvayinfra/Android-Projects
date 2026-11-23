package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName

data class CouponListResponse(

	@field:SerializedName("CouponListResponse")
	val couponListResponse: CouponListResponse? = null,

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("couponList")
	val couponList: List<CouponListItem?>? = null
)

data class CouponListItem(

	@field:SerializedName("flatDiscountAmount")
	val flatDiscountAmount: Any? = null,

	@field:SerializedName("expiryDate")
	val expiryDate: String? = null,

	@field:SerializedName("maxUsesPerUser")
	val maxUsesPerUser: Int? = null,

	@field:SerializedName("applicableUserIds")
	val applicableUserIds: Any? = null,

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("discountPercent")
	val discountPercent: Any? = null,

	@field:SerializedName("applicableRestaurantIds")
	val applicableRestaurantIds: Any? = null,

	@field:SerializedName("maxDiscountAmount")
	val maxDiscountAmount: Any? = null,

	@field:SerializedName("description")
	val description: String? = null,

	@field:SerializedName("active")
	val active: Boolean? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("minOrderValue")
	val minOrderValue: Any? = null
)
