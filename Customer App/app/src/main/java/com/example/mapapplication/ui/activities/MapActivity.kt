package com.example.mapapplication.ui.activities

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mapapplication.components.HomeWithDrawer
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.ui.activities.jetpackUI.screens.OrdersScreen
import com.example.mapapplication.viewmodel.HomeViewModel1
import com.example.mapapplication.viewmodel.OrdersViewModel1
import com.google.android.libraries.places.api.Places

class MapActivity : AppCompatActivity() {

    private lateinit var viewModel: HomeViewModel1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Get API key from manifest
        val ai: ApplicationInfo = applicationContext.packageManager
            .getApplicationInfo(packageName, PackageManager.GET_META_DATA)

        val apiKey = ai.metaData["com.google.android.geo.API_KEY"].toString()

        // ✅ Initialize Places API
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, apiKey)
        }

        // ✅ Create ViewModel
        val mainRepository = MainRepository(this)
        viewModel = ViewModelProvider(this, MainViewModelFactory(mainRepository, this))
            .get(HomeViewModel1::class.java)

        // ✅ Launch Compose UI
        setContent {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = "home_root"
            ) {

                // 🏠 HOME (Drawer + Map)
                composable("home_root") {
                    HomeWithDrawer(
                        viewModel = viewModel,
                        navController = navController,
                        onRestaurantClick = { restaurant ->
                            val intent = Intent(this@MapActivity, RestaurantActivity::class.java)
                            intent.putExtra("RESTAURANT", restaurant)
                            startActivity(intent)
                        }
                    )
                }

                // 📦 ORDERS SCREEN
                composable("orders") {
                    val ordersViewModel: OrdersViewModel1 =
                        ViewModelProvider(
                            this@MapActivity,
                            MainViewModelFactory(MainRepository(this@MapActivity), this@MapActivity)
                        )[OrdersViewModel1::class.java]

                    OrdersScreen(
                        viewModel = ordersViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }

    private val etaReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context?, intent: Intent?) {

            val eta = intent?.getStringExtra("ETA") ?: return
            val distance = intent.getStringExtra("DISTANCE") ?: return

            viewModel.updateEtaDistance(
                eta = eta,
                distance = distance
            )
        }
    }

    override fun onResume() {
        super.onResume()

        LocalBroadcastManager.getInstance(this)
            .registerReceiver(
                etaReceiver,
                IntentFilter("ETA_UPDATE")
            )

        viewModel.restoreActiveOrderIfAny()
        viewModel.startMapSession()
    }

    override fun onPause() {
        super.onPause()
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(etaReceiver)

        viewModel.stopMapSession()
    }

}
        /*setContent {
            val navController = rememberNavController()

            HomeWithDrawer(
                viewModel = viewModel,
                navController = navController,
                onRestaurantClick = { restaurant ->
                    val intent = Intent(this, RestaurantActivity::class.java).apply {
                        putExtra("RESTAURANT", restaurant)
                    }
                    startActivity(intent)
                }
            )
        }*/
       /* setContent {
            MapHomeScreen(
                viewModel = viewModel,
                onRestaurantClick = { restaurant ->
                    val intent = Intent(this, RestaurantActivity::class.java).apply {
                       // val strippedRestaurant = it.copy(image = null)
                        putExtra("RESTAURANT", restaurant)
                    }
                   // val intent = Intent(this, RestaurantActivity::class.java)
                   // intent.putExtra("BUSINESS_ID", restaurant.id)
                    startActivity(intent)
                }
            )
        }*/
  //  }
//}
/*
class MapActivity : AppCompatActivity(), OnMapReadyCallback, LocationService.CallBack {
    private lateinit var binding : ActivityMapBinding
    private lateinit var mMap: GoogleMap
    private lateinit var mLastLocation : Location
    private var mCurrLocationMarker : Marker? = null
    private lateinit var mFusedLocationProviderClient : FusedLocationProviderClient
    private lateinit var mLocationRequest : LocationRequest

    private var originLatitude: Double = 12.8883055
    private var originLongitude: Double = 77.60968
      var searchSourceLatLong : LatLng? = null
      var searchDestLatLong : LatLng? = null
    private lateinit var apiKey :String
    private lateinit var mService: LocationService
    private var mBound: Boolean = false
    val polylinePoints: MutableList<LatLng> = ArrayList()
    val path = ArrayList<LatLng>()
    val result =  ArrayList<List<LatLng>>()
    var originLocation : LatLng? = null
    var destinationLocation : LatLng? = null
    var polyline : Polyline? = null
    var polygon : Polygon? = null
    private var isFromLocationUpdates = false
    var rectOptions = PolygonOptions()
    private lateinit var placesClient : PlacesClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val ai: ApplicationInfo = applicationContext.packageManager
            .getApplicationInfo(applicationContext.packageName, PackageManager.GET_META_DATA)
        val value = ai.metaData["com.google.android.geo.API_KEY"]
        apiKey = value.toString()
        // Initializing the Places API with the help of our API_KEY
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, apiKey)
        }
        placesClient = Places.createClient(this)
        binding.autoCompleteTextView.threshold = 1
        // Map Fragment
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.autoCompleteTextView.addTextChangedListener(object : TextWatcher{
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
        binding.autoCompleteTextView.setOnItemClickListener(object : OnItemClickListener{
            override fun onItemClick(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                val selectedPlace = p0?.getItemAtPosition(p2) as String
                var addressList: List<Address>? = null
                val geocoder = Geocoder(this@MapActivity)
                try {
                    addressList = geocoder.getFromLocationName(selectedPlace, 5)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
                if (!addressList.isNullOrEmpty()) {
                    val address = addressList[0]
                     val latlng = LatLng(address.latitude, address.longitude)
                    mMap.addMarker(MarkerOptions().position(latlng!!).title(selectedPlace))
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latlng!!, 14f))
                }
            }

        })
        binding.directions.setOnClickListener {
            mapFragment.getMapAsync {
                mMap = it
                isFromLocationUpdates = false
                createRoute(searchSourceLatLong?.latitude, searchSourceLatLong?.longitude)
            }
        }
        binding.sourceAddess.setOnQueryTextListener(object : OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                val location: String = binding.sourceAddess.query.toString()
                var addressList: List<Address>? = null
                if (location != null || location == "") {
                    // on below line we are creating and initializing a geo coder.
                    val geocoder = Geocoder(this@MapActivity)
                    try {
                        addressList = geocoder.getFromLocationName(location, 5)
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                    if (!addressList.isNullOrEmpty()) {
                        val address = addressList!![0]
                        searchSourceLatLong = LatLng(address.latitude, address.longitude)
                        mMap.addMarker(MarkerOptions().position(searchSourceLatLong!!).title(location))
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(searchSourceLatLong!!, 14f))
                    }
                }
                binding.sourceAddess.clearFocus()
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }

        })
        binding.destAddress.setOnQueryTextListener(object : OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                val location: String = binding.destAddress.query.toString()
                var addressList: List<Address>? = null
                if (location != null || location == "") {
                    // on below line we are creating and initializing a geo coder.
                    val geocoder = Geocoder(this@MapActivity)
                    try {
                        addressList = geocoder.getFromLocationName(location, 1)
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                    if (!addressList.isNullOrEmpty()) {
                        val address = addressList!![0]
                        searchDestLatLong = LatLng(address.latitude, address.longitude)
                        mMap.addMarker(MarkerOptions().position(searchDestLatLong!!).title(location))
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(searchDestLatLong!!, 14f))
                    }
                }
                binding.destAddress.clearFocus()
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }

        })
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
                binding.autoCompleteTextView.setAdapter(adapter)
            }
            .addOnFailureListener{
                Log.d("Exception ", " $it")
            }

    }
    override fun onStart() {
        super.onStart()
        val intent =Intent(this, LocationService::class.java)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    override fun onStop() {
        super.onStop()
        if (mBound){
            unbindService(serviceConnection)
            mBound = false
        }
    }
    private val serviceConnection = object : ServiceConnection{
        override fun onServiceConnected(p0: ComponentName?, p1: IBinder?) {
            val binder = p1 as LocationService.LocalBinder
            mService = binder.getService()
            mBound = true
            mService.setCallback(this@MapActivity)
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            mBound = false
        }


    }
    private fun createRoute(latitude : Double?, longitude : Double?){
        if (latitude != null && longitude != null && searchDestLatLong != null) {
            originLocation = LatLng(latitude, longitude)
            if (!isFromLocationUpdates) {
                mMap.addMarker(MarkerOptions().position(originLocation!!))
            } else{
               // mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(originLocation!!, 12F))
            }
            destinationLocation =
                LatLng(searchDestLatLong!!.latitude, searchDestLatLong!!.longitude)
            mMap.addMarker(MarkerOptions().position(destinationLocation!!))


        // Zoom the camera to fit polyline
            */
/*val builder = LatLngBounds.Builder()
            for (point in polylinePoints) {
                builder.include(point)
            }
            val bounds = builder.build()
            mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100))*//*

            val url = getDirectionURL(originLocation!!, destinationLocation!!, apiKey)
            GetDirection(url).execute()
        }

    }

    @SuppressLint("MissingPermission")
    override fun onMapReady(p0: GoogleMap) {
        mMap = p0
        val originLocation = LatLng(originLatitude, originLongitude)
        mMap.clear()
        //mMap.addMarker(MarkerOptions().position(originLocation))
        //mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(originLocation, 18F))
    }

    private fun getDirectionURL(origin:LatLng, dest:LatLng, secret: String) : String{
        return "https://maps.googleapis.com/maps/api/directions/json?origin=${origin.latitude},${origin.longitude}" +
                "&destination=${dest.latitude},${dest.longitude}" +
                "&sensor=false" +
                "&mode=driving" +
                "&key=$secret"
    }

    @SuppressLint("StaticFieldLeak")
    private inner class GetDirection(val url : String) : AsyncTask<Void, Void, List<List<LatLng>>>(){
        @SuppressLint("WrongThread")
        override fun doInBackground(vararg params: Void?): List<List<LatLng>> {
            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()
            Log.d("Map request", "request "+request)
            val response = client.newCall(request).execute()
            val data = response.body!!.string()
            polylinePoints.clear()
            path.clear()
            result.clear()
            try{
                val respObj = Gson().fromJson(data, MapData::class.java)
                for (i in 0 until respObj.routes[0].legs[0].steps.size){
                    path.addAll(decodePolyline(respObj.routes[0].legs[0].steps[i].polyline.points))
                    polylinePoints.add(LatLng(respObj.routes[0].legs[0].steps[i].start_location.lat.toDouble(), respObj.routes[0].legs[0].steps[i].start_location.lng.toDouble())) // Example points (San Francisco)
                    polylinePoints.addAll(decodePolyline(respObj.routes[0].legs[0].steps[i].polyline.points))
                }
                result.add(path)
                findPointsWithinRadius(originLocation!!, polylinePoints, 1.0)
            }catch (e:Exception){
                e.printStackTrace()
            }
            return result
        }

        override fun onPostExecute(result: List<List<LatLng>>) {
            val lineoption = PolylineOptions()
            for (i in result.indices){
                lineoption.addAll(result[i])
                lineoption.width(10f)
                lineoption.color(Color.GREEN)
                lineoption.geodesic(true)
            }
            if (polyline != null){
                polyline?.remove()
            }
            polyline = mMap.addPolyline(lineoption)
        }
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

    private var locationCallback: LocationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            val locationList = locationResult.locations
            if (locationList.isNotEmpty()) {
                //The last location in the list is the newest
                val location = locationList.last()
                mLastLocation = location
                if (mCurrLocationMarker != null) {
                    mCurrLocationMarker?.remove();
                }
                */
/*if (searchDestLatLong != null) {
                    val bearing = calculateBearing(mLastLocation.latitude, mLastLocation.longitude,
                        searchDestLatLong!!.longitude, searchDestLatLong!!.longitude)
                    val destination = getLocationAtDistance(mLastLocation.latitude, mLastLocation.longitude,
                        bearing, 1.0)
                    val destinationLatLng = LatLng(destination.latitude, destination.longitude)
                    mMap.addMarker(MarkerOptions().position(destinationLatLng).title("1.0 km away"))
                }*//*

              */
/*  if (location.distanceTo(destLocation) <= 2000.0) {
                    if (mapCircle == null) {
                        mapCircle = mMap.addCircle(
                            CircleOptions()
                                .center(LatLng(sourceLat, sourceLong))
                                .radius(100.0)
                                .strokeColor(Color.RED)
                        )
                    }
                }
                else{
                    if (mapCircle != null){
                        mapCircle?.remove()
                    }
                }*//*

                if (location.speed > 3.0) {
                    isFromLocationUpdates = true
                    createRoute(mLastLocation.latitude, mLastLocation.longitude)
                }
                Log.d("Location Speed is ", " "+location.speed)
                val latLng = LatLng(location.latitude, location.longitude)
                currentUserPositionMarker(latLng)
                val bearing = location.bearing

               */
/* To make a zoom a vehcile when moving*//*

                */
/*if (originLocation != null) {
                    mMap.animateCamera(
                        CameraUpdateFactory.newCameraPosition(
                            CameraPosition.builder()
                                .target(originLocation!!).bearing(bearing).zoom(15F).build()
                        )
                    )
                }*//*

                //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18f))
            }
        }
    }
    private fun currentUserPositionMarker(latLng: LatLng) {
        val carIcon = BitmapDescriptorFactory.fromResource(R.drawable.car_icon)
        val markerOptions = MarkerOptions()
        markerOptions.position(latLng)
            .icon(carIcon)
        markerOptions.title("CURRENT_POSITION")
        mCurrLocationMarker = mMap.addMarker(markerOptions)

        //mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18F))

        //move map camera
        //mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng))
    }
    val pointsWithinRadius: MutableList<LatLng> = ArrayList()
    val distanceList : MutableList<Double> = ArrayList()
    private fun findPointsWithinRadius(
        currentLocation: LatLng,
        polylinePoints: List<LatLng>,
        radiusKm: Double
    ) {
            pointsWithinRadius.clear()
            distanceList.clear()
            for (point in polylinePoints) {

                val distance: Double = calculateDistance(currentLocation.latitude, currentLocation.longitude, point.latitude, point.longitude)
                if (distance > 20.0) {
                    pointsWithinRadius.add(point)
                    distanceList.add(distance)
                }
            }
            if (pointsWithinRadius.isEmpty()) {
                //Toast.makeText(this, "No points within 10km.", Toast.LENGTH_SHORT).show()
            } else {
                createRectangle(pointsWithinRadius[0].latitude, pointsWithinRadius[0].longitude)
            }

    }

    private fun createRectangle(latitude: Double , longitude:Double){
            val locations = listOf(
                LatLng(latitude + 0.05, longitude- 0.05),
                LatLng(latitude - 0.05, longitude),
                LatLng(latitude- 0.05, longitude + 0.05),
                LatLng(latitude, longitude -0.05)
            )
            runOnUiThread {
                //mMap.addMarker(MarkerOptions().position(pointsWithinRadius[0]).title("Within 10km"))
                locations.forEach { latLng ->
                    //mMap.addMarker(MarkerOptions().position(latLng).title("10km radius point"))
                    mMap.addMarker(MarkerOptions().position(LatLng(locations[0].latitude, locations[0].longitude)).title("1st point"))
                    mMap.addMarker(MarkerOptions().position(LatLng(locations[1].latitude, locations[1].longitude)).title("2nd point"))
                    mMap.addMarker(MarkerOptions().position(LatLng(locations[2].latitude, locations[2].longitude)).title("3rd point"))
                    mMap.addMarker(MarkerOptions().position(LatLng(locations[3].latitude, locations[3].longitude)).title("4th point"))

                    rectOptions = PolygonOptions()
                        .strokeColor(R.color.green)
                        //.fillColor(com.example.mapapplication.R.color.white)
                        .add(
                            LatLng(locations[0].latitude, locations[0].longitude),
                            LatLng(locations[2].latitude, locations[2].longitude),
                            LatLng(locations[1].latitude, locations[1].longitude),
                            LatLng(locations[3].latitude, locations[3].longitude)

                        )
                    Log.d("Distance  pointsWithinRadius 3", " "+calculateDistance2(latitude, longitude,locations[0].latitude, locations[0].longitude))
                    Log.d("Distance  pointsWithinRadius 3", " "+calculateDistance2(latitude, longitude,locations[1].latitude, locations[1].longitude))
                    Log.d("Distance  pointsWithinRadius 3", " "+calculateDistance2(latitude, longitude,locations[2].latitude, locations[2].longitude))
                    Log.d("Distance  pointsWithinRadius 3", " "+calculateDistance2(latitude, longitude,locations[3].latitude, locations[3].longitude))

                }
                polygon?.remove()
                polygon = mMap.addPolygon(rectOptions)
            }
    }

    private fun calculateDistance(startLatitude: Double,startLongitude: Double, endLatitude: Double, endLongitude: Double): Double {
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
    private fun calculateDistance2(startLatitude: Double, startLongitude : Double,
                                          endLatitude: Double, endLongitude: Double): Double {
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

        return earthRadius * c // Returns distance in meters
    }

    override fun onPause() {
        super.onPause()
        */
/*if (mFusedLocationProviderClient != null) {
            mFusedLocationProviderClient.removeLocationUpdates(locationCallback);
        }*//*

    }

    override fun onDestroy() {
        super.onDestroy()
    }
    @SuppressLint("MissingPermission")
    override fun locationRequest() {
        mLocationRequest = LocationRequest()
        mLocationRequest.setInterval(1000)
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        mFusedLocationProviderClient.requestLocationUpdates(mLocationRequest,locationCallback,Looper.myLooper())
    }

}*/
