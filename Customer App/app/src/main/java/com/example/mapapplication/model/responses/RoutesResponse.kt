package com.example.mapapplication.model.responses

data class RoutesResponse(
    val routes: List<NewRoute> = emptyList()
)

data class NewRoute(
    val distanceMeters: Int? = null,
    val duration: String? = null,
    val polyline: NewPolyline? = null,
    val legs: List<NewLeg> = emptyList()
)

data class NewPolyline(
    val encodedPolyline: String? = null
)

data class NewLeg(
    val distanceMeters: Int? = null,
    val duration: String? = null,
    val steps: List<NewStep> = emptyList()
)

data class NewStep(
    val navigationInstruction: NewNavigationInstruction? = null
)

data class NewNavigationInstruction(
    val instructions: String? = null,
    val maneuver: String? = null
)