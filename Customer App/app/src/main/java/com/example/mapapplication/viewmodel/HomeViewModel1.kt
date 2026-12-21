package com.example.mapapplication.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.example.mapapplication.model.childitems.PlaceHolderData
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.model.data.OrderDetails
import com.example.mapapplication.model.requests.BoundariesItem
import com.example.mapapplication.model.requests.BusinessListRequest
import com.example.mapapplication.model.requests.Destination
import com.example.mapapplication.model.requests.GetBusinessListRequest
import com.example.mapapplication.model.requests.Origin
import com.example.mapapplication.model.responses.BusinessListResponse
import com.example.mapapplication.repositories.MainRepository
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolygonOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import android.location.Location
import android.os.Build
import android.text.Html
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import com.example.mapapplication.R
import com.example.mapapplication.model.childitems.EtaResult
import com.example.mapapplication.model.requests.LatLngData
import com.example.mapapplication.model.requests.RoutesRequest
import com.example.mapapplication.model.requests.Waypoint
import com.example.mapapplication.model.requests.WaypointLocation
import com.example.mapapplication.model.responses.DirectionResponse
import com.example.mapapplication.model.responses.NewRoute
import com.example.mapapplication.service.EtaUpdateService
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.RouteUtils
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.utility.extension.etaMinutes
import com.google.gson.Gson
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.example.mapapplication.repositories.RouteMatrixEta
import com.example.mapapplication.repositories.RoutesFieldMask
import com.google.maps.android.PolyUtil
import java.io.BufferedInputStream
import kotlin.compareTo

class HomeViewModel1(
    private val repository: MainRepository, val context : Context
) : ViewModel() {
    data class HomeUiState(
        val restaurants: List<RecyclerData> = emptyList(),
        val placeholderItems: List<PlaceHolderData> = emptyList(),
        val route: List<LatLng> = emptyList(),
        val currentLocation: LatLng? = null,
        val destination: LatLng? = null,
        val orderDetails: OrderDetails? = null,
        val orderStatus: String? = null,
        val etaText: String = "--",
        val distanceText: String = "--",
        val screenState: ScreenState = ScreenState.PLACEHOLDER,
        val polygonPoints: List<LatLng> = emptyList(),
        val selectedRestaurant: RecyclerData? = null,
        val isOrderActive: Boolean = false,
        val otp: String? = null,
        val zoomLevelPoints: List<LatLng> = emptyList(),
        val traveledRoute: List<LatLng>? = emptyList(),
        val remainingRoute: List<LatLng>? = emptyList(),
        val isRestaurantLoading: Boolean = false,
        val highlightedRestaurantId: String? = null
    )

    enum class ScreenState {
        MAIN_LIST,
        PLACEHOLDER,
        ORDER_DETAILS
    }

    val TAG = "HomeViewModel1"
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    var sourceLocation : LatLng? = null
    var destinationLocation : LatLng? = null
    var rectOptions = PolygonOptions()

    private var restaurantJob: Job? = null
    private var lastFetchTime = 0L
    private val FETCH_INTERVAL = 30_000L // 30 sec
    private var etaJob: Job? = null

    private var lastRouteUpdateTime = 0L
    private val ROUTE_INTERVAL = 30_000L

    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    private var orderStatusJob: Job? = null
    private var routeJob: Job? = null
    private var locationJob: Job? = null

    private var pendingRestaurants: List<RecyclerData> = emptyList()
    private val isProcessingRestaurants = java.util.concurrent.atomic.AtomicBoolean(false)
    private val imageCache =
        mutableMapOf<String, Bitmap>()
    private val visibleRestaurantCache =
        mutableMapOf<String, RecyclerData>()

    private val rejectedRestaurantCache =
        mutableMapOf<String, RecyclerData>()
    private var pendingNewRestaurants =
        emptyList<RecyclerData>()

    private var pendingVisibleRestaurants =
        emptyList<RecyclerData>()

    private val _markerClickEvent =
        MutableSharedFlow<String>()

    val markerClickEvent =
        _markerClickEvent.asSharedFlow()

    private val ETA_UPDATE_INTERVAL = 60000L
    private var lastEtaLocation: LatLng? = null
    private val MIN_DISTANCE_FOR_ETA_UPDATE = 500f // 500 meters

    private var shouldRefreshVisibleRestaurantEta = false

    // ---- Google Routes call budget ----
    /** Re-fetch the route only if this old (traffic may have changed the best path)… */
    private val ROUTE_MAX_AGE_MS = 10 * 60_000L
    /** …or if the user is this far off the cached route. */
    private val OFF_ROUTE_TOLERANCE_METERS = 75.0
    @Volatile private var routeFetchInFlight = false
    @Volatile private var lastRouteFetchTime = 0L
    @Volatile private var routeFetchedForDestination: LatLng? = null

    /** Set false to rely only on the geometric left-side filter (no per-restaurant calls). */
    private val VERIFY_SIDE_WITH_ROUTES_API = true
    private val uTurnVerdictCache = mutableMapOf<String, Boolean>()
    private val sideCheckLimiter = Semaphore(4)

    //private var completionHandled = false
    private val _orderCompletedEvent = MutableSharedFlow<Unit>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val orderCompletedEvent = _orderCompletedEvent.asSharedFlow()

    private val locationFlow =
        repository.locationLiveData.asFlow()
            .shareIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                replay = 1
            )

    init {
        //observeLocation()
        loadPlaceholderData()
        if (SharedPrefManager.getBooleanPreference("SHOW_ORDER_COMPLETED_DIALOG")) {
            viewModelScope.launch {
                _orderCompletedEvent.emit(Unit)
            }
        }
    }

    fun startMapSession() {

        startLocationUpdates()

        observeLocation()

        val state = _uiState.value

        if (
            state.destination != null &&
            !state.isOrderActive
        ) {
            startNavigationTracking()
        }

        if (state.isOrderActive) {
            startOrderStatusPolling(state.orderDetails?.orderId)
        }
    }

    fun stopMapSession() {

        stopLocationUpdates()

        stopObserveLocation()

        stopRouteUpdates()

        stopRestaurantUpdates()

        stopEtaUpdates()

        stopOrderStatusPolling()
    }

    fun startNavigationTracking() {
        startRouteUpdates()
        startRestaurantUpdates()
        /*Commenting for now. if we keep also , need to check delay(1 minute) happends before restaursnts call, so it wont work*/
        //startEtaUpdates()
    }

    private fun observeLocation() {

        if (locationJob != null) return

        locationJob = viewModelScope.launch {

            locationFlow.collect { location ->

                val latLng = LatLng(location.latitude, location.longitude)

                val routeSplit = updateVisibleRoute(
                    latLng,
                    _uiState.value.route
                )

                _uiState.update {
                    it.copy(
                        currentLocation = latLng,
                        traveledRoute = routeSplit.first,
                        remainingRoute = routeSplit.second
                    )
                }

                refreshVisibleRestaurantEtas()
// 🔥 IMPORTANT
// recreate route after app reopen
                if (
                    _uiState.value.isOrderActive &&
                    _uiState.value.route.isEmpty() &&
                    _uiState.value.destination != null
                ) {
                    fetchRoute()
                }
            }
        }
    }

    private fun stopObserveLocation() {
        locationJob?.cancel()
        locationJob = null
    }
    // -------------------------------
    // PLACEHOLDER
    // -------------------------------
    private fun loadPlaceholderData() {
        val items = listOf(
            PlaceHolderData(R.drawable.biryani),
            PlaceHolderData(R.drawable.pizza),
            PlaceHolderData(R.drawable.falooda),
            PlaceHolderData(R.drawable.pizza)
        )

        _uiState.update {
            it.copy(
                placeholderItems = items,
            )
        }
    }

    /**
     * Bumped whenever the destination is chosen or cleared. Route, restaurant and ETA
     * requests remember it when they start and drop their result if it changed meanwhile,
     * so a reply for an old (or cleared) destination never brings restaurants back.
     */
    @Volatile private var destinationVersion = 0

    // DESTINATION SELECTED
    fun onDestinationSelected(destination: LatLng) {
        destinationVersion++

        _uiState.update {
            it.copy(destination = destination)
        }

        // Side-of-road verdicts belong to the old route
        uTurnVerdictCache.clear()
        rejectedRestaurantCache.clear()

        fetchRoute()

        startNavigationTracking()
    }

    /**
     * User erased the whole destination: stop tracking the route, drop the restaurants
     * and route, and go back to the welcome state ("Welcome to rVay!").
     */
    fun onDestinationCleared() {
        val state = _uiState.value
        if (state.isOrderActive) return
        if (state.destination == null && state.restaurants.isEmpty() && !state.isRestaurantLoading) return

        destinationVersion++

        stopRouteUpdates()
        stopRestaurantUpdates()

        // Forget everything that belonged to the old route
        routeFetchedForDestination = null
        lastRouteFetchTime = 0L
        lastFetchTime = 0L
        lastEtaLocation = null
        shouldRefreshVisibleRestaurantEta = false
        pendingRestaurants = emptyList()
        pendingNewRestaurants = emptyList()
        pendingVisibleRestaurants = emptyList()
        visibleRestaurantCache.clear()
        rejectedRestaurantCache.clear()
        uTurnVerdictCache.clear()

        _uiState.update {
            it.copy(
                destination = null,
                restaurants = emptyList(),
                route = emptyList(),
                traveledRoute = emptyList(),
                remainingRoute = emptyList(),
                polygonPoints = emptyList(),
                zoomLevelPoints = emptyList(),
                isRestaurantLoading = false,
                highlightedRestaurantId = null,
                screenState = ScreenState.PLACEHOLDER
            )
        }
    }

    fun startRouteUpdates() {

        if (routeJob != null) return

        routeJob = viewModelScope.launch {

            while (isActive) {

                refreshRouteAndRestaurants()

                delay(ROUTE_INTERVAL)
            }
        }
    }

    fun stopRouteUpdates() {
        routeJob?.cancel()
        routeJob = null
    }

    /*This below method is replaced by new Routes API */
    /*private fun fetchRoute() {

        val state = _uiState.value
        val origin = state.currentLocation ?: return
        val destination = state.destination ?: return

        viewModelScope.launch(Dispatchers.IO) {

            try {
                val response = repository.getDirections2(
                    "https://maps.googleapis.com/maps/api/directions/json",
                    "${origin.latitude},${origin.longitude}",
                    "${destination.latitude},${destination.longitude}"
                )

                if (response.isSuccessful) {

                    // Get DirectionResponse object
                    val directionResponse = response.body()
                        ?: return@launch

                    // Decode route using DirectionResponse
                    val decoded =
                        RouteUtils.decodeRoutePolyline(directionResponse)

                    if (decoded.isEmpty()) {
                        Log.e(TAG, "Decoded route is empty")
                        return@launch
                    }

                    val zoomPoints = findZoomLevelPoints(
                        origin,
                        decoded
                    )

                    val polygon = findPointsWithinRadius(
                        origin,
                        decoded
                    )

                    val routeSplit = updateVisibleRoute(
                        origin,
                        decoded
                    )

                    _uiState.update { current ->
                        current.copy(
                            route = decoded,
                            zoomLevelPoints = zoomPoints,
                            polygonPoints = polygon,
                            traveledRoute = routeSplit.first,
                            remainingRoute = routeSplit.second
                        )
                    }

                    // Fetch restaurants after route is ready
                    fetchRestaurants(origin, destination)
                }

            } catch (e: Exception) {
                Log.e(TAG, "Route fetching failed: ${e.message}")
            }
        }
    }*/

   /* private fun fetchRoute() {
        val state = _uiState.value
        val origin = state.currentLocation ?: return
        val destination = state.destination ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val response = repository.getDirections2(
                "https://maps.googleapis.com/maps/api/directions/json",
                "${origin.latitude},${origin.longitude}",
                "${destination.latitude},${destination.longitude}"
            )

            if (response.isSuccessful) {
                val polyline = response.body()?.routes?.firstOrNull()
                    ?.overviewPolyline?.points

                polyline?.let {
                    //val decoded = decodePolyline(it)
                    val decoded =
                        RouteUtils.decodeRoutePolyline(response.body()!!)

                    val zoomPoints = findZoomLevelPoints(
                        origin,
                        decoded
                    )

                    _uiState.update { current ->
                        current.copy(
                            route = decoded,
                            zoomLevelPoints = zoomPoints
                        )
                    }

                    val polygon = findPointsWithinRadius(origin, decoded)

                    val routeSplit = updateVisibleRoute(
                        origin,
                        decoded
                    )

                    _uiState.update {
                        it.copy(
                            route = decoded,
                            polygonPoints = polygon,
                            traveledRoute = routeSplit.first,
                            remainingRoute = routeSplit.second
                        )
                    }

                    fetchRestaurants(origin, destination)
                }
            }
        }
    }*/

    // RESTAURANTS API
    private fun fetchRestaurants(originLatLng: LatLng, destinationLatLng: LatLng) {

        val origin = Origin(originLatLng.latitude, originLatLng.longitude)
        val destination = Destination(destinationLatLng.latitude, destinationLatLng.longitude)

        val polygonPoints = _uiState.value.polygonPoints
        if (polygonPoints.size < 4) {
            Log.d(TAG, "Polygon not ready")
            return
        }

        val boundariesList = arrayListOf(
            BoundariesItem(polygonPoints[0].latitude, polygonPoints[0].longitude),
            BoundariesItem(polygonPoints[1].latitude, polygonPoints[1].longitude),
            BoundariesItem(polygonPoints[2].latitude, polygonPoints[2].longitude),
            BoundariesItem(polygonPoints[3].latitude, polygonPoints[3].longitude),
            BoundariesItem(polygonPoints[0].latitude, polygonPoints[0].longitude)
        )

        val request = BusinessListRequest(
            GetBusinessListRequest(origin, destination, boundariesList)
        )

        val version = destinationVersion

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.getRestaurants2(request)

                // Destination cleared or changed while this was loading
                if (version != destinationVersion) return@launch

                if (response.isSuccessful) {
                    //val newList = mapToRecyclerData(response.body())

                    val apiRestaurants = mapToRecyclerData(response.body())

// Get decoded route from UI state
                    val routePoints = _uiState.value.route

                    if (routePoints.size < 2) {
                        Log.d(TAG, "Waiting for valid route points")
                        return@launch
                    }

// Filter restaurants physically on LEFT side
                    val leftSide = RouteUtils.filterLeftSideRestaurants(
                        restaurants = apiRestaurants,
                        routePoints = routePoints
                    )

// Drop restaurants the user has already driven past (they'd need a U-turn)
                    val newList = RouteUtils.filterRestaurantsAhead(
                        restaurants = leftSide,
                        routePoints = routePoints,
                        currentLocation = _uiState.value.currentLocation ?: originLatLng
                    )

                    val oldRestaurants = _uiState.value.restaurants

                    val mergedList = newList.map { newRestaurant ->

                        val oldRestaurant = oldRestaurants.find {
                            it.id == newRestaurant.id
                        }

                        newRestaurant.copy(
                            estimatedTime = oldRestaurant?.estimatedTime ?: "ETA",
                            image =
                                oldRestaurant?.image
                                    ?: imageCache[newRestaurant.id],
                            requiresUTurn = oldRestaurant?.requiresUTurn ?: false,
                            etaProcessed = oldRestaurant?.etaProcessed ?: false
                        )
                    }

                    val showLoading =
                        _uiState.value.restaurants.isEmpty()
                   /* if (!isProcessingRestaurants) {
                        pendingRestaurants = mergedList
                    }*/
                    //pendingRestaurants = mergedList
                    val fetchedIds =
                        newList.mapNotNull { it.id }.toSet()
                    val removedVisible = visibleRestaurantCache.keys.removeIf {
                        it !in fetchedIds
                    }
                    // Passed / out-of-area restaurants disappear now, even if no new ETA batch runs
                    if (removedVisible) updateRestaurantUi()

                    rejectedRestaurantCache.keys.removeIf {
                        it !in fetchedIds
                    }
                    if (newList.isEmpty()) {

                        pendingRestaurants = emptyList()

                        _uiState.update {
                            it.copy(
                                restaurants = emptyList(),
                                isRestaurantLoading = false
                            )
                        }

                        return@launch
                    }
                    val visibleForEta = mutableListOf<RecyclerData>()
                    val newRestaurants = mutableListOf<RecyclerData>()
                    val restaurantsForEta = mutableListOf<RecyclerData>()
                    for (restaurant in newList) {

                        val id = restaurant.id ?: continue

                        when {

                            visibleRestaurantCache.containsKey(id) -> {

                                if (shouldRefreshVisibleRestaurantEta) {
                                    restaurantsForEta.add(
                                        visibleRestaurantCache[id]!!
                                    )
                                }
                            }

                            rejectedRestaurantCache.containsKey(id) -> {
                                // Skip.
                            }

                            else -> {
                                // Brand new restaurant.
                                restaurantsForEta.add(restaurant)
                            }
                        }
                    }
                    pendingVisibleRestaurants = visibleForEta
                    pendingNewRestaurants = newRestaurants
                    pendingRestaurants = restaurantsForEta
                    processPendingRestaurants()
                    _uiState.update {
                        it.copy(
                           // restaurants = mergedList,
                            screenState = ScreenState.MAIN_LIST,
                            isRestaurantLoading = showLoading
                        )
                    }

                    //  background image loading
                   // downloadBusinessImages(response.body(), mergedList)
                }

            } catch (e: Exception) {
                Log.e("VM", "Error: ${e.message}")
            }
        }
    }


    // CLICK
    // -------------------------------
    private val _navigation = MutableSharedFlow<RecyclerData>()
    val navigation = _navigation.asSharedFlow()


    private fun mapToRecyclerData(response: BusinessListResponse?): List<RecyclerData> {
        val list = mutableListOf<RecyclerData>()

        response?.businessListResponse?.businessList?.forEach { business ->

            val lat = business?.address?.location?.latitude ?: return@forEach
            val lng = business.address.location.longitude ?: return@forEach

            val latLng = LatLng(lat as Double, lng as Double)

            val distanceResults = FloatArray(1)

            val source = _uiState.value.currentLocation
            if (source != null) {
                Location.distanceBetween(
                    source.latitude,
                    source.longitude,
                    latLng.latitude,
                    latLng.longitude,
                    distanceResults
                )
            }

            list.add(
                RecyclerData(
                    id = business.id,
                    name = business.name.orEmpty(),
                    imageId = business.images?.firstOrNull()?.id,
                    description = "30% OFF",
                    address = business.address.line1.orEmpty(),
                    image = null, // for now skip image (we'll optimize later)
                    locationPoint = latLng,
                    distanceInMeters = distanceResults[0]
                )
            )
        }

        return list
    }

    fun startRestaurantUpdates() {
        if (restaurantJob != null) return

        restaurantJob = viewModelScope.launch {

            locationFlow.collect { location ->

                val current = LatLng(location.latitude, location.longitude)
                val destination = _uiState.value.destination ?: return@collect

                // Shared throttle with the route loop: at most one fetch per FETCH_INTERVAL
                refreshRestaurants(current, destination)
            }
        }
    }

    fun stopRestaurantUpdates() {
        restaurantJob?.cancel()
        restaurantJob = null
    }

    fun stopEtaUpdates() {
        etaJob?.cancel()
        etaJob = null
    }

    private fun processPendingRestaurants() {

        if (pendingRestaurants.isEmpty()) return

        val current =
            _uiState.value.currentLocation ?: return

        // Atomic: called from both IO (fetchRestaurants) and Main, so a plain check-then-set
        // could start two matrix batches for the same restaurants.
        if (!isProcessingRestaurants.compareAndSet(false, true)) return

        val version = destinationVersion

        viewModelScope.launch {

            try {
                val candidates = pendingRestaurants
                    .filter { it.id != null }
                    .distinctBy { it.id }

                pendingRestaurants = emptyList()

                // On a 500 m refresh, drop restaurants the user has passed since the last fetch
                // (the old code found these via the per-restaurant U-turn re-check).
                val restaurants = RouteUtils.filterRestaurantsAhead(
                    candidates,
                    _uiState.value.route,
                    current
                )
                val passedIds = candidates.mapNotNull { it.id } - restaurants.mapNotNull { it.id }.toSet()
                passedIds.forEach { visibleRestaurantCache.remove(it) }

                lastEtaLocation = current

                // ONE batched Route Matrix request gives every ETA, and in parallel we run the
                // side-of-road check only for restaurants we haven't checked yet.
                val (etas, uTurnVerdicts) = coroutineScope {
                    val etaDeferred = async {
                        RouteMatrixEta.computeEtas(
                            repository,
                            current,
                            restaurants.map { it.id!! to it.locationPoint }
                        )
                    }
                    val uTurnDeferred = async { resolveUTurnVerdicts(current, restaurants) }
                    etaDeferred.await() to uTurnDeferred.await()
                }

                // Destination cleared or changed while the ETAs were loading
                if (version != destinationVersion) return@launch

                restaurants.forEach { restaurant ->
                    val eta = etas[restaurant.id]
                    processRestaurant(
                        restaurant.copy(
                            estimatedTime = eta?.durationSeconds?.div(60)?.let { "$it min" }
                                ?: restaurant.estimatedTime,
                            distanceInMeters = eta?.distanceMeters?.toFloat()
                                ?: restaurant.distanceInMeters,
                            requiresUTurn = uTurnVerdicts[restaurant.id]
                                ?: restaurant.requiresUTurn,
                            etaProcessed = true
                        )
                    )
                }

                // One UI emission for the whole batch
                updateRestaurantUi()
            } finally {
                isProcessingRestaurants.set(false)
                shouldRefreshVisibleRestaurantEta = false
            }

            // Restaurants that arrived while this batch was running
            if (pendingRestaurants.isNotEmpty()) processPendingRestaurants()
        }
    }

    /**
     * Whether reaching each restaurant needs a U-turn ("Destination will be on the right").
     * The answer depends on which side of the road the restaurant is on, which doesn't change
     * as the user drives along the same route, so each restaurant is checked once per
     * destination and cached. Refreshes reuse the cache and make no extra calls.
     */
    private suspend fun resolveUTurnVerdicts(
        origin: LatLng,
        restaurants: List<RecyclerData>
    ): Map<String, Boolean> {

        if (!VERIFY_SIDE_WITH_ROUTES_API) return emptyMap()

        val unchecked = restaurants.filter { it.id !in uTurnVerdictCache }

        coroutineScope {
            unchecked.map { restaurant ->
                async {
                    sideCheckLimiter.withPermit {
                        restaurant.id!! to checkRequiresUTurn(origin, restaurant.locationPoint)
                    }
                }
            }.awaitAll()
        }.forEach { (id, verdict) ->
            if (verdict != null) uTurnVerdictCache[id] = verdict
        }

        return restaurants.mapNotNull { r ->
            uTurnVerdictCache[r.id]?.let { r.id!! to it }
        }.toMap()
    }

    private fun refreshVisibleRestaurantEtas() {

        val current =
            _uiState.value.currentLocation ?: return

        if (lastEtaLocation != null) {

            val result = FloatArray(1)

            Location.distanceBetween(
                lastEtaLocation!!.latitude,
                lastEtaLocation!!.longitude,
                current.latitude,
                current.longitude,
                result
            )

            if (result[0] < MIN_DISTANCE_FOR_ETA_UPDATE) {
                return
            }
        }

        lastEtaLocation = current

        shouldRefreshVisibleRestaurantEta = true

        pendingRestaurants =
            visibleRestaurantCache.values.toList()

        processPendingRestaurants()
    }


    private suspend fun processRestaurant(
        restaurant: RecyclerData
    ) {

        val id = restaurant.id ?: return

        if (restaurant.requiresUTurn) {

            rejectedRestaurantCache[id] = restaurant
            return
        }

        rejectedRestaurantCache.remove(id)

        val oldRestaurant =
            visibleRestaurantCache[id]

        val finalRestaurant =
            restaurant.copy(
                image = oldRestaurant?.image ?: imageCache[id]
            )

        visibleRestaurantCache[id] = finalRestaurant

        if (finalRestaurant.image == null) {

            viewModelScope.launch {

                downloadImagesForVisibleRestaurants(
                    listOf(finalRestaurant)
                )
            }
        }
    }

    /*This below method is replaced by new Routes API */
    /*suspend fun getEtaOnly(
        origin: LatLng,
        destination: LatLng
    ): EtaResult = withContext(Dispatchers.IO) {
        try {
            val response = repository.getDirections2(
                "https://maps.googleapis.com/maps/api/directions/json",
                "${origin.latitude},${origin.longitude}",
                "${destination.latitude},${destination.longitude}"
            )
            if (response.isSuccessful) {

                val duration =
                    response.body()?.routes
                        ?.firstOrNull()
                        ?.legs
                        ?.firstOrNull()
                        ?.duration
                        ?.value

                val requiresUTurn =
                    requiresUTurn(response.body())
                val leg = response.body()
                    ?.routes
                    ?.firstOrNull()
                    ?.legs
                    ?.firstOrNull()

                EtaResult(
                    durationSeconds = leg?.duration?.value,
                    distanceMeters = leg?.distance?.value,
                    requiresUTurn = requiresUTurn
                )

            } else {

                EtaResult(
                    durationSeconds = null,
                    distanceMeters = null,
                    requiresUTurn = false
                )
            }
        } catch (e: Exception) {

            EtaResult(
                durationSeconds = null,
                distanceMeters = null,
                requiresUTurn = false
            )
        }
    }*/

    private fun findPointsWithinRadius(
        currentLocation: LatLng,
        polylinePoints: List<LatLng>
    ): List<LatLng> {

        val pointsWithinRadius = mutableListOf<LatLng>()

        for (point in polylinePoints) {
            val distance = calculateDistance(
                currentLocation.latitude,
                currentLocation.longitude,
                point.latitude,
                point.longitude
            )

            if (distance > 30.0) {
                pointsWithinRadius.add(point)
            }
        }

        return if (pointsWithinRadius.isNotEmpty()) {
            createRectangle(pointsWithinRadius.first())
        } else emptyList()
    }

    private fun createRectangle(center: LatLng): List<LatLng> {
        return listOf(
            LatLng(center.latitude + 0.2, center.longitude),
            LatLng(center.latitude, center.longitude + 0.2),
            LatLng(center.latitude - 0.2, center.longitude),
            LatLng(center.latitude, center.longitude - 0.2)
        )
    }

    fun calculateDistance(startLatitude: Double,startLongitude: Double, endLatitude: Double, endLongitude: Double): Double {
        val earthRadius = 6371.0 // Radius of the Earth in km
        val lat1 = Math.toRadians(startLatitude)
        val lon1 = Math.toRadians(startLongitude)
        val lat2 = Math.toRadians(endLatitude)
        val lon2 = Math.toRadians(endLongitude)

        val dlat = lat2 - lat1
        val dlon = lon2 - lon1

        val a =
            sin(dlat / 2) * sin(dlat / 2) + cos(lat1) * cos(
                lat2
            ) * sin(dlon / 2) * sin(dlon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c // Returns distance in kilometers
    }

    private fun decodePolyline(encoded: String): List<LatLng> {
        val poly = ArrayList<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0
        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += dlat
            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += dlng
            val latLng = LatLng((lat.toDouble() / 1E5),(lng.toDouble() / 1E5))
            poly.add(latLng)
        }
        return poly
    }

    fun startLocationUpdates(){
        viewModelScope.launch {
            repository.startLocationUpdates()
        }
    }
    fun stopLocationUpdates() {
        viewModelScope.launch {
            repository.stopLocationUpdates()
        }
    }

    fun restoreActiveOrderIfAny() {

        val orderDetails: OrderDetails? =
            SharedPrefManager.getObjectPreference(Constants.SELECTED_RESTAURANT_ORDER_DETAILS)

        val selectedRestaurant: RecyclerData? =
            SharedPrefManager.getObjectPreference(Constants.SELECTED_RESTAURANT)

        if (orderDetails == null) return

        // 🔥 Stop normal updates
        stopRestaurantUpdates()
        stopEtaUpdates()

        val otp = SharedPrefManager.getStringPreference(Constants.OTP_CODE)

        _uiState.update {
            it.copy(
                screenState = ScreenState.ORDER_DETAILS,
                selectedRestaurant = selectedRestaurant,
                orderDetails = orderDetails,
                otp = otp,
                isOrderActive = true
            )
        }

        orderDetails.locationPoint?.let { destination ->

            _uiState.update {
                it.copy(destination = destination)
            }

            fetchRoute()
        }

        // 🔥 Start polling
        startOrderStatusPolling(orderDetails.orderId)

        // 🔥 Start background service
        startEtaService(selectedRestaurant, orderDetails.orderId)
    }

    fun startEtaService(selectedRestaurant: RecyclerData?, orderId: String?) {

        val intent = Intent(context, EtaUpdateService::class.java).apply {
            putExtra("ORDER_ID", orderId)
            putExtra("SELECTED_RESTAURANT", Gson().toJson(selectedRestaurant))
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopEtaService() {
        context.stopService(Intent(context, EtaUpdateService::class.java))
    }

    private suspend fun fetchOrderStatus(orderID: String?) {
        try {
            val response = repository.fetchOrderStatus(orderID)

            if (response.isSuccessful) {

                val status = response.body()?.orderStatusResponse?.status ?: ""

                _uiState.update {
                    it.copy(orderStatus = status)
                }

                if (status.equals("Completed", true) /*&& !completionHandled*/) {
                    //completionHandled = true
                    stopOrderStatusPolling()
                    stopEtaService()

                    resetAfterOrderComplete()
                    // remember dialog should be shown
                    SharedPrefManager.setBooleanPreference("SHOW_ORDER_COMPLETED_DIALOG", true)
                    _orderCompletedEvent.emit(Unit)
                }
            }

        } catch (e: Exception) {
            Log.e("OrderStatus", "Failed: ${e.message}")
        }
    }

    fun startOrderStatusPolling(orderID: String?) {
        if (orderID == null) return
        if (orderStatusJob?.isActive == true) return // ✅ prevent duplicate jobs

        orderStatusJob = viewModelScope.launch {

            while (isActive) {
                try {
                    fetchOrderStatus(orderID)
                } catch (e: Exception) {
                    Log.e("OrderPolling", "Error: ${e.message}")
                }

                delay(10_000)
            }
        }
    }

    fun stopOrderStatusPolling() {
        orderStatusJob?.cancel()
        orderStatusJob = null
    }

    fun resetAfterOrderComplete() {
        //completionHandled = false
        SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT_ORDER_DETAILS, null)
        SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT, null)

        _uiState.update {
            it.copy(
                isOrderActive = false,
                orderDetails = null,
                selectedRestaurant = null,
                restaurants = emptyList(),
                destination = null,
                route = emptyList(),
                etaText = "--",
                distanceText = "--"
            )
        }
    }

    fun onOrderCompletedDialogDismissed() {
        SharedPrefManager.setBooleanPreference(
            "SHOW_ORDER_COMPLETED_DIALOG",
            false
        )
    }
    fun updateEtaDistance(
        eta: String,
        distance: String
    ) {
        _uiState.update {
            it.copy(
                etaText = eta,
                distanceText = distance
            )
        }
    }

    fun findZoomLevelPoints(
        currentLocation: LatLng?,
        polylinePoints: List<LatLng>
    ): List<LatLng> {

        val zoomLevelPoints = mutableListOf<LatLng>()

        if (currentLocation != null) {

            for (point in polylinePoints) {

                val distance = calculateDistance(
                    currentLocation.latitude,
                    currentLocation.longitude,
                    point.latitude,
                    point.longitude
                )

                // Show next 50 KM
                if (distance < 50.0) {
                    zoomLevelPoints.add(point)
                }
            }
        }

        return zoomLevelPoints
    }

    fun updateVisibleRoute(
        currentLocation: LatLng,
        fullRoute: List<LatLng>
    ): Pair<List<LatLng>, List<LatLng>> {

        if (fullRoute.isEmpty()) {
            return Pair(emptyList(), emptyList())
        }

        var nearestIndex = 0
        var minDistance = Double.MAX_VALUE

        fullRoute.forEachIndexed { index, point ->

            val distance = calculateDistance(
                currentLocation.latitude,
                currentLocation.longitude,
                point.latitude,
                point.longitude
            )

            if (distance < minDistance) {
                minDistance = distance
                nearestIndex = index
            }
        }

        val traveled = fullRoute.take(nearestIndex)

        val remaining = fullRoute.drop(nearestIndex)

        return Pair(traveled, remaining)
    }

    /*This below method is replaced by new Routes API */
    /*private fun requiresUTurn(
        response: DirectionResponse?
    ): Boolean {

        val lastStep = response
            ?.routes
            ?.firstOrNull()
            ?.legs
            ?.firstOrNull()
            ?.steps
            ?.lastOrNull()

        val instruction = Html.fromHtml(
            lastStep?.htmlInstructions ?: "",
            Html.FROM_HTML_MODE_LEGACY
        ).toString()

        return instruction.contains(
            "Destination will be on the right",
            ignoreCase = true
        )
    }*/

    private fun downloadImagesForVisibleRestaurants(
        restaurants: List<RecyclerData>
    ) {
        viewModelScope.launch(Dispatchers.IO) {

            restaurants.forEach { restaurant ->

                val businessId = restaurant.id ?: return@forEach
                // already downloaded
                if (
                    restaurant.image != null ||
                    imageCache.containsKey(businessId)
                ) {
                    return@forEach
                }

                val imageId = restaurant.imageId ?: return@forEach

                try {

                    val response =
                        repository.getBusinessImage(
                            businessId,
                            imageId
                        )

                    if (response.isSuccessful) {

                        val bitmap =
                            BitmapFactory.decodeStream(
                                BufferedInputStream(
                                    response.body()?.byteStream()
                                )
                            )
                        imageCache[businessId] = bitmap
                        _uiState.update { state ->

                            val updated =
                                state.restaurants.map {

                                    if (it.id == businessId) {
                                        it.copy(image = bitmap)
                                    } else {
                                        it
                                    }
                                }

                            state.copy(
                                restaurants = updated
                            )
                        }
                    }

                } catch (_: Exception) {
                }
            }
        }
    }


    fun onRestaurantMarkerClicked(id: String) {
        Log.d("MARKER", "ViewModel received $id")

        /*_uiState.update {
            it.copy(highlightedRestaurantId = id)
        }*/
        viewModelScope.launch {
            _markerClickEvent.emit(id)
        }
    }

    private fun updateRestaurantUi() {

        _uiState.update {

            it.copy(

                restaurants =
                    visibleRestaurantCache.values
                        .sortedBy { restaurant ->
                            restaurant.etaMinutes()
                        },

                isRestaurantLoading = false
            )
        }
    }






    private fun createRoutesRequest(
        origin: LatLng,
        destination: LatLng
    ): RoutesRequest {

        return RoutesRequest(
            origin = Waypoint(
                location = WaypointLocation(
                    latLng = LatLngData(
                        latitude = origin.latitude,
                        longitude = origin.longitude
                    )
                )
            ),
            destination = Waypoint(
                location = WaypointLocation(
                    latLng = LatLngData(
                        latitude = destination.latitude,
                        longitude = destination.longitude
                    )
                )
            ),
            travelMode = "DRIVE",
            routingPreference = "TRAFFIC_AWARE",
            polylineQuality = "OVERVIEW"
        )
    }


    private fun fetchRoute() {

        val state = _uiState.value

        val origin = state.currentLocation ?: return
        val destination = state.destination ?: return

        // Don't fire a second identical request while one is running
        if (routeFetchInFlight) return
        routeFetchInFlight = true

        val version = destinationVersion

        viewModelScope.launch(Dispatchers.IO) {

            try {

                val request = createRoutesRequest(
                    origin,
                    destination
                )

                val response = repository.getNewDirections(
                    request,
                    RoutesFieldMask.ROUTE_POLYLINE
                )

                // Destination cleared or changed while this was loading
                if (version != destinationVersion) return@launch

                if (response.isSuccessful) {

                    val route = response.body()
                        ?.routes
                        ?.firstOrNull()

                    if (route == null) {
                        Log.e(TAG, "No routes returned")
                        return@launch
                    }

                    // Get encoded polyline
                    val encodedPolyline =
                        route.polyline?.encodedPolyline

                    if (encodedPolyline.isNullOrEmpty()) {
                        Log.e(TAG, "Encoded polyline is empty")
                        return@launch
                    }

                    // Decode polyline
                    val decoded = decodePolyline(encodedPolyline)

                    if (decoded.isEmpty()) {
                        Log.e(TAG, "Decoded route is empty")
                        return@launch
                    }

                    lastRouteFetchTime = System.currentTimeMillis()
                    routeFetchedForDestination = destination

                    _uiState.update { it.copy(route = decoded) }
                    updateRouteWindow(origin, decoded)

                    // New route geometry: always refresh restaurants
                    refreshRestaurants(origin, destination, force = true)

                    Log.d(
                        TAG,
                        "Routes API success. Points: ${decoded.size}"
                    )

                } else {

                    Log.e(
                        TAG,
                        "Routes API Error: ${response.code()} - " +
                                response.errorBody()?.string()
                    )
                }

            } catch (e: Exception) {

                Log.e(TAG, "Route fetching failed", e)
            } finally {
                routeFetchInFlight = false
            }
        }
    }

    /**
     * Called every [ROUTE_INTERVAL]. Calls Google only when the cached route is unusable
     * (missing, for another destination, user went off it, or older than [ROUTE_MAX_AGE_MS]).
     * Otherwise it moves the restaurant search window along the cached route locally.
     */
    private fun refreshRouteAndRestaurants() {

        val state = _uiState.value
        val origin = state.currentLocation ?: return
        val destination = state.destination ?: return
        val route = state.route

        val needsNewRoute =
            route.size < 2 ||
                    routeFetchedForDestination != destination ||
                    System.currentTimeMillis() - lastRouteFetchTime > ROUTE_MAX_AGE_MS ||
                    !PolyUtil.isLocationOnPath(origin, route, true, OFF_ROUTE_TOLERANCE_METERS)

        if (needsNewRoute) {
            fetchRoute() // also refreshes restaurants when it lands
        } else {
            updateRouteWindow(origin, route)
            refreshRestaurants(origin, destination)
        }
    }

    /** Recomputes zoom points, search polygon and traveled/remaining split from the cached route. */
    private fun updateRouteWindow(origin: LatLng, route: List<LatLng>) {

        val routeSplit = updateVisibleRoute(origin, route)

        // Use only the part of the route still AHEAD of the user. The cached route starts
        // where it was fetched, so the full route would center the search box behind the user.
        val ahead = routeSplit.second.ifEmpty { route }
        val zoomPoints = findZoomLevelPoints(origin, ahead)
        val polygon = findPointsWithinRadius(origin, ahead)

        _uiState.update { current ->
            current.copy(
                zoomLevelPoints = zoomPoints,
                polygonPoints = polygon,
                traveledRoute = routeSplit.first,
                remainingRoute = routeSplit.second
            )
        }
    }

    /**
     * Single entry point for the backend restaurant list, so the route loop and the
     * location-driven loop don't both fetch within the same [FETCH_INTERVAL].
     */
    private fun refreshRestaurants(
        origin: LatLng,
        destination: LatLng,
        force: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        if (!force && now - lastFetchTime < FETCH_INTERVAL) return
        lastFetchTime = now
        fetchRestaurants(origin, destination)
    }


    /**
     * Side-of-road check for one restaurant. Asks only for step instructions and uses
     * TRAFFIC_UNAWARE: traffic doesn't change which side the restaurant is on, and the
     * request is cheaper and faster. ETAs come from the batched matrix instead.
     *
     * @return null when the call fails, so the result isn't cached and is retried next time.
     */
    private suspend fun checkRequiresUTurn(
        origin: LatLng,
        destination: LatLng
    ): Boolean? = withContext(Dispatchers.IO) {

        try {
            val request = createRoutesRequest(origin, destination)
                .copy(routingPreference = "TRAFFIC_UNAWARE")

            val response = repository.getNewDirections(
                request,
                RoutesFieldMask.STEP_INSTRUCTIONS
            )

            if (response.isSuccessful) {
                requiresUTurn(response.body()?.routes?.firstOrNull())
            } else {
                Log.e(
                    TAG,
                    "Side check error: ${response.code()} - " + response.errorBody()?.string()
                )
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Side check failed", e)
            null
        }
    }


    private fun requiresUTurn(
        route: NewRoute?
    ): Boolean {

        val lastStep = route
            ?.legs
            ?.firstOrNull()
            ?.steps
            ?.lastOrNull()

        val instruction =
            lastStep?.navigationInstruction?.instructions ?: ""

        return instruction.contains(
            "Destination will be on the right",
            ignoreCase = true
        )
    }

}