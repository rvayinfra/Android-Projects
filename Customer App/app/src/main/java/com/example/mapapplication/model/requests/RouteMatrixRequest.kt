package com.example.mapapplication.model.requests

/**
 * Body for Routes API `distanceMatrix/v2:computeRouteMatrix`.
 * One origin x N destinations gives N ETAs in a single request.
 */
data class RouteMatrixRequest(
    val origins: List<RouteMatrixOrigin>,
    val destinations: List<RouteMatrixDestination>,
    val travelMode: String = "DRIVE",
    val routingPreference: String = "TRAFFIC_AWARE"
)

data class RouteMatrixOrigin(
    val waypoint: Waypoint
)

data class RouteMatrixDestination(
    val waypoint: Waypoint
)
