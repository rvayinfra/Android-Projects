package com.example.adminapp.model.request

import com.google.gson.annotations.SerializedName

data class FacilitiesApprovalRequest(

	@field:SerializedName("ApprovalRequest")
	val approvalRequest: ApprovalRequest? = null
)

data class ApprovalRequest(

	@field:SerializedName("approvalData")
	val approvalData: ApprovalData? = null
)

data class ApprovalData(

	@field:SerializedName("AC")
	var aC: String? = null,

	@field:SerializedName("PurifiedWater")
	var purifiedWater: String? = null,

	@field:SerializedName("seatCapacity")
	var seatCapacity: String? = null,

	@field:SerializedName("restRoomCapacity")
	var restRoomCapacity: String? = null,

	@field:SerializedName("restaurantCleanliness")
	var restaurantCleanliness: String? = null,

	@field:SerializedName("kitchenHygiene")
	var kitchenHygiene: String? = null,

	@field:SerializedName("carParkingCapacity")
	var carParkingCapacity: String? = null,

	@field:SerializedName("ambiance")
	var ambiance: String? = null
)
