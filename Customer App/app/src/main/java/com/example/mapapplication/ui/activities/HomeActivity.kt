package com.example.mapapplication.ui.activities

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.GravityCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mapapplication.R
import com.example.mapapplication.adapters.OrderedItemsAdapter
import com.example.mapapplication.adapters.RecyclerViewAdapter
import com.example.mapapplication.databinding.ActivityHomeBinding
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.model.data.OrderDetails
import com.example.mapapplication.model.data.OrderedItem
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.service.EtaUpdateService
import com.example.mapapplication.service.LocationService
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.HomeViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polygon
import com.google.android.gms.maps.model.PolygonOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class HomeActivity : AppCompatActivity(), OnMapReadyCallback, LocationService.CallBack {
    private lateinit var binding : ActivityHomeBinding
    private lateinit var mMap: GoogleMap
    private lateinit var placesClient : PlacesClient
    private lateinit var viewModel: HomeViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var destinationLocation : LatLng? = null
    private lateinit var apiKey :String
    val pointsWithinRadius: MutableList<LatLng> = ArrayList()
    var polygon : Polygon? = null
    var rectOptions = PolygonOptions()
    var currentLocation : LatLng? = null
    var lastLocationForRoute : LatLng? = null
    private var isRouteCreated = false
    private var isMapZoomFirstTime = false
    var polylinePoints: MutableList<LatLng> = ArrayList()
    var zoomLevelPoints : MutableList<LatLng> = ArrayList()
    var polyline : Polyline? = null
    private var mCurrLocationMarker : Marker? = null
    private var destinationMarker : Marker? = null
    private lateinit var adapter: RecyclerViewAdapter
    private lateinit var mService: LocationService
    private var mBound: Boolean = false
    private lateinit var mLocationRequest : LocationRequest
    //var markerList :  MutableList<Marker> = ArrayList()
    //private val markerPositions = mutableSetOf<LatLng>()
    private var isAutoZoomEnabled = true
    private var manualInteractionJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    private var orderedLatLng: LatLng? = null
    private var orderedPlace: String? = null
    private var isMapReady = false

    private val markerMap = mutableMapOf<String, Marker>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_home)
        createViewModelInstance()
        //binding.emptyRestaurants.visibility = View.VISIBLE
        binding.homeContent.placeHolderRecyclerView.visibility = View.VISIBLE
        val ai: ApplicationInfo = applicationContext.packageManager
            .getApplicationInfo(applicationContext.packageName, PackageManager.GET_META_DATA)
        val value = ai.metaData["com.google.android.geo.API_KEY"]
        apiKey = value.toString()
        // Initializing the Places API with the help of our API_KEY
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, apiKey)
        }
        placesClient = Places.createClient(this)
        binding.homeContent.autoCompleteTextView.threshold = 1
        binding.homeContent.map.onCreate(savedInstanceState)
        binding.homeContent.map.getMapAsync(this)
        MapsInitializer.initialize(applicationContext)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        binding.homeContent.autoCompleteTextView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun afterTextChanged(p0: Editable?) {
                val query: String = p0.toString()
                if (query.isNotEmpty()) {
                    fetchPlaceSuggestions(query)
                }
            }

        })
        binding.homeContent.autoCompleteTextView.onItemClickListener = object :
            AdapterView.OnItemClickListener {
            override fun onItemClick(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.homeContent.autoCompleteTextView.windowToken, 0)
                val selectedPlace = p0?.getItemAtPosition(p2) as String
                var addressList: List<Address>? = null
                val geocoder = Geocoder(this@HomeActivity)
                try {
                    addressList = geocoder.getFromLocationName(selectedPlace, 5)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
                if (!addressList.isNullOrEmpty()) {
                    binding.homeContent.searchIcon.visibility = View.VISIBLE
                    binding.homeContent.autoCompleteTextView.visibility = View.GONE
                    val address = addressList[0]
                    val latlng = LatLng(address.latitude, address.longitude)
                    destinationLocation = latlng
                    resetToNewDestination(latlng,selectedPlace)
                    if (currentLocation != null && destinationLocation != null) {
                        destinationLocation?.let {
                            viewModel.setDestination(it)
                        }
                    }
                }
            }

        }
        binding.homeContent.searchIcon.setOnClickListener {
            binding.homeContent.searchIcon.visibility = View.GONE
            binding.homeContent.autoCompleteTextView.visibility = View.VISIBLE
        }
        binding.homeContent.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.homeContent.placeHolderRecyclerView.layoutManager = GridLayoutManager(this, 2)
        viewModel.loadPlaceHolderData()
        viewModel.placeHolderDataItems.observe(this){
            if (it != null){
                viewModel.setPlaceHolderAdapterData(it)
            }
        }
        viewModel.selectedRestaurant.observe(this){
            it?.let {
                val intent = Intent(this, RestaurantActivity::class.java).apply {
                    val strippedRestaurant = it.copy(image = null)
                    putExtra("RESTAURANT", strippedRestaurant)
                }
                viewModel.stopRouteUpdates()
                startActivity(intent)
            }
        }
        viewModel.recyclerItems.observe(this){ itemList ->

            if (!viewModel.listItems.isNullOrEmpty()){
                // ETA updater (every 30 seconds)
                viewModel.startEtaUpdates(
                    restaurants = viewModel.listItems
                )
            }


            if (itemList != null && itemList.isNotEmpty()) {
                for (item in itemList) {
                    val businessId = item.id ?: continue
                    val marker = addMarkerIfNotExists(businessId, item.locationPoint, item.name)
                }

                // Optionally update nearestLocationRecyclerData
                if (currentLocation != null) {
                    viewModel.nearestLocationRecyclerData = viewModel.findNearestLocationRecyclerData(currentLocation!!, itemList)
                }

                viewModel.setAdapterData(itemList)
            }
        }
        viewModel.route.observe(this) { points ->
            Log.d("Route", "Polyline: ${points}")
            // Update your map here
            polylinePoints.clear()
            polylinePoints.addAll(points)
            rectOptions = viewModel.findPointsWithinRadius(currentLocation,polylinePoints)
            val polylineOptions = PolylineOptions().addAll(polylinePoints).color(Color.BLUE).width(10f)
            if (polyline != null){
                polyline?.remove()
            }
            polyline = mMap.addPolyline(polylineOptions)
            if (currentLocation != null && destinationLocation != null && !SharedPrefManager.getBooleanPreference(
                    Constants.IS_ORDER_PLACED)) {
                viewModel.getRestaurants2(currentLocation!!, destinationLocation!!)
                isRouteCreated = true
            }
        }
        viewModel.locationLiveData.observe(this){
            if (it != null){
                Log.d("Location Speed is 2", " "+it.speed)
                currentLocation = LatLng(it.latitude, it.longitude)
                viewModel.updateCurrentLocation(it)
                //currentLocation = LatLng(12.8842737, 77.5887796)
                if (mCurrLocationMarker != null) {
                    mCurrLocationMarker?.remove();
                }

                val bearing = lastLocationForRoute?.let { currentLocation?.let { end -> viewModel.getBearing(it, end) } } ?: 0f
                currentLocation?.let { it1 -> currentUserPositionMarker(it1, bearing) }

                lastLocationForRoute = currentLocation

                if (isAutoZoomEnabled) {
                    zoomMapAsPerRestaurants()
                }
            }
        }
        binding.homeContent.autoCompleteTextView.setOnTouchListener { view, motionEvent ->
            if (motionEvent.action == MotionEvent.ACTION_UP) {
                val drawableEnd = 2 // Index 2 is for drawableEnd
                val drawable = binding.homeContent.autoCompleteTextView.compoundDrawables[drawableEnd]
                drawable?.let {
                    if (motionEvent.rawX >= (binding.homeContent.autoCompleteTextView.right - it.bounds.width() - binding.homeContent.autoCompleteTextView.paddingEnd)) {
                        // DrawableEnd was clicked
                        binding.homeContent.autoCompleteTextView.setText(null)
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }
        viewModel.response.observe(this){
            Log.d("SignUp response is 2 ", "" + it)
        }
        viewModel.flipperIndex.observe(this){ index ->
            binding.homeContent.viewFlipper.displayedChild = index
        }

        viewModel.setOnBusinessRemovedCallback { businessId ->
            runOnUiThread {
                markerMap[businessId]?.remove()
                markerMap.remove(businessId)
                Log.d("MarkerRemoval", "Removed marker for businessId: $businessId")
            }
        }

        viewModel.stopEtaServiceEvent.observe(this) { shouldStop ->
            if (shouldStop == true){
                stopEtaService()
                viewModel.onStopEtaServiceHandled()
            }
        }

        viewModel.orderCompletedEvent.observe(this) { completed ->
            if(completed == true){
                showOrderCompletedDialog()
                viewModel.onOrderCompletedHandled()
            }
        }

        binding.homeContent.orderNumber.setOnClickListener {
            val orderDetails = viewModel.orderDetails.value
            if (orderDetails?.orderedItems.isNullOrEmpty()) return@setOnClickListener

            showOrderedItemsDialog(orderDetails.orderedItems)
        }
        binding.homeContent.menuItem.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        binding.navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.menu_orders -> {
                    startActivity(Intent(this, OrdersActivity::class.java))
                    binding.drawerLayout.closeDrawers()
                    true
                }

                R.id.menu_logout -> {
                  //  logoutUser()
                    true
                }

                else -> false
            }
        }

        binding.homeContent.recyclerView.adapter = viewModel.getAdapter()
        binding.homeContent.placeHolderRecyclerView.adapter = viewModel.getPlaceHolderAdapter()
    }
    fun getBearing(from: LatLng, to: LatLng): Float {
        val lat1 = Math.toRadians(from.latitude)
        val lon1 = Math.toRadians(from.longitude)
        val lat2 = Math.toRadians(to.latitude)
        val lon2 = Math.toRadians(to.longitude)

        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return Math.toDegrees(atan2(y, x)).toFloat()
    }
    override fun onStart() {
        super.onStart()
        binding.homeContent.map.onStart()
        viewModel.startLocationUpdates()
        destinationLocation?.let {
            viewModel.setDestination(it)
        }
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(etaReceiver, IntentFilter("ETA_UPDATE"))
    }

    override fun onStop() {
        super.onStop()
        binding.homeContent.map.onStop()
        viewModel.stopLocationUpdates()
        viewModel.stopRouteUpdates()
        viewModel.stopEtaUpdates()
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(etaReceiver)
    }
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(p0: ComponentName?, p1: IBinder?) {
            val binder = p1 as LocationService.LocalBinder
            mService = binder.getService()
            mBound = true
            mService.setCallback(this@HomeActivity)
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            mBound = false
        }


    }
    private fun createViewModelInstance(){
        val mainRepository = MainRepository(this)
        viewModel = ViewModelProvider(this, MainViewModelFactory(mainRepository, this))
            .get(HomeViewModel::class.java)
        binding.homeViewModel = viewModel
        binding.lifecycleOwner = this
        if (SharedPrefManager.getStringPreference(Constants.ACCESS_TOKEN) == null){
           // viewModel.getAccessToken()
        }
    }

    @SuppressLint("MissingPermission", "PotentialBehaviorOverride")
    override fun onMapReady(p0: GoogleMap) {
        mMap = p0
        isMapReady = true
        mMap.uiSettings.isCompassEnabled = false
        mMap.setOnMarkerClickListener { clickedMarker ->

            val businessId = markerMap.entries.find { it.value == clickedMarker }?.key
            val index = viewModel.listItems.indexOfFirst { it.id == businessId }

            if (index != -1) {
                val item = viewModel.listItems[index]
                Toast.makeText(this, "Selected: ${item.name}", Toast.LENGTH_SHORT).show()

                // ✅ Update selected item ID
                viewModel.selectedRestaurantId = item.id

                // ✅ Update adapter (with highlight)
                viewModel.setAdapterData(ArrayList(viewModel.listItems))

                // ✅ Scroll to the selected item
                binding.homeContent.recyclerView.post {
                    binding.homeContent.recyclerView.smoothScrollToPosition(index)
                }
            }
            true
        }
        mMap.setOnCameraMoveStartedListener { reason ->
            if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE){
                disableAutoZoomTemporarily()
            }
        }

        if (orderedLatLng != null && orderedPlace != null) {
            destinationLocation = orderedLatLng
            resetToNewDestination(orderedLatLng!!, orderedPlace!!)
            viewModel.setDestination(orderedLatLng!!)
            orderedLatLng = null
            orderedPlace = null
        }
    }

    private fun disableAutoZoomTemporarily() {
        isAutoZoomEnabled = false

        // Cancel any existing delay
        manualInteractionJob?.cancel()

        // Start new delay
        manualInteractionJob = coroutineScope.launch {
            delay(30_000) // 1 minute
            isAutoZoomEnabled = true
        }
    }
    private fun fetchPlaceSuggestions(query : String){
        val request =  FindAutocompletePredictionsRequest.builder().setQuery(query).build()
        placesClient.findAutocompletePredictions(request)
            .addOnSuccessListener {
                val predictions = it.autocompletePredictions
                val placeNames: MutableList<String> = ArrayList()
                for (prediction in predictions) {
                    placeNames.add(prediction.getPrimaryText(null).toString())
                }
                val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, placeNames)
                binding.homeContent.autoCompleteTextView.setAdapter(adapter)
            }
            .addOnFailureListener{
                Log.d("Exception ", " $it")
            }
    }

    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                val origin = LatLng(location.latitude, location.longitude)
                currentLocation = LatLng(location.latitude, location.longitude)
                if (mCurrLocationMarker != null) {
                    mCurrLocationMarker?.remove();
                }
                if (destinationLocation != null) {

                }
                Log.d("Location Speed is ", " "+location.speed)
                val latLng = LatLng(location.latitude, location.longitude)
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        binding.homeContent.map.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        stopEtaService()
    }

    private fun currentUserPositionMarker(latLng: LatLng, bearing: Float) {
        val carBitmap = BitmapFactory.decodeResource(resources, R.drawable.vehicle)
        val carIcon = BitmapDescriptorFactory.fromBitmap(carBitmap)

        val markerOptions = MarkerOptions()
            .position(latLng)
            .icon(carIcon)
            .anchor(0.5f, 0.5f) // Center anchor so rotation looks natural
            .rotation(bearing)
            .flat(true)

        mCurrLocationMarker = mMap.addMarker(markerOptions)

        if (!isMapZoomFirstTime) {
            isMapZoomFirstTime = true
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14F))
        }
    }

    private fun zoomMapAsPerRestaurants(){
        if (currentLocation != null && destinationLocation != null) {
            val bearing = getBearing(currentLocation!!, destinationLocation!!)
                if (SharedPrefManager.getBooleanPreference(Constants.IS_ORDER_PLACED)) {
                    //applyBottomPaddingForNavigation()
                    applyNavigationPaddingForMap()
                    val cameraPosition = CameraPosition.Builder()
                        .target(currentLocation!!) // or destination or mid-point
                        .zoom(14f)       // adjust zoom level as needed
                        .bearing(bearing)
                        .tilt(0.5f)       // optional, gives 3D view
                        .build()

                    mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                }  else {
                    clearMapPadding()
                    zoomLevelPoints = viewModel.findZoomLevelPoints(currentLocation, polylinePoints)
                    if (zoomLevelPoints.isNotEmpty()) {
                        val bounds = LatLngBounds.builder()
                        zoomLevelPoints.forEach { bounds.include(it).build() }
                        val padding = 100  // Optional padding
                        if (bounds != null) {
                            val cameraUpdate =
                                CameraUpdateFactory.newLatLngBounds(bounds.build(), padding)
                            mMap.moveCamera(cameraUpdate)
                        }
                        val cameraPosition = CameraPosition.Builder()
                            .target(bounds.build().center) // or destination or mid-point
                            .zoom(mMap.cameraPosition.zoom)       // adjust zoom level as needed
                            .bearing(bearing)
                            .tilt(0f)       // optional, gives 3D view
                            .build()

                        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                    }
                }
        }
    }

    @SuppressLint("MissingPermission")
    override fun locationRequest() {
        mLocationRequest = LocationRequest()
        mLocationRequest.setInterval(1000)
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        fusedLocationClient.requestLocationUpdates(mLocationRequest,locationCallback,Looper.myLooper())
    }
    private fun resetToNewDestination(latLng: LatLng, selectedPlace : String){
        mMap.clear() // Clears all markers, polylines, etc.

        viewModel.clearRecyclerItems()

        if (destinationMarker != null) {
            destinationMarker?.remove()
        }
        destinationMarker = mMap.addMarker(MarkerOptions().position(latLng).title(selectedPlace))
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14f))
    }

    private fun addMarkerIfNotExists(businessId: String, position: LatLng, title: String?): Marker? {
        if (markerMap.containsKey(businessId)) {
            return null // Marker already exists
        }

        val marker = mMap.addMarker(
            MarkerOptions()
                .position(position)
                .title(title)
        )

        marker?.let {
            markerMap[businessId] = it
        }

        return marker
    }

    override fun onResume() {
        super.onResume()
        binding.homeContent.map.onResume()
        val orderDetails : OrderDetails? = SharedPrefManager.getObjectPreference(Constants.SELECTED_RESTAURANT_ORDER_DETAILS)
        val selectedRestaurant : RecyclerData? = SharedPrefManager.getObjectPreference(Constants.SELECTED_RESTAURANT)
        Log.d("Order Placed","order placed "+viewModel.listItems.size+" "+orderDetails)
        if (orderDetails != null){
            // Stop ViewModel ETA updates
            viewModel.stopEtaUpdates()

            val otpDisplayValue = SharedPrefManager.getStringPreference(Constants.OTP_CODE)
            viewModel.otpDisplayValue.value = otpDisplayValue

            // Clear the old list and add the selected restaurant (if available)
            viewModel.listItems.clear()
            //selectedRestaurant?.let { viewModel.listItems.add(it) }

            Log.d("Order Placed after ","order placed after"+viewModel.listItems.size+" "+orderDetails)

            viewModel.setOrderDetails(orderDetails)

            viewModel.startOrderStatusPolling(
                orderID = viewModel.orderDetails.value?.orderId,
            )

            val selectedLocationPoint = orderDetails.locationPoint
            val selectedPlace = orderDetails.restaurantName
            if (selectedLocationPoint != null) {
                destinationLocation = selectedLocationPoint
                if (isMapReady) {
                    resetToNewDestination(selectedLocationPoint, selectedPlace)
                    if (currentLocation != null && destinationLocation != null) {
                        viewModel.getRoute2(currentLocation!!, destinationLocation!!)
                    }
                } else {
                    orderedLatLng = selectedLocationPoint
                    orderedPlace = selectedPlace
                }
            } else {
                Toast.makeText(this,"Selected Place and Location is null", Toast.LENGTH_LONG).show()
            }
            startEtaService(selectedRestaurant, viewModel.orderDetails.value?.orderId)
        }
    }

    override fun onPause() {
        super.onPause()
        binding.homeContent.map.onPause()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.homeContent.map.onLowMemory()
    }

    private fun startEtaService(selectedRestaurant: RecyclerData?, orderId: String?) {
        val intent = Intent(this, EtaUpdateService::class.java)
        intent.putExtra("ORDER_ID", orderId)
        intent.putExtra("SELECTED_RESTAURANT", Gson().toJson(selectedRestaurant))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
    private fun stopEtaService() {
        stopService(Intent(this, EtaUpdateService::class.java))
    }

    private fun showOrderCompletedDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Order Completed 🎉")
            .setMessage("Your order has been delivered successfully.")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun applyNavigationPaddingForMap() {

        val mapCard = findViewById<CardView>(R.id.mapCardView)
        val topOverlay = findViewById<View>(R.id.mapTopOverlay)

        mapCard.post {

            val mapHeight = mapCard.height
            val overlayHeight = topOverlay.height

            // Visible map area (excluding overlay)
            val usableMapHeight = mapHeight - overlayHeight

            // Push camera DOWN inside the map
            val topPadding = (usableMapHeight * 0.9f).toInt()

            mMap.setPadding(
                0,          // left
                topPadding, // top
                0,          // right
                0           // bottom
            )
        }
    }
    private fun clearMapPadding() {
        mMap.setPadding(0, 0, 0, 0)
    }


    private fun showOrderedItemsDialog(items: List<OrderedItem>) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_ordered_items, null)

        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.rvOrderedItems)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = OrderedItemsAdapter(items)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }

    private val etaReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {

            val eta = intent?.getStringExtra("ETA") ?: return
            val distance = intent.getStringExtra("DISTANCE") ?: return

            viewModel.etaText.value = eta
            viewModel.distanceText.value = distance
        }
    }
}