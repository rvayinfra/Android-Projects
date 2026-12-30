package com.example.adminapp.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.NavController
import com.example.adminapp.R
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandHeader
import com.example.adminapp.ui.theme.DisabledFill
import com.example.adminapp.ui.theme.FieldErrorText
import com.example.adminapp.ui.theme.FieldText
import com.example.adminapp.ui.theme.HelpText
import com.example.adminapp.ui.theme.PlaceholderGrey
import com.example.adminapp.ui.theme.SectionHeading
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.maps.android.compose.DragState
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

    val focusManager = LocalFocusManager.current
    val markerState = remember { MarkerState(position = fallbackLocation) }
    var sheetHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    // The pin follows the selected place, and dragging the pin selects a new one.
    LaunchedEffect(markerPosition) {
        markerState.position = markerPosition
    }
    LaunchedEffect(markerState) {
        snapshotFlow { markerState.dragState }.collect { dragState ->
            if (dragState == DragState.END) markerPosition = markerState.position
        }
    }

    fun zoomBy(amount: Float) {
        scope.launch {
            cameraPositionState.animate(CameraUpdateFactory.zoomBy(amount), durationMs = 200)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BrandHeader(
            onBack = { navController.popBackStack() },
            title = "Select Location"
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = false,
                    mapToolbarEnabled = false
                ),
                properties = MapProperties(
                    isMyLocationEnabled =
                        permissionState.status.isGranted
                ),
                // Keeps the Google logo and the centre of the map above the sheet.
                contentPadding = PaddingValues(bottom = sheetHeight),
                onMapClick = { latLng ->
                    focusManager.clearFocus()
                    markerPosition = latLng
                    showSuggestions = false
                }
            ) {
                // Created here because the map must be ready first.
                val pinIcon = remember { mapPinIcon(context) }
                Marker(
                    state = markerState,
                    icon = pinIcon,
                    anchor = Offset(0.5f, MAP_PIN_TIP),
                    draggable = true,
                    title = "Selected Location"
                )
            }

            ZoomControls(
                onZoomIn = { zoomBy(1f) },
                onZoomOut = { zoomBy(-1f) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = sheetHeight + 14.dp)
            )

            SelectedLocationSheet(
                address = if (isFetchingAddress) {
                    "Fetching address..."
                } else {
                    resolvedAddress?.getAddressLine(0)
                        ?: "Address not available"
                },
                position = markerPosition,
                confirmEnabled = !isFetchingAddress,
                onConfirm = { onLocationSelected(markerPosition, resolvedAddress) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { sheetHeight = with(density) { it.height.toDp() } }
            )

            // Search field and suggestions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 16.dp, end = 12.dp)
            ) {
                SearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    isSearching = isSearching,
                    onClear = {
                        searchQuery = ""
                        predictions = emptyList()
                        showSuggestions = false
                        searchError = null
                    },
                    onSearch = {
                        focusManager.clearFocus()
                        parseCoordinates(searchQuery)?.let {
                            scope.launch {
                                moveToLocation(it)
                            }
                            showSuggestions = false
                        }
                    }
                )

                if (showSuggestions && predictions.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .shadow(6.dp, RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .verticalScroll(rememberScrollState())
                    ) {
                        predictions.forEachIndexed { index, prediction ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = prediction.getPrimaryText(null).toString(),
                                            style = FieldText
                                        )
                                        Text(
                                            text = prediction.getSecondaryText(null).toString(),
                                            style = HelpText
                                        )
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Place,
                                        contentDescription = null,
                                        tint = Color.Black
                                    )
                                },
                                onClick = {
                                    focusManager.clearFocus()
                                    selectPlace(prediction)
                                }
                            )

                            if (index < predictions.lastIndex) {
                                HorizontalDivider(color = DisabledFill)
                            }
                        }
                    }
                }

                searchError?.let {
                    Text(
                        text = it,
                        style = FieldErrorText,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/** Where the pin's tip is in ic_map_pin, as a share of its height (58 of 62). */
private const val MAP_PIN_TIP = 58f / 62f

private fun mapPinIcon(context: Context): BitmapDescriptor? {
    val drawable = ContextCompat.getDrawable(context, R.drawable.ic_map_pin) ?: return null
    return BitmapDescriptorFactory.fromBitmap(drawable.toBitmap())
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    isSearching: Boolean,
    onClear: () -> Unit,
    onSearch: () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = FieldText,
        cursorBrush = SolidColor(Color.Black),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.White, shape)
                    .border(1.dp, Color.Black, shape)
                    .padding(start = 21.dp, end = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search address or enter lat, long",
                            style = FieldText,
                            color = PlaceholderGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.Black
                    )
                } else if (query.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    )
}

/** White 46 x 92 pill; each half is one button. */
@Composable
private fun ZoomControls(
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(46.dp, 92.dp)
            .shadow(4.dp, CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column {
            ZoomButton(Icons.Rounded.Add, "Zoom in", onZoomIn)
            ZoomButton(Icons.Rounded.Remove, "Zoom out", onZoomOut)
        }
        HorizontalDivider(modifier = Modifier.width(26.dp), color = DisabledFill)
    }
}

@Composable
private fun ZoomButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = Color.Black,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun SelectedLocationSheet(
    address: String,
    position: LatLng,
    confirmEnabled: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            // Taps on the sheet must not reach the map behind it.
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(
                start = 20.dp,
                top = 18.dp,
                end = 20.dp,
                bottom = maxOf(29.dp, navBarBottom + 12.dp)
            )
    ) {
        Text(text = "Selected Location", style = SectionHeading)
        Spacer(Modifier.height(4.dp))
        Text(
            text = address,
            style = FieldText,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Latitude: ${formatCoordinate(position.latitude)}",
                style = HelpText,
                color = PlaceholderGrey
            )
            Text(
                text = "Longitude: ${formatCoordinate(position.longitude)}",
                style = HelpText,
                color = PlaceholderGrey
            )
        }
        Spacer(Modifier.height(20.dp))
        BrandButton(
            text = "Confirm Location",
            onClick = onConfirm,
            enabled = confirmEnabled,
            showArrow = false
        )
    }
}

private fun formatCoordinate(value: Double): String = String.format(Locale.US, "%.4f", value)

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
