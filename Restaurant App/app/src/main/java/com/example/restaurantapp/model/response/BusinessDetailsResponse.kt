package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class BusinessDetailsResponse(

	@field:SerializedName("BusinessResponse")
	val businessResponse: BusinessResponse? = null
)

data class Business(

	@field:SerializedName("approvalStatus")
	val approvalStatus: String? = null,

	@field:SerializedName("images")
	val images: Any? = null,

	@field:SerializedName("address")
	val address: Address? = null,

	@field:SerializedName("eligibleForSecondLevelApproval")
	val eligibleForSecondLevelApproval: Boolean? = null,

	@field:SerializedName("extraTimeWouldBeTaken")
	val extraTimeWouldBeTaken: Int? = null,

	@field:SerializedName("ownerInfo")
	val ownerInfo: OwnerInfo? = null,

	@field:SerializedName("updatedDate")
	val updatedDate: Any? = null,

	@field:SerializedName("type")
	val type: String? = null,

	@field:SerializedName("phoneNo")
	val phoneNo: String? = null,

	@field:SerializedName("secondLevelApprovalStatus")
	val secondLevelApprovalStatus: Any? = null,

	@field:SerializedName("createdDate")
	val createdDate: String? = null,

	@field:SerializedName("certificates")
	val certificates: List<CertificatesItem?>? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("distanceFromOrigin")
	val distanceFromOrigin: Int? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("extraDistanceToBeCovered")
	val extraDistanceToBeCovered: Int? = null,

	@field:SerializedName("approvalData")
	val approvalData: ApprovalData? = null,

	// ---- Timings & availability ----

	/** Null for restaurants created before operating hours existed. */
	@field:SerializedName("operatingHours")
	val operatingHours: List<OperatingHourSlot?>? = null,

	@field:SerializedName("temporarilyClosed")
	val temporarilyClosed: Boolean? = null,

	/** ISO-8601 time the restaurant reopens automatically, or null. */
	@field:SerializedName("reopenAt")
	val reopenAt: String? = null,

	/** Same shape as in getMenuList (see MenuListResponse.kt). */
	@field:SerializedName("sessionTimings")
	val sessionTimings: List<SessionTiming?>? = null,

	/** Server-computed: within operating hours and not temporarily closed. */
	@field:SerializedName("isOpenNow")
	val isOpenNow: Boolean? = null
)

/** One operating-hours slot as returned by getBusiness. */
data class OperatingHourSlot(

	@field:SerializedName("open")
	val open: String? = null,

	@field:SerializedName("close")
	val close: String? = null
)

data class BusinessResponse(

	@field:SerializedName("code")
	val code: String? = null,

	@field:SerializedName("userList")
	val userList: List<Any?>? = null,

	@field:SerializedName("business")
	val business: Business? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class Address(

	@field:SerializedName("pincode")
	val pincode: String? = null,

	@field:SerializedName("country")
	val country: String? = null,

	@field:SerializedName("district")
	val district: String? = null,

	@field:SerializedName("location")
	val location: Location? = null,

	@field:SerializedName("state")
	val state: String? = null,

	@field:SerializedName("landmark")
	val landmark: Any? = null,

	@field:SerializedName("line2")
	val line2: Any? = null,

	@field:SerializedName("line1")
	val line1: String? = null,

	@field:SerializedName("point")
	val point: Any? = null
)
data class Location(

	@field:SerializedName("latitude")
	val latitude: Any? = null,

	@field:SerializedName("longitude")
	val longitude: Any? = null
)

data class ApprovalData(

	@field:SerializedName("AC")
	val aC: String? = null,

	@field:SerializedName("PurifiedWater")
	val purifiedWater: String? = null,

	@field:SerializedName("seatCapacity")
	val seatCapacity: String? = null,

	@field:SerializedName("restRoomCapacity")
	val restRoomCapacity: String? = null,

	@field:SerializedName("restaurantCleanliness")
	val restaurantCleanliness: String? = null,

	@field:SerializedName("kitchenHygiene")
	val kitchenHygiene: String? = null,

	@field:SerializedName("carParkingCapacity")
	val carParkingCapacity: String? = null,

	@field:SerializedName("ambiance")
	val ambiance: String? = null
)

data class CertificatesItem(

	@field:SerializedName("number")
	val number: String? = null,

	@field:SerializedName("fileName")
	val fileName: String? = null,

	@field:SerializedName("type")
	val type: String? = null
)


data class OwnerInfo(

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("emailId")
	val emailId: String? = null,

	@field:SerializedName("mobileNo")
	val mobileNo: String? = null
)