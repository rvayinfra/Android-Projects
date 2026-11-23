package com.example.restaurantapp.model.response

import com.google.gson.annotations.SerializedName

data class MasterDataSyncResponse(

	@field:SerializedName("SecondLevelCheckItemMap")
	val secondLevelCheckItemMap: SecondLevelCheckItemMap? = null,

	@field:SerializedName("regions")
	val regions: List<String?>? = null,

	@field:SerializedName("MENU_TYPES")
	val mENUTYPES: List<String?>? = null,

	@field:SerializedName("ROLES")
	val rOLES: List<String?>? = null,

	@field:SerializedName("businessId")
	val businessId: String? = null,

	@field:SerializedName("FILES_REQUIRED_BY_BUSINESS")
	val fILESREQUIREDBYBUSINESS: List<String?>? = null,

	@field:SerializedName("SCOPES")
	val sCOPES: List<String?>? = null,

	@field:SerializedName("ApprovalItemMap")
	val approvalItemMap: ApprovalItemMap? = null
)

data class SecondLevelCheckItemMap(

	@field:SerializedName("checkList")
	val checkList: List<String?>? = null,

	@field:SerializedName("mandatoryList")
	val mandatoryList: List<String?>? = null
)

data class ApprovalItemMap(

	@field:SerializedName("seatCapacity")
	val seatCapacity: List<String?>? = null,

	@field:SerializedName("checkList")
	val checkList: List<String?>? = null,

	@field:SerializedName("carParkingCapacity")
	val carParkingCapacity: List<String?>? = null,

	@field:SerializedName("kitchenHygiene")
	val kitchenHygiene: List<String?>? = null,

	@field:SerializedName("feedbackItemsList")
	val feedbackItemsList: List<String?>? = null,

	@field:SerializedName("feedbackPoints")
	val feedbackPoints: List<String?>? = null
)
