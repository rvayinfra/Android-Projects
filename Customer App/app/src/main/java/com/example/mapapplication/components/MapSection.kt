package com.example.mapapplication.components

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.scale
import com.example.mapapplication.R
import com.example.mapapplication.utility.toTitleCase
import com.example.mapapplication.viewmodel.HomeViewModel1
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MapSection(
    uiState: HomeViewModel1.HomeUiState,
    onMarkerClick: (String) -> Unit,
    /** Keeps the map's own UI (Google logo, camera centre) clear of what overlaps it. */
    contentPadding: PaddingValues = PaddingValues()
) {

    val context = LocalContext.current

    val cameraPositionState = rememberCameraPositionState()

    val currentLocation = uiState.currentLocation
    val destination = uiState.destination

    // Keep one marker state
    val markerState = rememberMarkerState()

    // Previous location for rotation
    var previousLocation by remember {
        mutableStateOf<LatLng?>(null)
    }

    // Vehicle rotation
    var rotation by remember {
        mutableFloatStateOf(0f)
    }

    // Center map only once
    var hasCenteredMap by rememberSaveable {
        mutableStateOf(false)
    }

    // Vehicle icon
    var vehicleIcon by remember {
        mutableStateOf<BitmapDescriptor?>(null)
    }

    val hasRestaurants =
        uiState.restaurants.isNotEmpty()

    var isAutoZoomEnabled by remember {
        mutableStateOf(true)
    }

    var manualInteractionJob by remember {
        mutableStateOf<Job?>(null)
    }

    val coroutineScope = rememberCoroutineScope()

    var isProgrammaticMove by remember {
        mutableStateOf(false)
    }
    var googleMap by remember {
        mutableStateOf<GoogleMap?>(null)
    }
    var lastBearing by remember {
        mutableFloatStateOf(0f)
    }

    var restaurantCameraInitialized by rememberSaveable {
        mutableStateOf(false)
    }

    var previousRestaurantsCount by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(cameraPositionState.isMoving) {


        if (
            cameraPositionState.isMoving &&
            !isProgrammaticMove
           /* cameraPositionState.cameraMoveStartedReason ==
            CameraMoveStartedReason.GESTURE*/
        ) {

            isAutoZoomEnabled = false

            // cancel previous timer
            manualInteractionJob?.cancel()

            // restart 30 sec timer
            manualInteractionJob = coroutineScope.launch {

                delay(10_000)

                isAutoZoomEnabled = true
            }
        }
    }

    // Create vehicle icon safely
    LaunchedEffect(Unit) {

        val bitmap = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.vehicle
        )

        val scaledBitmap = bitmap.scale(70, 70, false)

        vehicleIcon = BitmapDescriptorFactory.fromBitmap(
            scaledBitmap
        )
    }

    // Update marker position + rotation
    LaunchedEffect(currentLocation) {

        currentLocation ?: return@LaunchedEffect
       // destination ?: return@LaunchedEffect

        val start = markerState.position
        val end = currentLocation

        // First time
        if (start == LatLng(0.0, 0.0)) {

            markerState.position = end

        } else {

            // Rotate vehicle
            rotation = getBearing(start, end)

            // Smooth animation
            val animationDuration = 1000L
            val frameDuration = 16L

            val steps = (animationDuration / frameDuration).toInt()

            for (i in 0..steps) {

                val fraction = i / steps.toFloat()

                val lat = start.latitude +
                        (end.latitude - start.latitude) * fraction

                val lng = start.longitude +
                        (end.longitude - start.longitude) * fraction

                markerState.position = LatLng(lat, lng)

                delay(frameDuration)
            }
        }

        previousLocation = currentLocation

        // BEFORE RESTAURANTS
       /* if (!hasRestaurants && !uiState.isOrderActive) {

            if (!hasCenteredMap) {

                hasCenteredMap = true

                cameraPositionState.animate(
                    update = CameraUpdateFactory.newLatLngZoom(
                        currentLocation,
                        15f
                    ),
                    durationMs = 1000
                )
            }

        }*/
// ORDER ACTIVE -> NORMAL GOOGLE MAP STYLE
        /*else*/ if (uiState.isOrderActive && isAutoZoomEnabled) {

            if (destination != null) {
                val bearing = getBearing(
                    currentLocation,
                    destination
                )
                val cameraTarget = getOffsetPoint(
                    start = currentLocation,
                    bearing = bearing,
                    distanceMeters = 2000.0
                )
                cameraPositionState.animate(
                    CameraUpdateFactory.newCameraPosition(
                        CameraPosition.Builder()
                            .target(cameraTarget)
                            .zoom(14f)
                            .bearing(bearing)
                            .tilt(67f)
                            .build()
                    ),
                    durationMs = 1000
                )
            }
        }
        else if (destination != null && isAutoZoomEnabled) {

            if (uiState.zoomLevelPoints.isNotEmpty()) {

                val endPoint =
                    uiState.zoomLevelPoints.last()

                val bearing = getBearing(
                    currentLocation,
                    endPoint
                )
                val cameraTarget = getOffsetPoint(
                    start = currentLocation,
                    bearing = bearing,
                    distanceMeters = 17000.0 // try 2km
                )
                cameraPositionState.animate(
                    CameraUpdateFactory.newCameraPosition(
                        CameraPosition.Builder()
                            .target(cameraTarget)
                            .zoom(11f)   // adjust for 50km
                            .bearing(bearing)
                            .tilt(45f)
                            .build()
                    ),
                    durationMs = 1000
                )
            }
        } else {

        if (!hasCenteredMap) {

            hasCenteredMap = true

            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(
                    currentLocation,
                    15f
                ),
                1000
            )
        }
        }
    }
    // Destination cleared (not on first launch): leave the tilted route view and
    // centre back on the user, like before a destination was entered.
    var hadDestination by remember { mutableStateOf(destination != null) }
    LaunchedEffect(destination) {
        if (destination != null) {
            hadDestination = true
            return@LaunchedEffect
        }
        if (!hadDestination || uiState.isOrderActive) return@LaunchedEffect
        hadDestination = false

        val location = uiState.currentLocation ?: return@LaunchedEffect
        isProgrammaticMove = true
        try {
            cameraPositionState.animate(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(location)
                        .zoom(15f)
                        .bearing(0f)
                        .tilt(0f)
                        .build()
                ),
                durationMs = 1000
            )
        } finally {
            isProgrammaticMove = false
        }
    }

    LaunchedEffect(hasRestaurants) {

        if (!hasRestaurants) {
            restaurantCameraInitialized = false
        }
    }
    // Edge to edge: no padding, frame or background around the map
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        contentPadding = contentPadding
    ) {
        MapEffect(Unit) { map ->
            googleMap = map
        }

        // Moving Vehicle Marker
        currentLocation?.let {

            Marker(
                state = markerState,
                title = "My Vehicle",
                icon = vehicleIcon
                    ?: BitmapDescriptorFactory.defaultMarker(),
                flat = true,
                rotation = rotation,
                anchor = Offset(0.5f, 0.5f)
            )
        }

        // USER ENTERED DESTINATION MARKER
        if (!uiState.isOrderActive) {

            uiState.destination?.let { destination ->

                Marker(
                    state = MarkerState(position = destination),
                    title = "Destination",
                    icon = BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_BLUE
                    )
                )
            }
        }

        // BEFORE ORDER -> show all restaurants
        if (!uiState.isOrderActive) {

            uiState.restaurants.forEach { restaurant ->

                val markerState = remember(restaurant.id) {
                    MarkerState(position = restaurant.locationPoint)
                }

                Marker(
                    state = markerState,
                    title = restaurant.name.toTitleCase(),
                    onClick = {

                        Log.d("MARKER", "Clicked ${restaurant.name}")

                        restaurant.id?.let {
                            onMarkerClick(it)
                        }

                        false
                    }
                )
            }

        }
// AFTER ORDER -> show only destination restaurant
        else {

            uiState.selectedRestaurant?.let { restaurant ->

                Marker(
                    state = MarkerState(
                        position = restaurant.locationPoint
                    ),
                    title = restaurant.name.toTitleCase(),
                )
            }

            // fallback if selectedRestaurant becomes null
                ?: uiState.destination?.let { destination ->

                    Marker(
                        state = MarkerState(position = destination),
                        title = "Destination"
                    )
                }
        }

        // Route polyline
        if (uiState.route.isNotEmpty()) {

            if (uiState.traveledRoute?.isNotEmpty() == true) {

                Polyline(
                    points = uiState.traveledRoute,
                    color = Color.Gray,
                    width = 10f
                )
            }
            if (uiState.remainingRoute?.isNotEmpty() == true) {

                Polyline(
                    points = uiState.remainingRoute,
                    color = Color.Blue,
                    width = 12f
                )
            }

        }
    }
}


fun getBearing(
    start: LatLng,
    end: LatLng
): Float {

    val startLat = Math.toRadians(start.latitude)
    val startLng = Math.toRadians(start.longitude)

    val endLat = Math.toRadians(end.latitude)
    val endLng = Math.toRadians(end.longitude)

    val dLng = endLng - startLng

    val y = sin(dLng) * cos(endLat)

    val x = cos(startLat) * sin(endLat) -
            sin(startLat) * cos(endLat) * cos(dLng)

    var bearing = Math.toDegrees(
        atan2(y, x)
    )

    bearing = (bearing + 360) % 360

    return bearing.toFloat()
}
suspend fun animateNavigationCamera(
    cameraPositionState: CameraPositionState,
    currentLocation: LatLng,
    destination: LatLng
) {

    val bearing = getBearing(
        currentLocation,
        destination
    )

    cameraPositionState.animate(
        CameraUpdateFactory.newCameraPosition(
            CameraPosition.Builder()
                .target(currentLocation)
                .zoom(14f)
                .bearing(bearing)
                .tilt(45f)
                .build()
        ),
        durationMs = 1000
    )
}

fun getOffsetPoint(
    start: LatLng,
    bearing: Float,
    distanceMeters: Double
): LatLng {

    val radius = 6378137.0

    val lat1 = Math.toRadians(start.latitude)
    val lon1 = Math.toRadians(start.longitude)

    val angularDistance = distanceMeters / radius
    val bearingRad = Math.toRadians(bearing.toDouble())

    val lat2 = asin(
        sin(lat1) * cos(angularDistance) +
                cos(lat1) * sin(angularDistance) * cos(bearingRad)
    )

    val lon2 = lon1 + atan2(
        sin(bearingRad) * sin(angularDistance) * cos(lat1),
        cos(angularDistance) - sin(lat1) * sin(lat2)
    )

    return LatLng(
        Math.toDegrees(lat2),
        Math.toDegrees(lon2)
    )
}
