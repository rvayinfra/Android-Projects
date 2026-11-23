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
