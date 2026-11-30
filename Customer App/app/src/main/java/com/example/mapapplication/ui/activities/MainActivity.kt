package com.example.mapapplication.ui.activities

import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.mapapplication.ui.Theme.AppTheme
import com.example.mapapplication.ui.activities.jetpackUI.navigation.AppNavGraph
import com.google.android.libraries.places.api.Places
import com.razorpay.PaymentResultListener

/**
 * The single host activity (launcher) of the app. Every screen is a Compose
 * destination in [AppNavGraph].
 *
 * Razorpay delivers payment results to the activity that opened checkout, so this
 * activity implements [PaymentResultListener] and forwards the results to the
 * restaurant flow, which sets [paymentResultListener] while it is open.
 */
class MainActivity : AppCompatActivity(), PaymentResultListener {

    var paymentResultListener: PaymentResultListener? = null

    override fun onPaymentSuccess(razorpayPaymentId: String?) {
        paymentResultListener?.onPaymentSuccess(razorpayPaymentId)
    }

    override fun onPaymentError(code: Int, response: String?) {
        paymentResultListener?.onPaymentError(code, response)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initPlaces()
        // Draw behind the system bars. AppNavGraph switches the bar icon style per screen.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            AppTheme {
                AppNavGraph()
            }
        }
    }

    /** Same as the old MapActivity.onCreate: initialize Places with the manifest API key. */
    private fun initPlaces() {
        if (Places.isInitialized()) return
        val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
        val apiKey = appInfo.metaData["com.google.android.geo.API_KEY"].toString()
        Places.initialize(applicationContext, apiKey)
    }
}
