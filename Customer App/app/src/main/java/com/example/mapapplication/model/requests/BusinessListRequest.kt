package com.example.mapapplication.model.requests

import com.google.gson.annotations.SerializedName

data class BusinessListRequest(

	@field:SerializedName("GetBusinessListRequest")
	val getBusinessListRequest: GetBusinessListRequest? = null
)

data class Origin(

	@field:SerializedName("latitude")
	var latitude: Any? = null,

	@field:SerializedName("longitude")
	val longitude: Any? = null
)

data class BoundariesItem(

	@field:SerializedName("latitude")
	val latitude: Any? = null,

	@field:SerializedName("longitude")
	val longitude: Any? = null
)

data class GetBusinessListRequest(

	@field:SerializedName("origin")
	val origin: Origin? = null,

	@field:SerializedName("destination")
	val destination: Destination? = null,

	@field:SerializedName("boundaries")
	val boundaries: List<BoundariesItem?>? = null
)

data class Destination(

	@field:SerializedName("latitude")
	val latitude: Any? = null,

	@field:SerializedName("longitude")
	val longitude: Any? = null
)
