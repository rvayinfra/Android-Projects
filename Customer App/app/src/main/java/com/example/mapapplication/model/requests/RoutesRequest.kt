package com.example.mapapplication.model.requests


data class RoutesRequest(
    val origin: Waypoint,
    val destination: Waypoint,
    val travelMode: String = "DRIVE",
    val routingPreference: String = "TRAFFIC_AWARE",
    /** Only valid when the field mask requests a polyline; null is left out of the JSON. */
    val polylineQuality: String? = "OVERVIEW"
)

data class Waypoint(
    val location: WaypointLocation
)

data class WaypointLocation(
    val latLng: LatLngData
)

data class LatLngData(
    val latitude: Double,
    val longitude: Double
)


