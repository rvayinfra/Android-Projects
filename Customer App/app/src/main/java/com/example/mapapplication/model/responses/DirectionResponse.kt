package com.example.mapapplication.model.responses

import com.google.gson.annotations.SerializedName


data class DirectionResponse(
    @SerializedName("routes")
    val routes: List<Route>
)

data class Route(
    @SerializedName("overview_polyline")
    val overviewPolyline: OverviewPolyline,

    @SerializedName("legs")
    val legs: List<Leg>
)

data class OverviewPolyline(
    @SerializedName("points")
    val points: String
)

data class Leg(
    @SerializedName("distance")
    val distance: Distance,

    @SerializedName("duration")
    val duration: Duration,

    @SerializedName("start_location")
    val startLocation: LocationPoint,

    @SerializedName("end_location")
    val endLocation: LocationPoint,

    @SerializedName("steps")
    val steps: List<Step> = emptyList()
)

data class Distance(
    @SerializedName("text")
    val text: String,

    @SerializedName("value")
    val value: Int // in meters
)

data class Duration(
    @SerializedName("text")
    val text: String,

    @SerializedName("value")
    val value: Int // in seconds
)

data class LocationPoint(
    @SerializedName("lat")
    val lat: Double,

    @SerializedName("lng")
    val lng: Double
)

data class Step(

    @SerializedName("distance")
    val distance: Distance?,

    @SerializedName("duration")
    val duration: Duration?,

    @SerializedName("start_location")
    val startLocation: LocationPoint?,

    @SerializedName("end_location")
    val endLocation: LocationPoint?,

    @SerializedName("html_instructions")
    val htmlInstructions: String?,

    @SerializedName("maneuver")
    val maneuver: String?
)
/*
data class DirectionResponse(
    @SerializedName("routes") val routes: List<Route>
)

data class Route(
    @SerializedName("overview_polyline") val overviewPolyline: OverviewPolyline
)

data class OverviewPolyline(
    @SerializedName("points") val points: String
)*/
