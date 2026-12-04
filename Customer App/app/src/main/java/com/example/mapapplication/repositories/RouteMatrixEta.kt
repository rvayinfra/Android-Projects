package com.example.mapapplication.repositories

import android.util.Log
import com.example.mapapplication.model.childitems.EtaResult
import com.example.mapapplication.model.requests.LatLngData
import com.example.mapapplication.model.requests.RouteMatrixDestination
import com.example.mapapplication.model.requests.RouteMatrixOrigin
import com.example.mapapplication.model.requests.RouteMatrixRequest
import com.example.mapapplication.model.requests.Waypoint
import com.example.mapapplication.model.requests.WaypointLocation
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

// TODO: move to local.properties/BuildConfig and restrict the key (Android app + Routes API) in Cloud Console.
internal const val GOOGLE_ROUTES_API_KEY = "AIzaSyCsjK1W91subfMhiX4yywS7jPoyrS5FRS0"

/** Smallest X-Goog-FieldMask for each use; never request fields we don't read. */
object RoutesFieldMask {
    /** Map route line: polyline + totals only, no steps. */
    const val ROUTE_POLYLINE =
        "routes.distanceMeters,routes.duration,routes.polyline.encodedPolyline"

    /** Single ETA (active order tracking). */
    const val ETA_ONLY = "routes.duration,routes.distanceMeters"

    /** Side-of-road / U-turn check: only the turn-by-turn text. */
    const val STEP_INSTRUCTIONS = "routes.legs.steps.navigationInstruction.instructions"

    /** Batch ETA elements. */
    const val MATRIX_ETA = "originIndex,destinationIndex,condition,duration,distanceMeters,status"
}

/**
 * ETAs from one origin to many restaurants using Routes API computeRouteMatrix:
 * one HTTP request per [MAX_DESTINATIONS_PER_REQUEST] restaurants instead of one per restaurant.
 */
object RouteMatrixEta {

    private const val TAG = "RouteMatrixEta"

    /**
     * Google allows up to 625 elements per TRAFFIC_AWARE matrix request (100 for
     * TRAFFIC_AWARE_OPTIMAL). 100 keeps us under both and keeps each response small;
     * larger lists are split and the chunks run in parallel.
     */
    private const val MAX_DESTINATIONS_PER_REQUEST = 100

    /** @return ETA per restaurant id; ids with no route (or failed chunks) are absent. */
    suspend fun computeEtas(
        repository: MainRepository,
        origin: LatLng,
        destinations: List<Pair<String, LatLng>>
    ): Map<String, EtaResult> = withContext(Dispatchers.IO) {
        if (destinations.isEmpty()) return@withContext emptyMap()

        coroutineScope {
            destinations
                .chunked(MAX_DESTINATIONS_PER_REQUEST)
                .map { chunk -> async { fetchChunk(repository, origin, chunk) } }
                .awaitAll()
                .fold(HashMap<String, EtaResult>()) { acc, part -> acc.apply { putAll(part) } }
        }
    }

    private suspend fun fetchChunk(
        repository: MainRepository,
        origin: LatLng,
        chunk: List<Pair<String, LatLng>>
    ): Map<String, EtaResult> {
        return try {
            val request = RouteMatrixRequest(
                origins = listOf(RouteMatrixOrigin(origin.toWaypoint())),
                destinations = chunk.map { (_, latLng) -> RouteMatrixDestination(latLng.toWaypoint()) }
            )

            val response = repository.computeRouteMatrix(request)
            if (!response.isSuccessful) {
                Log.e(TAG, "Matrix error ${response.code()}: ${response.errorBody()?.string()}")
                return emptyMap()
            }

            response.body().orEmpty()
                .mapNotNull { element ->
                    val index = element.destinationIndex ?: 0 // proto3 omits 0
                    val id = chunk.getOrNull(index)?.first ?: return@mapNotNull null
                    val hasError = (element.status?.code ?: 0) != 0
                    if (hasError || element.condition != "ROUTE_EXISTS") return@mapNotNull null

                    id to EtaResult(
                        durationSeconds = element.duration
                            ?.removeSuffix("s")
                            ?.toDoubleOrNull()
                            ?.toInt(),
                        distanceMeters = element.distanceMeters ?: 0,
                        requiresUTurn = false
                    )
                }
                .toMap()
        } catch (e: Exception) {
            Log.e(TAG, "Matrix request failed", e)
            emptyMap()
        }
    }

    private fun LatLng.toWaypoint() = Waypoint(
        location = WaypointLocation(latLng = LatLngData(latitude, longitude))
    )
}
