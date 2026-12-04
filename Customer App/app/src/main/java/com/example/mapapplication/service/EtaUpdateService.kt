package com.example.mapapplication.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.repositories.RoutesFieldMask
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import kotlinx.coroutines.*
import com.example.mapapplication.R
import com.example.mapapplication.model.requests.ETARequest
import com.example.mapapplication.model.requests.LatLngData
import com.example.mapapplication.model.requests.RoutesRequest
import com.example.mapapplication.model.requests.UpdateETARequest
import com.example.mapapplication.model.requests.Waypoint
import com.example.mapapplication.model.requests.WaypointLocation
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class EtaUpdateService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var orderId: String? = null
    private var selectedRestaurant: RecyclerData? = null

    private val UPDATE_INTERVAL_MS = 10000L  // 10 second (backend update cadence)
    private var etaUpdateJob: Job? = null

    // Google Routes call budget
    private val MIN_GOOGLE_INTERVAL_MS = 30_000L
    private val MAX_GOOGLE_INTERVAL_MS = 60_000L
    private val MIN_MOVE_FOR_REFRESH_METERS = 300f
    private var lastGoogleEtaSeconds: Int? = null
    private var lastGoogleEtaTime = 0L
    private var lastGoogleAttemptTime = 0L
    private var lastGoogleLocation: LatLng? = null
    private var lastDistanceText: String? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        startForegroundNotification()
        Log.d("EtaService", "Service started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        orderId = intent?.getStringExtra("ORDER_ID")
        val json = intent?.getStringExtra("SELECTED_RESTAURANT")
        selectedRestaurant = Gson().fromJson(json, RecyclerData::class.java)

        if (selectedRestaurant == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        startEtaUpdateLoop()

        return START_STICKY
    }


    private fun startEtaUpdateLoop() {

        if (etaUpdateJob?.isActive == true) return

        etaUpdateJob = serviceScope.launch {

            while (isActive) {

                val currentLocation = getCurrentLocation()
                val destination = selectedRestaurant?.locationPoint

                if (currentLocation != null && destination != null) {

                    val etaSeconds = if (shouldCallGoogle(currentLocation)) {
                        lastGoogleAttemptTime = System.currentTimeMillis()
                        fetchEtaFromGoogle(
                            origin = currentLocation,
                            destination = destination
                        )?.also {
                            lastGoogleEtaSeconds = it
                            lastGoogleEtaTime = System.currentTimeMillis()
                            lastGoogleLocation = currentLocation
                        } ?: estimateEtaLocally()
                    } else {
                        estimateEtaLocally()
                    }

                    if (etaSeconds != null) {
                        sendEtaToBackend(orderId, etaSeconds)
                    }
                }

                delay(UPDATE_INTERVAL_MS)
            }
        }
    }

    /**
     * Google is called at most every [MAX_GOOGLE_INTERVAL_MS] (traffic refresh), or after
     * [MIN_GOOGLE_INTERVAL_MS] if the user moved [MIN_MOVE_FOR_REFRESH_METERS]. The 10 s
     * ticks in between send a local estimate: 1–2 Google calls/min instead of 6.
     */
    private fun shouldCallGoogle(current: LatLng): Boolean {
        val sinceLastAttempt = System.currentTimeMillis() - lastGoogleAttemptTime

        // No ETA yet (first run or failures): retry, but back off by the min interval
        if (lastGoogleEtaSeconds == null) {
            return lastGoogleAttemptTime == 0L || sinceLastAttempt >= MIN_GOOGLE_INTERVAL_MS
        }
        if (sinceLastAttempt >= MAX_GOOGLE_INTERVAL_MS) return true
        if (sinceLastAttempt < MIN_GOOGLE_INTERVAL_MS) return false

        val last = lastGoogleLocation ?: return true
        val moved = FloatArray(1)
        Location.distanceBetween(
            last.latitude, last.longitude,
            current.latitude, current.longitude,
            moved
        )
        return moved[0] >= MIN_MOVE_FOR_REFRESH_METERS
    }

    /** Last Google ETA minus the time elapsed since it was fetched. */
    private fun estimateEtaLocally(): Int? {
        val base = lastGoogleEtaSeconds ?: return null
        val elapsedSeconds = ((System.currentTimeMillis() - lastGoogleEtaTime) / 1000).toInt()
        val estimate = (base - elapsedSeconds).coerceAtLeast(0)
        lastDistanceText?.let { broadcastEta(formatEta(estimate), it) }
        return estimate
    }

    /*private fun startEtaUpdateLoop() {
        serviceScope.launch {
            while (isActive) {
                val currentLocation = getCurrentLocation()
                val destination = selectedRestaurant?.locationPoint

                if (currentLocation != null && destination != null) {

                    val etaSeconds = fetchEtaFromGoogle(
                        origin = currentLocation,
                        destination = destination
                    )

                    if (etaSeconds != null) {
                        sendEtaToBackend(orderId, etaSeconds)
                    }
                }

                delay(UPDATE_INTERVAL_MS)
            }
        }
    }*/

    // -------------------------------------------------------------------------
    // LOCATION
    // -------------------------------------------------------------------------
    private suspend fun getCurrentLocation(): LatLng? =
        suspendCancellableCoroutine { cont ->

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                cont.resume(null) {}
                return@suspendCancellableCoroutine
            }

            fusedLocationClient.lastLocation
                .addOnSuccessListener { loc: Location? ->
                    if (loc != null) {
                        cont.resume(LatLng(loc.latitude, loc.longitude)) {}
                    } else {
                        cont.resume(null) {}
                    }
                }
                .addOnFailureListener {
                    cont.resume(null) {}
                }
        }

    // -------------------------------------------------------------------------
    // GOOGLE ETA FETCH
    // -------------------------------------------------------------------------
    /*This function will be replaced by new Routes API*/
    /*private suspend fun fetchEtaFromGoogle(origin: LatLng, destination: LatLng): Int? {
        return try {
            val repo = MainRepository(context = this) // <-- Use your existing repo
            val response = repo.getDirections2(
                "https://maps.googleapis.com/maps/api/directions/json",
                "${origin.latitude},${origin.longitude}",
                "${destination.latitude},${destination.longitude}"
            )

            val body = response.body()
            val seconds = body?.routes?.firstOrNull()
                ?.legs?.firstOrNull()
                ?.duration?.value


            val leg = body?.routes?.firstOrNull()?.legs?.firstOrNull()

            val etaSeconds = leg?.duration?.value
            val etaText = leg?.duration?.text
            val distanceText = leg?.distance?.text

            if (etaSeconds != null && etaText != null && distanceText != null) {
                broadcastEta(etaText, distanceText)
            }


            Log.d("EtaService", "ETA = $seconds sec")
            seconds

        } catch (e: Exception) {
            Log.e("EtaService", "Google ETA failed: ${e.message}")
            null
        }
    }*/

    // -------------------------------------------------------------------------
    // SEND TO BACKEND
    // -------------------------------------------------------------------------
    private suspend fun sendEtaToBackend(orderId: String?, etaSeconds: Int) {
        try {
            val etaMinutes = etaSeconds / 60.0 // convert seconds → decimal minutes

            val timestamp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
            } else {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
            }

            val request = UpdateETARequest(
                eTARequest = ETARequest(
                    orderId = orderId,
                    eta = etaMinutes,
                    etaUpdateTime = timestamp
                )
            )

            Log.d("EtaService", "Request: $request")

            val repo = MainRepository(this)
            val response = repo.updateETA(request)

            if (response.isSuccessful) {
                Log.d("EtaService", "ETA sent: $etaMinutes mins")
            } else {
                Log.e("EtaService", "ETA update failed: ${response.errorBody()?.string()}")
            }

        } catch (e: Exception) {
            Log.e("EtaService", "Exception in ETA update: ${e.message}")
        }
    }

    // -------------------------------------------------------------------------
    // REQUIRED FOREGROUND NOTIFICATION
    // -------------------------------------------------------------------------
    private fun startForegroundNotification() {

        val channelId = "eta_updates_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "ETA Background Updates",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Updating ETA")
            .setContentText("Sending ETA updates to server…")
            .setSmallIcon(R.drawable.car_icon)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    private fun broadcastEta(eta: String, distance: String) {
        val intent = Intent("ETA_UPDATE")
        intent.putExtra("ETA", eta)
        intent.putExtra("DISTANCE", distance)

        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    // -------------------------------------------------------------------------
    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Log.d("EtaService", "Service destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null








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

    private fun parseDurationSeconds(duration: String?): Int? {

        return duration
            ?.removeSuffix("s")
            ?.toDoubleOrNull()
            ?.toInt()
    }

    private fun formatEta(seconds: Int): String {

        val minutes = (seconds + 59) / 60

        return "$minutes min"
    }

    private fun formatDistance(meters: Int): String {

        return String.format(
            Locale.getDefault(),
            "%.1f km",
            meters / 1000.0
        )
    }


    private suspend fun fetchEtaFromGoogle(
        origin: LatLng,
        destination: LatLng
    ): Int? {

        return try {

            val repo = MainRepository(context = this)

            val request = createRoutesRequest(
                origin,
                destination
            )

            val response = repo.getNewDirections(request, RoutesFieldMask.ETA_ONLY)

            if (response.isSuccessful) {

                val route = response.body()
                    ?.routes
                    ?.firstOrNull()

                val leg = route
                    ?.legs
                    ?.firstOrNull()

                // Duration in seconds
                val etaSeconds = parseDurationSeconds(
                    leg?.duration ?: route?.duration
                )

                // Distance in meters
                val distanceMeters =
                    leg?.distanceMeters ?: route?.distanceMeters

                if (etaSeconds != null && distanceMeters != null) {

                    val etaText = formatEta(etaSeconds)

                    val distanceText = formatDistance(distanceMeters)
                    lastDistanceText = distanceText

                    broadcastEta(
                        etaText,
                        distanceText
                    )
                }

                Log.d(
                    "EtaService",
                    "Routes API ETA = $etaSeconds seconds"
                )

                etaSeconds

            } else {

                Log.e(
                    "EtaService",
                    "Routes API Error: ${response.code()} - " +
                            response.errorBody()?.string()
                )

                null
            }

        } catch (e: Exception) {

            Log.e(
                "EtaService",
                "Google ETA failed",
                e
            )

            null
        }
    }

}