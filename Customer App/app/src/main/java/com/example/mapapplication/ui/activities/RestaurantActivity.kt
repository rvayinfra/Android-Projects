package com.example.mapapplication.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mapapplication.databinding.ActivityRestaurantBinding
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.viewmodel.RestaurantViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.ui.activities.jetpackUI.navigation.NavGraph
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.Constants.Companion.BUSINESS_ID
import com.example.mapapplication.utility.SharedPrefManager
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener

import org.json.JSONObject

class RestaurantActivity : ComponentActivity(), PaymentResultListener {
    private lateinit var binding: ActivityRestaurantBinding
    var list = mutableListOf<RecyclerData?>()
    var data: RecyclerData? = null
    lateinit var viewModel: RestaurantViewModel
    var restaurant: RecyclerData? = null
    lateinit var businessId: String
    lateinit var restaurantName: String
    var totalAmount: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restaurant = intent.getParcelableExtra<RecyclerData>("RESTAURANT")
        if (restaurant != null) {
            businessId = restaurant?.id.toString()
            restaurantName = restaurant?.name.toString()
            SharedPrefManager.setStringPreference(BUSINESS_ID,businessId)
            SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT, restaurant)
        }

        val repository = MainRepository(applicationContext)
        val viewModelFactory = MainViewModelFactory(repository, applicationContext)
        viewModel = ViewModelProvider(this, viewModelFactory)[RestaurantViewModel::class.java]
        viewModel.paymentStatusUpdated.observe(this) { isSuccess ->
            if (isSuccess) {
                onPaymentStatusUpdated()
            } else {
                Toast.makeText(this, "Failed to update payment status", Toast.LENGTH_SHORT).show()
            }
        }
        lifecycleScope.launchWhenStarted {
            viewModel.startPaymentEvent.collect {
                startRazorpayCheckout(viewModel.getFinalTotalWithGST())
            }
        }
        setContent {
            NavGraph(businessId = businessId, restaurantName = restaurantName)
        }
    }


    private fun startRazorpayCheckout(amount: Double) {
        totalAmount = amount
        val checkout = Checkout()
        checkout.setKeyID("rzp_test_LXyNvn08TIIQD1") // Get from Razorpay Dashboard

        val activity = this
        try {
            val options = JSONObject()
            options.put("name", restaurantName)
            options.put("description", "Food Order")
            options.put("currency", "INR")
            options.put("order_id", SharedPrefManager.getStringPreference(Constants.PAYMENT_ID));
            options.put("amount", (amount * 100).toInt()) // Razorpay works in paise

            val prefill = JSONObject()
            prefill.put("email", "user@example.com") // optionally fetch from user
            prefill.put("contact", "9876543210")

            options.put("prefill", prefill)

            checkout.open(activity, options)

        } catch (e: Exception) {
            Toast.makeText(this, "Error in payment: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }


    override fun onPaymentSuccess(p0: String?) {
        //Toast.makeText(this, "Payment Successful: $p0", Toast.LENGTH_SHORT).show()
        viewModel.updatePaymentStatusAPI(SharedPrefManager.getStringPreference(Constants.PAYMENT_ID))
    }

    override fun onPaymentError(p0: Int, p1: String?) {
        Toast.makeText(this, "Payment Failed: $p1", Toast.LENGTH_SHORT).show()
    }

    private fun onPaymentStatusUpdated() {
        //Toast.makeText(this, "Payment status successfully updated!", Toast.LENGTH_SHORT).show()

        val orderDetails = viewModel.createOrderDetails(
            restaurantName = restaurantName,
            businessId = businessId,
            locationPoint = restaurant?.locationPoint,
            address = restaurant?.address
        )
        SharedPrefManager.setBooleanPreference(Constants.IS_ORDER_PLACED, true)
        SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT_ORDER_DETAILS, orderDetails)

        /* val intent = Intent(this, HomeActivity::class.java).apply {
             flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
             putExtra("ORDER_DETAILS", orderDetails)
         }
         startActivity(intent)*/

        finish()  // Or handle navigation
    }
}