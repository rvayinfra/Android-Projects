package com.example.adminapp.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.location.Address
import android.location.Geocoder
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.ui.theme.appThemeColor
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale


@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapPickerScreen(
    navController: NavController,
    onLocationSelected: (LatLng, Address?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val placesClient = remember {
        Places.createClient(context)
    }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var isSelectingPlace by remember {
        mutableStateOf(false)
    }

    val permissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    val fallbackLocation = LatLng(13.0827, 80.2707)

    var markerPosition by remember {
        mutableStateOf(fallbackLocation)
    }

    var resolvedAddress by remember {
        mutableStateOf<Address?>(null)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    var predictions by remember {
        mutableStateOf<List<AutocompletePrediction>>(emptyList())
    }

    var isSearching by remember {
        mutableStateOf(false)
    }

    var isFetchingAddress by remember {
        mutableStateOf(false)
    }

    var showSuggestions by remember {
        mutableStateOf(false)
    }

    var searchError by remember {
        mutableStateOf<String?>(null)
    }

    var sessionToken by remember {
        mutableStateOf(AutocompleteSessionToken.newInstance())
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            fallbackLocation,
            15f
        )
    }

    fun parseCoordinates(input: String): LatLng? {
        val parts = input.trim().split(",")

        if (parts.size != 2) return null

        val lat = parts[0].trim().toDoubleOrNull() ?: return null
        val lng = parts[1].trim().toDoubleOrNull() ?: return null

        if (lat !in -90.0..90.0) return null
        if (lng !in -180.0..180.0) return null

        return LatLng(lat, lng)
    }

    suspend fun moveToLocation(location: LatLng) {
        markerPosition = location

        cameraPositionState.animate(
            CameraUpdateFactory.newLatLngZoom(location, 16f),
            durationMs = 700
        )
    }

    // Address autocomplete
    LaunchedEffect(searchQuery) {

        if (isSelectingPlace) {
            isSelectingPlace = false
            return@LaunchedEffect
        }

        val query = searchQuery.trim()

        if (query.isEmpty()) {
            predictions = emptyList()
            showSuggestions = false
            return@LaunchedEffect
        }

        // Coordinate search in the same box
        val coordinates = parseCoordinates(query)

        if (coordinates != null) {
            predictions = emptyList()
            showSuggestions = false
            moveToLocation(coordinates)
            return@LaunchedEffect
        }

        if (query.length < 3) {
            predictions = emptyList()
            showSuggestions = false
            return@LaunchedEffect
        }

        delay(400)

        if (query != searchQuery.trim()) return@LaunchedEffect

        isSearching = true
        searchError = null

        try {
            val request =
                FindAutocompletePredictionsRequest.builder()
                    .setQuery(query)
                    .setSessionToken(sessionToken)
                    .setCountries(listOf("IN"))
                    .build()

            val response = placesClient
                .findAutocompletePredictions(request)
                .await()

            if (query == searchQuery.trim()) {
                predictions = response.autocompletePredictions
                showSuggestions = predictions.isNotEmpty()

                if (predictions.isEmpty()) {
                    searchError = "No locations found"
                }
            }
        } catch (e: Exception) {
            Log.e("MAP_PICKER", "Autocomplete error", e)
            searchError = "Unable to search locations"
            predictions = emptyList()
            showSuggestions = false
        } finally {
            isSearching = false
        }
    }

    // Reverse geocoding
    LaunchedEffect(markerPosition) {
        isFetchingAddress = true

        val address = withContext(Dispatchers.IO) {
            try {
                Geocoder(context, Locale.getDefault())
                    .getFromLocation(
                        markerPosition.latitude,
                        markerPosition.longitude,
                        1
                    )?.firstOrNull()
            } catch (e: Exception) {
                Log.e("MAP_PICKER", "Geocoder error", e)
                null
            }
        }

        resolvedAddress = address
        isFetchingAddress = false
    }

    // Current location
    LaunchedEffect(permissionState.status.isGranted) {
        if (permissionState.status.isGranted) {
            try {
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        location?.let {
                            scope.launch {
                                moveToLocation(
                                    LatLng(it.latitude, it.longitude)
                                )
                            }
                        }
                    }
            } catch (e: Exception) {
                Log.e("MAP_PICKER", "Location error", e)
            }
        } else {
            permissionState.launchPermissionRequest()
        }
    }

    // Select Google Places suggestion
    fun selectPlace(prediction: AutocompletePrediction) {

        showSuggestions = false
        predictions = emptyList()
        isSearching = true

        val request = FetchPlaceRequest.builder(
            prediction.placeId,
            listOf(
                Place.Field.LOCATION,
                Place.Field.FORMATTED_ADDRESS
            )
        )
            .setSessionToken(sessionToken)
            .build()

        placesClient.fetchPlace(request)

            .addOnSuccessListener { response ->

                val place = response.place
                val location = place.location

                if (location != null) {

                    scope.launch {
                        moveToLocation(location)
                    }

                    // Prevent another autocomplete request.
                    isSelectingPlace = true

                    searchQuery = place.formattedAddress
                        ?: prediction.getFullText(null).toString()

                    sessionToken = AutocompleteSessionToken.newInstance()
                }

                isSearching = false
            }

            .addOnFailureListener { exception ->

                Log.e("MAP_PICKER", "Place selection error", exception)

                searchError = "Unable to fetch location"
                isSearching = false
            }
    }
  /*  fun selectPlace(prediction: AutocompletePrediction) {
        showSuggestions = false
        predictions = emptyList()
        isSearching = true

        val request = FetchPlaceRequest.builder(
            prediction.placeId,
            listOf(
                Place.Field.LOCATION,
                Place.Field.FORMATTED_ADDRESS
            )
        )
            .setSessionToken(sessionToken)
            .build()

        placesClient.fetchPlace(request)
            .addOnSuccessListener { response ->
                val place = response.place
                val location = place.location

                if (location != null) {
                    scope.launch {
                        moveToLocation(location)
                    }

                    searchQuery = place.formattedAddress
                        ?: prediction.getFullText(null).toString()

                    sessionToken = AutocompleteSessionToken.newInstance()
                }

                isSearching = false
            }
            .addOnFailureListener { exception ->
                Log.e("MAP_PICKER", "Place selection error", exception)
                searchError = "Unable to fetch location"
                isSearching = false
            }
    }*/

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Select Location",
                showBackButton = true,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Text(
                    "Selected Location",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isFetchingAddress) {
                        "Fetching address..."
                    } else {
                        resolvedAddress?.getAddressLine(0)
                            ?: "Address not available"
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Latitude: ${markerPosition.latitude}\nLongitude: ${markerPosition.longitude}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(12.dp))

                PrimaryButton(
                    text = "Confirm Location",
                    onClick = {
                        onLocationSelected(
                            markerPosition,
                            resolvedAddress
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isFetchingAddress
                )
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true
                ),
                properties = MapProperties(
                    isMyLocationEnabled =
                        permissionState.status.isGranted
                ),
                onMapClick = { latLng ->
                    markerPosition = latLng
                    showSuggestions = false
                }
            ) {
                Marker(
                    state = MarkerState(position = markerPosition),
                    title = "Selected Location"
                )
            }

            // Search field and dropdown
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search address or enter lat, long")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },
                    trailingIcon = {
                        if (isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    predictions = emptyList()
                                    showSuggestions = false
                                    searchError = null
                                }
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Clear"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.Black,
                        fontSize = 16.sp
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        disabledTextColor = Color.Black,

                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,

                        focusedPlaceholderColor = Color.Gray,
                        unfocusedPlaceholderColor = Color.Gray,

                        focusedLeadingIconColor = Color.Black,
                        unfocusedLeadingIconColor = Color.Black,

                        focusedTrailingIconColor = Color.Black,
                        unfocusedTrailingIconColor = Color.Black,

                        focusedBorderColor = appThemeColor,
                        unfocusedBorderColor = Color.Gray,

                        cursorColor = Color.Black
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            parseCoordinates(searchQuery)?.let {
                                scope.launch {
                                    moveToLocation(it)
                                }
                                showSuggestions = false
                            }
                        }
                    )
                )

                if (showSuggestions && predictions.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 6.dp
                        )
                    ) {
                        Column {
                            predictions.forEachIndexed { index, prediction ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                prediction
                                                    .getPrimaryText(null)
                                                    .toString()
                                            )

                                            Text(
                                                prediction
                                                    .getSecondaryText(null)
                                                    .toString(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.Gray
                                            )
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        selectPlace(prediction)
                                    }
                                )

                                if (index < predictions.lastIndex) {
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }

                searchError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
/*@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MapPickerScreen(
    navController: NavController,
    onLocationSelected: (LatLng, Address?) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Location permission
    val permissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    // Fused location client
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Fallback location (Chennai)
    val fallbackLatLng = LatLng(13.0827, 80.2707)

    var markerPosition by remember { mutableStateOf(fallbackLatLng) }
    var resolvedAddress by remember { mutableStateOf<Address?>(null) }
    var isFetchingAddress by remember { mutableStateOf(false) }

    // Camera state
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(fallbackLatLng, 16f)
    }

    // Request permission + fetch current location
    LaunchedEffect(permissionState.status.isGranted) {
        if (permissionState.status.isGranted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val currentLatLng = LatLng(it.latitude, it.longitude)
                    markerPosition = currentLatLng

                    cameraPositionState.position =
                        CameraPosition.fromLatLngZoom(currentLatLng, 16f)
                }
            }
        } else {
            permissionState.launchPermissionRequest()
        }
    }

    // Fetch address when marker changes
    LaunchedEffect(markerPosition) {
        isFetchingAddress = true
        coroutineScope.launch {
            val geocoder = Geocoder(context, Locale.getDefault())
            val address = try {
                withContext(Dispatchers.IO) {
                    geocoder.getFromLocation(
                        markerPosition.latitude,
                        markerPosition.longitude,
                        1
                    )
                }?.firstOrNull()
            } catch (e: Exception) {
                null
            }
            resolvedAddress = address
            isFetchingAddress = false
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Select Location",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (isFetchingAddress) {
                    Text("Fetching address...", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        text = resolvedAddress?.getAddressLine(0)
                            ?: "Tap on map to select location",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                PrimaryButton(
                    text = "Confirm Location",
                    onClick = {
                        onLocationSelected(markerPosition, resolvedAddress)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    enabled = !isFetchingAddress
                )
            }
        }
    ) { padding ->

        GoogleMap(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(zoomControlsEnabled = true),
            properties = MapProperties(
                isMyLocationEnabled = permissionState.status.isGranted
            ),
            onMapClick = { latLng ->
                markerPosition = latLng
            }
        ) {
            Marker(
                state = MarkerState(position = markerPosition),
                title = "Selected Location"
            )
        }
    }
}*/
