package com.example.mapapplication.model.responses

/**
 * One element of the computeRouteMatrix response (the body is a JSON array of these).
 *
 * Proto3 JSON leaves out default values, so an index of 0 arrives as a missing field;
 * read indexes with `?: 0`.
 */
data class RouteMatrixElement(
    val originIndex: Int? = null,
    val destinationIndex: Int? = null,
    /** ROUTE_EXISTS, ROUTE_NOT_FOUND, ... */
    val condition: String? = null,
    val distanceMeters: Int? = null,
    /** e.g. "300s" */
    val duration: String? = null,
    val status: RouteMatrixStatus? = null
)

data class RouteMatrixStatus(
    val code: Int? = null,
    val message: String? = null
)
