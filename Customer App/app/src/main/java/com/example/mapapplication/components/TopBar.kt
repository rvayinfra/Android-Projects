

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppFonts
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Height of the menu / profile circles and the search pill. */
private val BarItemSize = 48.dp

/** "Enter your Destination" placeholder and typed text in the search pill. */
private val SearchTextStyle = TextStyle(
    fontFamily = AppFonts.NotoSans,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    color = AppColors.PlaceholderGrey
)

/** White circle with a soft shadow over the map (menu, profile, collapsed search). */
@Composable
private fun CircleBarButton(
    onClick: () -> Unit,
    imageVector: ImageVector,
    contentDescription: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = AppColors.White,
        shadowElevation = 6.dp,
        modifier = Modifier.size(BarItemSize)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = AppColors.Black,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit,
    onPlaceSelected: (LatLng) -> Unit,
    isOrderActive: Boolean,
    /** The destination text was erased completely (backspace or the clear button). */
    onDestinationCleared: () -> Unit = {},
    onProfileClick: () -> Unit = {} // TODO: no profile screen in the customer app yet
) {
    val context = LocalContext.current

    // Places must already be initialized in Application.onCreate()
    val placesClient = remember {
        Places.createClient(context)
    }

    var query by remember { mutableStateOf("") }

    var predictions by remember {
        mutableStateOf<List<AutocompletePrediction>>(emptyList())
    }

    var isExpanded by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val coroutineScope = rememberCoroutineScope()

    var searchJob by remember {
        mutableStateOf<Job?>(null)
    }

    var lastSearch by remember {
        mutableStateOf("")
    }

    Box(
        modifier = modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 12.dp, end = 12.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // MENU BUTTON
            CircleBarButton(
                onClick = onMenuClick,
                imageVector = Icons.Rounded.Menu,
                contentDescription = "Menu"
            )

            Spacer(modifier = Modifier.width(8.dp))

            // SEARCH UI
            // The full search pill stays visible after a destination is picked
            // (it shows the chosen place), so it can be changed at any time.
            if (!isOrderActive) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(BarItemSize)
                        .shadow(
                            elevation = 6.dp,
                            shape = CircleShape
                        )
                        .background(
                            AppColors.White,
                            CircleShape
                        )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        BasicTextField(
                            value = query,
                            onValueChange = { text ->

                                query = text

                                searchJob?.cancel()

                                // Whole destination erased: back to the welcome state
                                if (text.isBlank()) onDestinationCleared()

                                if (text.trim().length <= 2) {
                                    predictions = emptyList()
                                    isExpanded = false
                                    lastSearch = ""
                                    return@BasicTextField
                                }

                                searchJob = coroutineScope.launch {

                                    delay(300)

                                    if (text == lastSearch) return@launch

                                    lastSearch = text

                                    val request =
                                        FindAutocompletePredictionsRequest
                                            .builder()
                                            .setQuery(text)
                                            .setCountries(listOf("IN"))
                                            .build()

                                    placesClient
                                        .findAutocompletePredictions(request)
                                        .addOnSuccessListener { response ->

                                            if (query != text) return@addOnSuccessListener

                                            predictions =
                                                response.autocompletePredictions

                                            isExpanded = predictions.isNotEmpty()
                                        }
                                        .addOnFailureListener { exception ->

                                            Log.e(
                                                "PlacesAPI",
                                                "Autocomplete failed: ${exception.message}",
                                                exception
                                            )

                                            if (query != text) return@addOnFailureListener

                                            predictions = emptyList()
                                            isExpanded = false
                                        }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = SearchTextStyle.copy(color = AppColors.Black),
                            cursorBrush = SolidColor(AppColors.Black),
                            decorationBox = { innerTextField ->

                                if (query.isEmpty()) {
                                    // Shrink the hint until it fits on one line, so narrow screens or
                                    // large system font sizes don't cut it down to "Enter your".
                                    var hintFontSize by remember { mutableStateOf(SearchTextStyle.fontSize) }
                                    var hintReady by remember { mutableStateOf(false) }
                                    Text(
                                        text = "Enter your Destination",
                                        style = SearchTextStyle.copy(fontSize = hintFontSize),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        onTextLayout = { result ->
                                            if (result.hasVisualOverflow && hintFontSize.value > 11f) {
                                                hintFontSize = (hintFontSize.value * 0.92f).sp
                                            } else {
                                                hintReady = true
                                            }
                                        },
                                        modifier = Modifier.drawWithContent {
                                            if (hintReady) drawContent()
                                        }
                                    )
                                }

                                innerTextField()
                            }
                        )

                        // Search icon on the right; it becomes a clear button once typing starts
                        if (query.isNotEmpty()) {

                            IconButton(
                                onClick = {

                                    searchJob?.cancel()

                                    query = ""
                                    predictions = emptyList()
                                    isExpanded = false
                                    lastSearch = ""
                                    onDestinationCleared()
                                }
                            ) {

                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Clear",
                                    tint = AppColors.Black,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {

                            Box(
                                modifier = Modifier.size(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = AppColors.Black,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

            } else {

                // Active order: no destination search, keep menu/profile at the edges
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.width(8.dp))

            // PROFILE BUTTON
            CircleBarButton(
                onClick = onProfileClick,
                imageVector = Icons.Outlined.Person,
                contentDescription = "Profile"
            )
        }

        // AUTOCOMPLETE DROPDOWN
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = {
                isExpanded = false
            },
            properties = PopupProperties(
                focusable = false
            ),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 300.dp)
        ) {

            predictions.forEach { prediction ->

                DropdownMenuItem(
                    text = {
                        Text(
                            prediction.getFullText(null).toString()
                        )
                    },
                    onClick = {

                        searchJob?.cancel()

                        query = prediction.getFullText(null).toString()
                        isExpanded = false

                        // Destination chosen: close the keyboard and leave the field
                        keyboardController?.hide()
                        focusManager.clearFocus()

                        val placeRequest =
                            FetchPlaceRequest.builder(
                                prediction.placeId,
                                listOf(Place.Field.LAT_LNG)
                            ).build()

                        placesClient
                            .fetchPlace(placeRequest)
                            .addOnSuccessListener { response ->

                                response.place.latLng?.let { latLng ->

                                    onPlaceSelected(latLng)
                                }
                            }
                            .addOnFailureListener { exception ->

                                Log.e(
                                    "PlacesAPI",
                                    "Fetch place failed: ${exception.message}",
                                    exception
                                )
                            }
                    }
                )
            }
        }
    }
}



/*
package com.example.mapapplication.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit,
    onPlaceSelected: (LatLng) -> Unit,
    hasRestaurants: Boolean,
    isOrderActive: Boolean
) {
    val context = LocalContext.current
    val placesClient = remember { Places.createClient(context) }

    var query by remember { mutableStateOf("") }
    var predictions by remember { mutableStateOf<List<AutocompletePrediction>>(emptyList()) }
    var isExpanded by remember { mutableStateOf(false) }

    var showSearchBar by remember {
        mutableStateOf(!hasRestaurants)
    }
    val coroutineScope = rememberCoroutineScope()

    var searchJob by remember {
        mutableStateOf<Job?>(null)
    }
    var lastSearch by remember {
        mutableStateOf("")
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // MENU BUTTON
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier
                    .size(50.dp)
            ) {
                Icon(
                    Icons.Default.Menu,
                    contentDescription = "Menu"
                )
            }

            // SEARCH UI
            if (showSearchBar && !isOrderActive) {

                // FULL SEARCH BAR

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .padding(start = 8.dp, end = 8.dp)
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .background(
                            Color.White,
                            RoundedCornerShape(14.dp)
                        )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        BasicTextField(
                            value = query,
                            onValueChange = { text ->

                                query = text

                                searchJob?.cancel()

                                if (text.trim().length <= 2) {
                                    predictions = emptyList()
                                    isExpanded = false
                                    return@BasicTextField
                                }

                                searchJob = coroutineScope.launch {

                                    delay(300)   // Wait until user stops typing

                                    if (text == lastSearch) return@launch
                                    lastSearch = text

                                    val request =
                                        FindAutocompletePredictionsRequest.builder()
                                            .setQuery(text)
                                            .setCountries(listOf("IN"))
                                            .build()

                                    placesClient.findAutocompletePredictions(request)
                                        .addOnSuccessListener { response ->

                                            // Ignore old responses
                                            if (query != text) return@addOnSuccessListener

                                            predictions = response.autocompletePredictions
                                            isExpanded = predictions.isNotEmpty()
                                        }
                                        .addOnFailureListener {

                                            if (query != text) return@addOnFailureListener

                                            predictions = emptyList()
                                            isExpanded = false
                                        }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.Black,
                                fontSize = 15.sp
                            ),
                            decorationBox = { innerTextField ->

                                if (query.isEmpty()) {

                                    Text(
                                        text = "Search destination",
                                        color = Color.Gray,
                                        fontSize = 15.sp
                                    )
                                }

                                innerTextField()
                            }
                        )

                        if (query.isNotEmpty()) {

                            IconButton(
                                onClick = {

                                    searchJob?.cancel()
                                    query = ""
                                    predictions = emptyList()
                                    isExpanded = false
                                }
                            ) {

                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }
                }

            } else {

                // SMALL SEARCH BUTTON
                if (!isOrderActive) {
                    IconButton(
                        onClick = {
                            showSearchBar = true
                        },
                        modifier = Modifier
                            .background(
                                Color.White.copy(alpha = 0.9f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Edit Destination"
                        )
                    }
                }
            }
        }

        // DROPDOWN
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            properties = PopupProperties(
                focusable = false
            ),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 300.dp)
        ) {

            predictions.forEach { prediction ->

                DropdownMenuItem(
                    text = {
                        Text(
                            prediction.getFullText(null).toString()
                        )
                    },
                    onClick = {

                        searchJob?.cancel()
                        query = prediction.getFullText(null).toString()

                        isExpanded = false

                        val placeRequest =
                            FetchPlaceRequest.builder(
                                prediction.placeId,
                                listOf(Place.Field.LAT_LNG)
                            ).build()

                        placesClient.fetchPlace(placeRequest)
                            .addOnSuccessListener { placeResponse ->

                                placeResponse.place.latLng?.let {
                                    onPlaceSelected(it)
                                    showSearchBar = false
                                }
                            }
                    }
                )
            }
        }
    }
}
*/
