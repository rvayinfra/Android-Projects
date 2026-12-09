package com.example.mapapplication.ui.activities.jetpackUI.screens.restaurant

import android.widget.Toast
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.ui.activities.MainActivity
import com.example.mapapplication.ui.activities.jetpackUI.screens.CartScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.CouponScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.HomeScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.SearchScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.payment.PaymentConfirmation
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.ObserveLiveData
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.utility.findActivity
import com.example.mapapplication.viewmodel.RestaurantViewModel
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import org.json.JSONObject

/*
 * The restaurant flow (restaurant home, search, cart, coupon), moved from the old
 * RestaurantActivity. It is a nested graph with one RestaurantViewModel per visit,
 * scoped to the graph entry, as the old activity created a new one each time.
 * Route names inside are unchanged because the screens navigate with them.
 */
object RestaurantRoutes {
    const val GRAPH = "restaurant"
    const val HOME = "home"
    const val SEARCH = "search"
    const val CART = "cart"
    const val COUPON = "coupon"

    /** Key under which the tapped restaurant is handed over (the old "RESTAURANT" extra). */
    const val ARG_RESTAURANT = "RESTAURANT"
}

/**
 * Same as RestaurantActivity.onCreate before showing the screens: save the business
 * id and the selected restaurant, hand the restaurant over, then open the flow.
 */
fun NavController.openRestaurant(restaurant: RecyclerData) {
    SharedPrefManager.setStringPreference(Constants.BUSINESS_ID, restaurant.id.toString())
    SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT, restaurant)
    currentBackStackEntry?.savedStateHandle?.set(RestaurantRoutes.ARG_RESTAURANT, restaurant)
    navigate(RestaurantRoutes.GRAPH)
}

/** [openerRoute] is the screen that opens the flow (Home); the restaurant is read from it. */
fun NavGraphBuilder.restaurantGraph(navController: NavController, openerRoute: String) {
    navigation(startDestination = RestaurantRoutes.HOME, route = RestaurantRoutes.GRAPH) {
        composable(RestaurantRoutes.HOME) { entry ->
            val restaurant = restaurantOf(navController, openerRoute)
            val viewModel = restaurantViewModel(navController, entry)
            MaterialTheme {
                HomeScreen(
                    businessId = restaurant?.id.toString(),
                    restaurantNameParam = restaurant?.name.toString(),
                    navController = navController,
                    viewModel = viewModel,
                    restaurant = restaurant
                )
            }
        }
        composable(RestaurantRoutes.SEARCH) { entry ->
            val viewModel = restaurantViewModel(navController, entry)
            MaterialTheme { SearchScreen(viewModel = viewModel, navController = navController) }
        }
        composable(RestaurantRoutes.CART) { entry ->
            val restaurant = restaurantOf(navController, openerRoute)
            val viewModel = restaurantViewModel(navController, entry)
            MaterialTheme { CartScreen(viewModel = viewModel, navController = navController, restaurant = restaurant) }
        }
        composable(RestaurantRoutes.COUPON) { entry ->
            val viewModel = restaurantViewModel(navController, entry)
            MaterialTheme { CouponScreen(viewModel = viewModel, navController = navController) }
        }
    }
}

/** True when [entry] is one of the restaurant flow's screens. */
fun isRestaurantScreen(entry: NavBackStackEntry?): Boolean =
    entry?.destination?.parent?.route == RestaurantRoutes.GRAPH

/** The restaurant handed over by [openRestaurant], read from the screen that opened the flow. */
@Composable
private fun restaurantOf(navController: NavController, openerRoute: String): RecyclerData? =
    remember(navController) {
        runCatching { navController.getBackStackEntry(openerRoute) }.getOrNull()
            ?.savedStateHandle?.get<RecyclerData>(RestaurantRoutes.ARG_RESTAURANT)
    }

@Composable
private fun restaurantViewModel(navController: NavController, entry: NavBackStackEntry): RestaurantViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry(RestaurantRoutes.GRAPH) }
    return restaurantViewModel(graphEntry)
}

/**
 * The flow's shared RestaurantViewModel. Built with the application context, as
 * RestaurantActivity did (`MainViewModelFactory(repository, applicationContext)`).
 */
@Composable
private fun restaurantViewModel(graphEntry: NavBackStackEntry): RestaurantViewModel {
    val appContext = LocalContext.current.applicationContext
    val factory = remember(appContext) { MainViewModelFactory(MainRepository(appContext), appContext) }
    return viewModel(viewModelStoreOwner = graphEntry, factory = factory)
}

/**
 * RestaurantActivity's payment work, active while a restaurant screen is shown
 * (it stays active while Razorpay's checkout is open on top):
 *  - startPaymentEvent opens Razorpay checkout with the final total incl. GST
 *  - Razorpay's success/error results arrive in MainActivity and are handled here
 *  - paymentStatusUpdated: true saves the order, closes the restaurant flow (the old
 *    finish()) and hands the payment to [onPaymentConfirmed] for the confirmation
 *    screen; false shows "Failed to update payment status"
 */
@Composable
fun RestaurantPaymentEffect(
    navController: NavController,
    openerRoute: String,
    onPaymentConfirmed: (PaymentConfirmation) -> Unit,
) {
    val graphEntry = remember(navController.currentBackStackEntry) {
        runCatching { navController.getBackStackEntry(RestaurantRoutes.GRAPH) }.getOrNull()
    } ?: return
    val activity = LocalContext.current.findActivity() as MainActivity
    val viewModel = restaurantViewModel(graphEntry)
    val restaurant = restaurantOf(navController, openerRoute)
    val restaurantName = restaurant?.name.toString()
    val businessId = restaurant?.id.toString()
    val currentRestaurant by rememberUpdatedState(restaurant)
    val currentOnPaymentConfirmed by rememberUpdatedState(onPaymentConfirmed)

    // Razorpay's payment id (shown as the Transaction ID) and when the payment succeeded.
    var razorpayPaymentId by rememberSaveable { mutableStateOf<String?>(null) }
    var paidAtMillis by rememberSaveable { mutableLongStateOf(0L) }

    // Old: lifecycleScope.launchWhenStarted { startPaymentEvent.collect { ... } }
    LaunchedEffect(viewModel) {
        activity.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.startPaymentEvent.collect {
                startRazorpayCheckout(activity, restaurantName, viewModel.getFinalTotalWithGST())
            }
        }
    }

    // Old: RestaurantActivity implemented PaymentResultListener.
    DisposableEffect(activity, viewModel) {
        activity.paymentResultListener = object : PaymentResultListener {
            override fun onPaymentSuccess(p0: String?) {
                razorpayPaymentId = p0
                paidAtMillis = System.currentTimeMillis()
                viewModel.updatePaymentStatusAPI(SharedPrefManager.getStringPreference(Constants.PAYMENT_ID))
            }

            override fun onPaymentError(p0: Int, p1: String?) {
                Toast.makeText(activity, "Payment Failed: $p1", Toast.LENGTH_SHORT).show()
            }
        }
        onDispose { activity.paymentResultListener = null }
    }

    ObserveLiveData(viewModel.paymentStatusUpdated) { isSuccess ->
        if (isSuccess) {
            val orderDetails = viewModel.createOrderDetails(
                restaurantName = restaurantName,
                businessId = businessId,
                locationPoint = currentRestaurant?.locationPoint,
                address = currentRestaurant?.address
            )
            SharedPrefManager.setBooleanPreference(Constants.IS_ORDER_PLACED, true)
            SharedPrefManager.setObjectPreference(Constants.SELECTED_RESTAURANT_ORDER_DETAILS, orderDetails)
            val confirmation = PaymentConfirmation(
                orderNumber = orderDetails.orderId,
                amount = orderDetails.totalAmount,
                paymentMethod = null, // TODO: not sent by the backend yet
                transactionId = razorpayPaymentId,
                paidAtMillis = paidAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
            )
            // Old finish(): close the flow (clears cart and checkout), then show the confirmation.
            // Back to Home from there returns to the map, which restores the active order.
            navController.popBackStack(RestaurantRoutes.GRAPH, inclusive = true)
            currentOnPaymentConfirmed(confirmation)
        } else {
            Toast.makeText(activity, "Failed to update payment status", Toast.LENGTH_SHORT).show()
        }
    }
}

/** Same as RestaurantActivity.startRazorpayCheckout. */
private fun startRazorpayCheckout(activity: MainActivity, restaurantName: String, amount: Double) {
    val checkout = Checkout()
    checkout.setKeyID("rzp_test_LXyNvn08TIIQD1") // Get from Razorpay Dashboard

    try {
        val options = JSONObject()
        options.put("name", restaurantName)
        options.put("description", "Food Order")
        options.put("currency", "INR")
        options.put("order_id", SharedPrefManager.getStringPreference(Constants.PAYMENT_ID))
        options.put("amount", (amount * 100).toInt()) // Razorpay works in paise

        val prefill = JSONObject()
        prefill.put("email", "user@example.com") // optionally fetch from user
        prefill.put("contact", "9876543210")

        options.put("prefill", prefill)

        checkout.open(activity, options)

    } catch (e: Exception) {
        Toast.makeText(activity, "Error in payment: ${e.message}", Toast.LENGTH_LONG).show()
        e.printStackTrace()
    }
}
