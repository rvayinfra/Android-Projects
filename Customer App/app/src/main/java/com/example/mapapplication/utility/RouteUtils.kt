package com.example.mapapplication.utility

import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.model.childitems.RestaurantSideResult
import com.example.mapapplication.model.responses.DirectionResponse
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import kotlin.math.cos
import kotlin.math.hypot
object RouteUtils {

    fun getRestaurantSide(
        routePoints: List<LatLng>,
        restaurant: LatLng
    ): RestaurantSideResult {

        if (routePoints.size < 2) {
            return RestaurantSideResult(false, Double.MAX_VALUE)
        }

        val earthRadius = 6371000.0
        val lat = Math.toRadians(restaurant.latitude)
        val cosLat = cos(lat)

        fun project(point: LatLng): Pair<Double, Double> {
            val x = Math.toRadians(
                point.longitude - restaurant.longitude
            ) * earthRadius * cosLat

            val y = Math.toRadians(
                point.latitude - restaurant.latitude
            ) * earthRadius

            return Pair(x, y)
        }

        var minDistance = Double.MAX_VALUE
        var isLeft = false

        for (i in 0 until routePoints.size - 1) {

            val a = project(routePoints[i])
            val b = project(routePoints[i + 1])

            val dx = b.first - a.first
            val dy = b.second - a.second

            val lengthSquared = dx * dx + dy * dy

            if (lengthSquared < 0.0001) continue

            // Find the closest point on this route segment
            val t = (
                    -(a.first * dx + a.second * dy) / lengthSquared
                    ).coerceIn(0.0, 1.0)

            val closestX = a.first + t * dx
            val closestY = a.second + t * dy

            val distance = hypot(closestX, closestY)

            if (distance < minDistance) {

                minDistance = distance

                // Cross product: positive means left
                // relative to direction A -> B.
                val cross = dx * (-a.second) -
                        dy * (-a.first)

                isLeft = cross > 0
            }
        }

        return RestaurantSideResult(
            isLeftSide = isLeft,
            distanceFromRouteMeters = minDistance
        )
    }

    fun decodeRoutePolyline(
        response: DirectionResponse
    ): List<LatLng> {

        val encodedPolyline = response
            .routes
            .firstOrNull()
            ?.overviewPolyline
            ?.points

        if (encodedPolyline.isNullOrEmpty()) {
            return emptyList()
        }

        return PolyUtil.decode(encodedPolyline)
    }

    fun filterLeftSideRestaurants(
        restaurants: List<RecyclerData>,
        routePoints: List<LatLng>
    ): List<RecyclerData> {

        return restaurants.filter { restaurant ->

            val result = getRestaurantSide(
                routePoints = routePoints,
                restaurant = LatLng(
                    restaurant.locationPoint.latitude,
                    restaurant.locationPoint.longitude
                )
            )

           /* This means restaurants more than 100 metres from the route will also be rejected, even if they are on the left.*/
            /*You can adjust the 100 metre threshold depending on how far restaurants are located from highway service roads.*/
            result.isLeftSide &&
                    result.distanceFromRouteMeters <= 100
        }
    }


    /**
     * Keeps only restaurants still AHEAD of the user along the route.
     * Once the user drives past a restaurant, reaching it needs a U-turn, so it is dropped.
     * Pure geometry on the cached route: no API calls.
     */
    fun filterRestaurantsAhead(
        restaurants: List<RecyclerData>,
        routePoints: List<LatLng>,
        currentLocation: LatLng?
    ): List<RecyclerData> {

        if (currentLocation == null || routePoints.size < 2) return restaurants

        val projection = RouteProjection(routePoints)
        val userAlong = projection.distanceAlong(currentLocation)

        return restaurants.filter { restaurant ->
            projection.distanceAlong(restaurant.locationPoint) > userAlong
        }
    }

    /**
     * Route projected once onto a flat plane (fine at ~50 km scale), so the user's and every
     * restaurant's "distance along the route" are measured on the same scale.
     */
    private class RouteProjection(route: List<LatLng>) {

        private val earthRadius = 6371000.0
        private val origin = route.first()
        private val cosLat = cos(Math.toRadians(origin.latitude))

        private val xs = DoubleArray(route.size)
        private val ys = DoubleArray(route.size)
        /** Meters from route start to each point. */
        private val cumulative = DoubleArray(route.size)

        init {
            route.forEachIndexed { i, p ->
                xs[i] = Math.toRadians(p.longitude - origin.longitude) * earthRadius * cosLat
                ys[i] = Math.toRadians(p.latitude - origin.latitude) * earthRadius
                if (i > 0) {
                    cumulative[i] = cumulative[i - 1] + hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1])
                }
            }
        }

        /** Meters from route start to the point's nearest spot on the route. */
        fun distanceAlong(point: LatLng): Double {
            val px = Math.toRadians(point.longitude - origin.longitude) * earthRadius * cosLat
            val py = Math.toRadians(point.latitude - origin.latitude) * earthRadius

            var bestDistance = Double.MAX_VALUE
            var bestAlong = 0.0

            for (i in 0 until xs.size - 1) {
                val dx = xs[i + 1] - xs[i]
                val dy = ys[i + 1] - ys[i]
                val lengthSquared = dx * dx + dy * dy
                if (lengthSquared < 0.0001) continue

                val t = (((px - xs[i]) * dx + (py - ys[i]) * dy) / lengthSquared).coerceIn(0.0, 1.0)
                val distance = hypot(xs[i] + t * dx - px, ys[i] + t * dy - py)

                if (distance < bestDistance) {
                    bestDistance = distance
                    bestAlong = cumulative[i] + t * (cumulative[i + 1] - cumulative[i])
                }
            }
            return bestAlong
        }
    }

    private fun parseDuration(duration: String?): Int? {
        return duration
            ?.removeSuffix("s")
            ?.toDoubleOrNull()
            ?.toInt()
    }

}
/*
fun findNearestRouteIndex(
    point: LatLng,
    route: List<LatLng>
): Int {

    var nearestIndex = 0
    var minDistance = Double.MAX_VALUE

    route.forEachIndexed { index, routePoint ->

        val distance = calculateDistance(
            point.latitude,
            point.longitude,
            routePoint.latitude,
            routePoint.longitude
        )

        if (distance < minDistance) {
            minDistance = distance
            nearestIndex = index
        }
    }

    return nearestIndex
}*/
