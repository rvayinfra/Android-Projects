package com.example.mapapplication.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.bumptech.glide.load.Transformation
import com.example.mapapplication.R
import com.example.mapapplication.RVApplication
import com.example.mapapplication.adapters.PlaceHolderViewAdapter
import com.example.mapapplication.adapters.RecyclerViewAdapter
import com.example.mapapplication.model.childitems.PlaceHolderData
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.model.data.OrderDetails
import com.example.mapapplication.model.errorBody.RestaurantErrorBody
import com.example.mapapplication.model.requests.BoundariesItem
import com.example.mapapplication.model.requests.BusinessListRequest
import com.example.mapapplication.model.requests.Destination
import com.example.mapapplication.model.requests.GetBusinessListRequest
import com.example.mapapplication.model.requests.LoginRequest
import com.example.mapapplication.model.requests.LoginTokenRequest
import com.example.mapapplication.model.requests.Origin
import com.example.mapapplication.model.responses.BusinessListItem
import com.example.mapapplication.model.responses.BusinessListResponse
import com.example.mapapplication.model.responses.DirectionResponse
import com.example.mapapplication.model.responses.LoginTokenResponse
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.Constants.Companion.ACCESS_TOKEN
import com.example.mapapplication.utility.SharedPrefManager
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolygonOptions
import com.google.gson.Gson
import com.google.maps.android.SphericalUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.BufferedInputStream
import java.util.Collections
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt


class HomeViewModel(val mainRepository: MainRepository, val context : Context) : ViewModel() {

    companion object {
        const val MAIN_LIST = 0
        const val PLACEHOLDER = 1
        const val ORDER_DETAILS = 2
    }

    var businessListResponse= MutableLiveData<BusinessListResponse?>()
    val response : LiveData<BusinessListResponse?> = businessListResponse
    val _route = MutableLiveData<List<LatLng>>() // or PolylineOptions
    val route: LiveData<List<LatLng>> = _route
    val pointsWithinRadius: MutableList<LatLng> = ArrayList()
    var zoomLevelPoints : MutableList<LatLng> = ArrayList()
    var rectOptions = PolygonOptions()
    lateinit var recyclerViewAdapter : RecyclerViewAdapter
    lateinit var placeHolderViewAdapter: PlaceHolderViewAdapter
    val _recyclerItems = MutableLiveData<ArrayList<RecyclerData>>(arrayListOf())
    val recyclerItems: LiveData<ArrayList<RecyclerData>> get() = _recyclerItems
    val _placeHolderDataItems = MutableLiveData<ArrayList<PlaceHolderData>>()
    val placeHolderDataItems : LiveData<ArrayList<PlaceHolderData>> get() = _placeHolderDataItems

    var nearestLocationRecyclerData : RecyclerData? = null

    lateinit var tokenResponse : MutableLiveData<LoginTokenResponse>
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    val locationLiveData: LiveData<Location> = mainRepository.locationLiveData

    private val _currentLatLng = MutableLiveData<LatLng>()
    val currentLatLng: LiveData<LatLng> = _currentLatLng


    val selectedRestaurant = MutableLiveData<RecyclerData>()

    private val _orderDetails = MutableLiveData<OrderDetails?>()
    val orderDetails: LiveData<OrderDetails?> = _orderDetails


    private val _flipperIndex = MediatorLiveData<Int>()
    val flipperIndex: LiveData<Int> = _flipperIndex

    private var routeJob: Job? = null
    private var etaJob : Job? = null
    var sourceLocation : LatLng? = null
    var destinationLocation : LatLng? = null

    private var onBusinessRemoved: ((String) -> Unit)? = null
    var selectedRestaurantId: String? = null

    val otpDisplayValue = MutableLiveData<String>()

    private val _orderStatusText = MutableLiveData<String>()
    val orderStatusText: LiveData<String> = _orderStatusText
    private var orderStatusJob: Job? = null

    private val _stopEtaServiceEvent = MutableLiveData<Boolean>()
    val stopEtaServiceEvent: LiveData<Boolean> = _stopEtaServiceEvent

    private val _orderCompletedEvent = MutableLiveData<Boolean>()
    val orderCompletedEvent: LiveData<Boolean> = _orderCompletedEvent

    private var lastRouteLatLng: LatLng? = null
    private var lastRouteTime = 0L

    private val ROUTE_DISTANCE_THRESHOLD = 30f      // meters
    private val ROUTE_TIME_THRESHOLD = 30_000L
    private var destinationLatLng: LatLng? = null

    private var lastEtaTime = 0L

    private val ETA_INTERVAL = 10_000L // 10 seconds

    val etaText = MutableLiveData<String>("--")
    val distanceText = MutableLiveData<String>("--")

    private val TAG = "HomeViewModel"
    init {
        _flipperIndex.addSource(_recyclerItems) {
            updateFlipperIndex()
        }
        _flipperIndex.addSource(_orderDetails) {
            updateFlipperIndex()
        }
        _flipperIndex.addSource(_orderStatusText) {
            updateFlipperIndex()
        }
    }

    fun setOnBusinessRemovedCallback(callback: (String) -> Unit) {
        onBusinessRemoved = callback
    }

    private fun updateFlipperIndex() {

        val status = _orderStatusText.value
        val isOrderCompleted =
            status.equals("Completed", ignoreCase = true)

        val hasActiveOrder =
            _orderDetails.value != null && !isOrderCompleted

        val hasMainListItems =
            !_recyclerItems.value.isNullOrEmpty()

        _flipperIndex.value = when {
            isOrderCompleted -> PLACEHOLDER

            hasActiveOrder -> ORDER_DETAILS

            hasMainListItems -> MAIN_LIST

            else -> PLACEHOLDER
        }
    }

    fun setOrderDetails(details: OrderDetails?) {
        _orderDetails.value = details
        _recyclerItems.value = arrayListOf()
    }
    fun onHeartClick(item: RecyclerData) {
        item.isFavorite = !item.isFavorite
        Log.d("Post Recycler", "Post rec heart")
        _recyclerItems.value = _recyclerItems.value
        Log.d("Heart ", "Clicked "+item.isFavorite + " "+ _recyclerItems.value)
    }

    fun clearPreferences(view: View) {
        /*it was kept just for testing purpose*/

       // SharedPrefManager.clearAllPreferences()
    }
    init {
        recyclerViewAdapter = RecyclerViewAdapter(this)
        placeHolderViewAdapter = PlaceHolderViewAdapter(this)
    }
    fun startLocationUpdates(){
        coroutineScope.launch(Dispatchers.Main) {
            mainRepository.startLocationUpdates()
        }
    }
    fun stopLocationUpdates() {
        coroutineScope.launch(Dispatchers.IO) {
            mainRepository.stopLocationUpdates()
        }
    }

    fun updateCurrentLocation(location: Location) {
        _currentLatLng.value = LatLng(location.latitude, location.longitude)
    }

    fun setDestination(destination: LatLng) {
        destinationLatLng = destination
        startOptimizedRouteUpdates()
    }

    fun onRestaurantClicked(recyclerData: RecyclerData){
        selectedRestaurant.value = recyclerData
    }

    fun loadPlaceHolderData(){
      /*  val staticItem = arrayListOf(
            PlaceHolderData(ResourcesCompat.getDrawable(context.resources,R.drawable.biryani, context.theme)),
                PlaceHolderData(ResourcesCompat.getDrawable(context.resources,R.drawable.pizza, context.theme)),
                    PlaceHolderData(ResourcesCompat.getDrawable(context.resources,R.drawable.falooda, context.theme)),
                        PlaceHolderData(ResourcesCompat.getDrawable(context.resources,R.drawable.pizza, context.theme))
        )
        _placeHolderDataItems.value = staticItem*/
    }


    suspend fun getEtaOnly(
        origin: LatLng,
        destination: LatLng
    ): Int? = withContext(Dispatchers.IO) {
        try {
            val response = mainRepository.getDirections2(
                "https://maps.googleapis.com/maps/api/directions/json",
                "${origin.latitude},${origin.longitude}",
                "${destination.latitude},${destination.longitude}"
            )

            if (response.isSuccessful) {
                Log.d(TAG, "startETAUpdates success")
                response.body()?.routes
                    ?.firstOrNull()
                    ?.legs
                    ?.firstOrNull()
                    ?.duration?.value
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getEtaToRestaurants(
        currentLocation: LatLng,
        restaurants: List<RecyclerData>
    ) = coroutineScope {
        val updatedItems = restaurants.map { restaurant ->
            async {
                val etaInSeconds = getEtaOnly(
                    currentLocation,
                    restaurant.locationPoint
                )

                val etaInMinutes = etaInSeconds?.div(60)
                val newEta = etaInMinutes?.let { "$it min" }

                if (newEta != null && restaurant.estimatedTime != newEta) {
                    restaurant.copy(estimatedTime = newEta)
                } else restaurant
            }
        }.awaitAll()

        val mergedList = listItems.map { existing ->
            updatedItems.find { it?.id == existing.id } ?: existing
        }

        if (mergedList != listItems) {
            listItems.clear()
            listItems.addAll(mergedList)
            _recyclerItems.postValue(ArrayList(mergedList))
        }
    }

    fun startEtaUpdates(restaurants: List<RecyclerData>) {
        if (etaJob != null) return
        Log.d(TAG, "startETAUpdates called")
        etaJob = viewModelScope.launch {

            currentLatLng.asFlow().collect { current ->

                if (restaurants.isEmpty()) return@collect

                val now = System.currentTimeMillis()
                if (now - lastEtaTime < ETA_INTERVAL) return@collect

                lastEtaTime = now
                getEtaToRestaurants(current, restaurants)
            }
        }
    }

    fun stopEtaUpdates() {
        Log.d(TAG, "startETAUpdates stopped")
        etaJob?.cancel()
        etaJob = null
        lastEtaTime = 0L
    }

    private fun startOptimizedRouteUpdates() {
        routeJob?.cancel()
        Log.d(TAG, "startRouteUpdates called")
        routeJob = viewModelScope.launch {

            currentLatLng.asFlow().collect { current ->

                val destination = destinationLatLng ?: return@collect
                val now = System.currentTimeMillis()

                val shouldReRoute = lastRouteLatLng?.let { last ->
                    val results = FloatArray(1)
                    Location.distanceBetween(
                        last.latitude, last.longitude,
                        current.latitude, current.longitude,
                        results
                    )
                    results[0] > ROUTE_DISTANCE_THRESHOLD
                } ?: true

                val timeExceeded = now - lastRouteTime > ROUTE_TIME_THRESHOLD

                if (shouldReRoute || timeExceeded) {
                    lastRouteLatLng = current
                    lastRouteTime = now

                    getRoute2(
                        origin = current,
                        destination = destination
                    )
                }
            }
        }
    }

    fun stopRouteUpdates() {
        Log.d(TAG, "startRouteUpdates stopped")
        routeJob?.cancel()
        routeJob = null
        lastRouteLatLng = null
    }

    fun getRoute2(origin: LatLng, destination: LatLng) {
        val originStr = "${origin.latitude},${origin.longitude}"
        val destinationStr = "${destination.latitude},${destination.longitude}"
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = mainRepository.getDirections2(
                    "https://maps.googleapis.com/maps/api/directions/json",
                    originStr,
                    destinationStr
                )
                if (response.isSuccessful) {
                    Log.d(TAG, "GetRoute API Success")
                    val body = response.body()
                    val route = body?.routes?.firstOrNull()
                    val polyline = route?.overviewPolyline?.points

                    polyline?.let {
                        val decodedPolyline = decodePolyline(it)
                        _route.postValue(decodedPolyline) // ⚠️ Only one place should ever update _route!
                    }
                }
            } catch (e: Exception) {
                Log.e("Route", "Failed to get route: ${e.message}")
            }
        }
    }
    fun getAdapter():  RecyclerViewAdapter{
        return recyclerViewAdapter
    }

    fun setAdapterData(data: ArrayList<RecyclerData>) {
        Log.d("Post Recycler", "Befoere SetAdapter "+data)
        val sorted = data.sortedBy { it.estimatedTime }
        recyclerViewAdapter.selectedItemId = selectedRestaurantId
        recyclerViewAdapter.submitList(sorted)
        Log.d("Post Recycler", "After SetAdapter "+sorted)
        /*recyclerViewAdapter.setDataList(ArrayList(sorted), selectedRestaurantId)
        notifyAdapter()*/
    }
    fun notifyAdapter(){
        recyclerViewAdapter.notifyDataSetChanged()
    }

    fun getPlaceHolderAdapter() : PlaceHolderViewAdapter{
        return placeHolderViewAdapter
    }
    fun setPlaceHolderAdapterData(placeHolderData: ArrayList<PlaceHolderData>){
        placeHolderViewAdapter.setPlaceHolderDataList(placeHolderData)
        notifyPlaceHolderAdapter()
    }
    fun notifyPlaceHolderAdapter(){
        placeHolderViewAdapter.notifyDataSetChanged()
    }
    val listItems = ArrayList<RecyclerData>()
    val imageResponses = mutableListOf<Bitmap>()

    private val processedBusinessIds = Collections.synchronizedSet(mutableSetOf<String>())


    private fun downloadBusinessImage(businessListResponse: BusinessListResponse?) {
        val newBusinessList = businessListResponse?.businessListResponse?.businessList ?: return

        val newBusinessMap = newBusinessList.mapNotNull { it?.id to it }.toMap()
        val existingIds = listItems.mapNotNull { it.id }.toSet()
        val newIds = newBusinessMap.keys

        val itemsToRemove = existingIds - newIds      // IDs that disappeared
        val itemsToAdd = newIds - existingIds          // New IDs that appeared

        // 1️⃣ Remove missing businesses
        if (itemsToRemove.isNotEmpty()) {
            synchronized(listItems) {
                listItems.removeAll { item ->
                    val shouldRemove = item.id in itemsToRemove
                    if (shouldRemove) {
                        item.id?.let { onBusinessRemoved?.invoke(it) } // ✅ invoke callback
                    }
                    shouldRemove
                }
            }
        }

        // 2️⃣ Add new businesses (and download images)
        if (itemsToAdd.isEmpty()) {
            // No changes needed
            return
        }

        val newItems = Collections.synchronizedList(mutableListOf<RecyclerData>())

        val jobs = itemsToAdd.mapNotNull { id ->
            val business = newBusinessMap[id] ?: return@mapNotNull null
            val imageId = business.images?.getOrNull(0)?.id ?: return@mapNotNull null

            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val response = mainRepository.getBusinessImage(id, imageId)
                    if (response.isSuccessful) {
                        val bufferedInput = BufferedInputStream(response.body()?.byteStream())
                        val bitmap = BitmapFactory.decodeStream(bufferedInput)
                        Log.d("Process result ","process "+business.id)
                        val item = buildRecyclerData(business, bitmap)
                        newItems.add(item)
                    }
                } catch (e: Exception) {
                    Log.e("ImageDownload", "Failed for $id: ${e.message}")
                }
            }
        }

        // 3️⃣ After all images are downloaded, update the list and post
        viewModelScope.launch {
            jobs.joinAll()

            if (newItems.isNotEmpty() || itemsToRemove.isNotEmpty()) {
                synchronized(listItems) {
                    listItems.addAll(newItems)

                    // Optional: sort listItems here if needed
                    val updatedList = ArrayList(listItems)
                    Log.d("Post Recycler", "downloadBusinessImage() "+updatedList)
                    _recyclerItems.postValue(updatedList)
                }
            }
        }
    }

    private fun buildRecyclerData(business: BusinessListItem, image: Bitmap): RecyclerData {
        val businessLat = business.address?.location?.latitude ?: 0.0
        val businessLng = business.address?.location?.longitude ?: 0.0

        val distanceResults = FloatArray(1)
        Location.distanceBetween(
            sourceLocation?.latitude ?: 0.0,
            sourceLocation?.longitude ?: 0.0,
            businessLat as Double, businessLng as Double,
            distanceResults
        )

        return RecyclerData(
            id = business.id,
            name = business.name.orEmpty(),
            description = "30% OFF",
            address = listOfNotNull(
                business.address?.line1,
                business.address?.line2,
                business.address?.landmark
            ).joinToString(" "),
            image = image,
            locationPoint = LatLng(businessLat, businessLng),
            distanceInMeters = distanceResults[0]
        )
    }

    private fun fetchTokenAPI() {
        mainRepository.fetchToken(
            SharedPrefManager.getStringPreference(Constants.USER_ID),
            SharedPrefManager.getStringPreference(Constants.DEVICE_ID)
        )
            .enqueue(object : Callback<LoginTokenResponse> {

                override fun onResponse(
                    call: Call<LoginTokenResponse>,
                    response: Response<LoginTokenResponse>
                ) {
                   // loading.value = false
                    if (response.isSuccessful && response.body() != null) {
                        SharedPrefManager.setStringPreference(
                            Constants.ACCESS_TOKEN,
                            response.body()?.loginResponse?.token
                        )
                    }
                }

                override fun onFailure(call: Call<LoginTokenResponse>, t: Throwable) {
                   // loading.value = false
                    Toast.makeText(context, t.message, Toast.LENGTH_LONG).show()
                }
            })
    }

    fun getAccessToken(){
        tokenResponse = MutableLiveData<LoginTokenResponse>()
        val loginRequest = LoginRequest()
        loginRequest.username = Constants.TOKEN_USERNAME
        loginRequest.password = Constants.TOKEN_PASS
        val loginTokenRequest = LoginTokenRequest(loginRequest)
        mainRepository.getAccessToken(loginTokenRequest).enqueue(object : Callback<LoginTokenResponse>{
            override fun onResponse(call: Call<LoginTokenResponse>, response: Response<LoginTokenResponse>) {
                if (response?.body() != null){
                    SharedPrefManager.setStringPreference(Constants.ACCESS_TOKEN, response.body()?.loginResponse?.token)
                }
            }

            override fun onFailure(call: Call<LoginTokenResponse>, t: Throwable) {
                Log.e("Exception","Token Exception "+t.message)
            }

        })
    }
    fun getRestaurants2(origin : LatLng, destination: LatLng){
        var origin = Origin(origin.latitude, origin.longitude)
        var destination = Destination(destination.latitude, destination.longitude)
        sourceLocation = LatLng(origin.latitude as Double, origin.longitude as Double)
        destinationLocation = LatLng(destination.latitude as Double, destination.longitude as Double)
        if (rectOptions.points.isNotEmpty()) {
            var boundariesItem1 = BoundariesItem(rectOptions.points.get(0).latitude, rectOptions.points.get(0).longitude)
            var boundariesItem2 = BoundariesItem(rectOptions.points.get(1).latitude, rectOptions.points.get(1).longitude)
            var boundariesItem3 = BoundariesItem(
                rectOptions.points.get(2).latitude,
                rectOptions.points.get(2).longitude
            )
            var boundariesItem4 = BoundariesItem(
                rectOptions.points.get(3).latitude,
                rectOptions.points.get(3).longitude
            )
            val boundariesList = ArrayList<BoundariesItem>()
            boundariesList.add(boundariesItem1)
            boundariesList.add(boundariesItem2)
            boundariesList.add(boundariesItem3)
            boundariesList.add(boundariesItem4)
            boundariesList.add(boundariesItem1)
            var getBusinessListRequest = GetBusinessListRequest(origin, destination, boundariesList)
            val businessListRequest = BusinessListRequest(getBusinessListRequest)
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val response =
                        mainRepository.getRestaurants2(businessListRequest/*,"Bearer "+token*/)
                    if (response.isSuccessful) {
                        if (response.body() != null) {
                            Log.d("RestaurantListResponse","list response "+response.body())
                            Log.d("RestaurantListResponse","token "+ SharedPrefManager.getStringPreference(ACCESS_TOKEN))
                            businessListResponse.postValue(response.body())
                            downloadBusinessImage(response.body())
                        }
                    } else {
                        val errorBody = (response.errorBody() as ResponseBody).string()
                        val apiError: RestaurantErrorBody =
                            Gson().fromJson(errorBody, RestaurantErrorBody::class.java)
                        Log.d("HomeViewModel", "Get Restaurant error :" + apiError.code)
                        if (apiError.code.equals("10`")) {
                            Log.d("HomeViewModel", "Get Restaurant error code matches:")
                        }
                        fetchTokenAPI()
                        //getAccessToken()
                    }
                } catch (e: Exception) {
                    Log.e("Exception", "Coroutine Exception " + e.toString())
                }
            }
        }
    }

    fun clearRecyclerItems() {
        _recyclerItems.value = arrayListOf()
        notifyAdapter()
        processedBusinessIds.clear()
    }

    fun findPointsWithinRadius(
        currentLocation: LatLng?,
        polylinePoints: List<LatLng>,
    ) : PolygonOptions{
        if (currentLocation != null) {
            pointsWithinRadius.clear()
            for (point in polylinePoints) {
                val distance: Double = calculateDistance(
                    currentLocation.latitude,
                    currentLocation.longitude,
                    point.latitude,
                    point.longitude
                )
                if (distance > 40.0) {
                    pointsWithinRadius.add(point)
                }
            }
            if (pointsWithinRadius.isEmpty()) {
            } else {
                createRectangle(pointsWithinRadius[0].latitude, pointsWithinRadius[0].longitude)
            }
        }
        return rectOptions
    }
    @SuppressLint("SuspiciousIndentation")
    private fun createRectangle(latitude: Double, longitude:Double) {
        val locations = listOf(
            LatLng(latitude + 0.2, longitude),
            LatLng(latitude - 0.2, longitude),
            LatLng(latitude, longitude + 0.2),
            LatLng(latitude, longitude -0.2)
        )
            //mMap.addMarker(MarkerOptions().position(pointsWithinRadius[0]).title("Within 10km"))
            locations.forEach { latLng ->
                //mMap.addMarker(MarkerOptions().position(latLng).title("10km radius point"))
                rectOptions = PolygonOptions()
                    .strokeColor(R.color.green)
                    //.fillColor(com.example.mapapplication.R.color.white)
                    .add(
                        LatLng(locations[0].latitude, locations[0].longitude),
                        LatLng(locations[2].latitude, locations[2].longitude),
                        LatLng(locations[1].latitude, locations[1].longitude),
                        LatLng(locations[3].latitude, locations[3].longitude)

                    )
        }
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

    fun decodePolyline(encoded: String): List<LatLng> {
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

    fun findZoomLevelPoints(
        currentLocation: LatLng?,
        polylinePoints: List<LatLng>,
    ) : MutableList<LatLng>{
        if (currentLocation != null) {
            zoomLevelPoints.clear()
            for (point in polylinePoints) {
                val distance: Double = calculateDistance(
                    currentLocation.latitude,
                    currentLocation.longitude,
                    point.latitude,
                    point.longitude
                )
                if (distance < 60.0) {
                    zoomLevelPoints.add(point)
                }
            }
        }
        return zoomLevelPoints
    }

    fun findNearestLocationRecyclerData(currentLocation: LatLng, recyclerData: ArrayList<RecyclerData>): RecyclerData? {
        var nearestLocationData: RecyclerData? = null
        var minDistance = Float.MAX_VALUE

        for (data in recyclerData) {
            val location = data.locationPoint
            val results = FloatArray(1)
            Location.distanceBetween(currentLocation.latitude, currentLocation.longitude,
                location.latitude, location.longitude, results)

            val distance = results[0]
            if (distance < minDistance) {
                minDistance = distance
                nearestLocationData = data
            }
        }
        return nearestLocationData
    }

    fun getBearing(start: LatLng, end: LatLng): Float {
        val lat1 = Math.toRadians(start.latitude)
        val lon1 = Math.toRadians(start.longitude)
        val lat2 = Math.toRadians(end.latitude)
        val lon2 = Math.toRadians(end.longitude)

        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        var bearing = Math.toDegrees(atan2(y, x)).toFloat()
        bearing = (bearing + 360) % 360
        return bearing
    }

    fun startOrderStatusPolling(orderID: String?) {
        if (orderStatusJob != null) return

        orderStatusJob = viewModelScope.launch {
            while (isActive) {
                fetchOrderStatus(orderID)
                delay(10_000)
            }
        }
    }

    fun stopOrderStatusPolling() {
        orderStatusJob?.cancel()
        orderStatusJob = null
    }

    private suspend fun fetchOrderStatus(orderID: String?) {
        try {
            val response = mainRepository.fetchOrderStatus(orderID)

            if (response.isSuccessful) {
                val status =
                    response.body()?.orderStatusResponse?.status
                        ?: "Order Created"
                Log.d("FetchOrderStatus", "response = ${response.body()} ")
                _orderStatusText.postValue(status)
                if (status.equals("Completed", ignoreCase = true)) {
                    stopOrderStatusPolling()
                    _stopEtaServiceEvent.postValue(true)
                    _orderCompletedEvent.postValue(true)
                    _orderDetails.postValue(null)
                    SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT_ORDER_DETAILS, null)
                    SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT, null)
                }
            } else{
                Log.d("FetchOrderStatus", "response = ${response.body()} ")
            }
        } catch (e: Exception) {
            Log.e("OrderStatus", "Failed: ${e.message}")
        }
    }

    /*Reset event to prevent re-trigger on rotation*/
    fun onStopEtaServiceHandled() {
        _stopEtaServiceEvent.value = false
    }
    fun onOrderCompletedHandled() {
        _orderCompletedEvent.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopOrderStatusPolling()
    }
}