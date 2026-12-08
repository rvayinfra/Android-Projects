package com.example.adminapp.model.request

import com.google.gson.annotations.SerializedName

data class OnBoardRestaurantRequest(

	@field:SerializedName("OnBoardBusinessRequest")
	var onBoardBusinessRequest: OnBoardBusinessRequest? = null
)

data class OwnerInfo(

	@field:SerializedName("name")
	var name: String? = null,

	@field:SerializedName("mobileNo")
	val mobileNo: String? = null,

	@field:SerializedName("emailId")
	val emailId: String? = null

)

data class Location(

	@field:SerializedName("latitude")
	val latitude: Any? = null,

	@field:SerializedName("longitude")
	val longitude: Any? = null
)

data class OnBoardBusinessRequest(

	@field:SerializedName("address")
	var address: Address? = null,

	@field:SerializedName("name")
	var name: String? = null,

	@field:SerializedName("ownerInfo")
	var ownerInfo: OwnerInfo? = null,

	@field:SerializedName("type")
	var type: String? = null,

	@field:SerializedName("phoneNo")
	var phoneNo: String? = null,

	/** Required by the backend: at least one daily "HH:mm" slot (India time). */
	@field:SerializedName("operatingHours")
	var operatingHours: List<TimeSlot>? = null
)

data class Address(

	@field:SerializedName("pincode")
	var pincode: String? = null,

	@field:SerializedName("country")
	var country: String? = null,

	@field:SerializedName("district")
	var district: String? = null,

	@field:SerializedName("location")
	var location: Location? = null,

	@field:SerializedName("state")
	var state: String? = null,

	@field:SerializedName("landmark")
	var landmark: String? = null,

	@field:SerializedName("line2")
	var line2: String? = null,

	@field:SerializedName("line1")
	var line1: String? = null
)
