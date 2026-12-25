package com.example.mapapplication.ui.activities.jetpackUI.navigation

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.LoginRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.OtpRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.SignUpRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.SplashRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.home.AccountRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.home.HomeRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.home.MapSessionEffect
import com.example.mapapplication.ui.activities.jetpackUI.screens.home.OrdersRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.payment.PaymentConfirmation
import com.example.mapapplication.ui.activities.jetpackUI.screens.payment.PaymentConfirmationScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.restaurant.RestaurantPaymentEffect
import com.example.mapapplication.ui.activities.jetpackUI.screens.restaurant.isRestaurantScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.restaurant.openRestaurant
import com.example.mapapplication.ui.activities.jetpackUI.screens.restaurant.restaurantGraph
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.utility.findActivity

/** Routes of the single-activity graph. The restaurant flow's routes are in RestaurantRoutes. */
object AppRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"

    const val OTP_ARG_MOBILE = "mobile"
    const val OTP = "otp?$OTP_ARG_MOBILE={$OTP_ARG_MOBILE}"
    fun otp(mobileNumber: String) = "otp?$OTP_ARG_MOBILE=$mobileNumber"

    // Former MapActivity. Names kept.
    const val HOME = "home_root"
    const val ORDERS = "orders"

    /** Opened from the map's profile button. */
    const val ACCOUNT = "account"

    /** Shown over Home after a successful payment; its data is handed over under [ARG_PAYMENT]. */
    const val PAYMENT_CONFIRMED = "payment_confirmed"
    const val ARG_PAYMENT = "PAYMENT_CONFIRMATION"

    /** Home and the screens opened over it; while one is shown, the map session keeps running. */
    val mapScreens = setOf(HOME, ACCOUNT, ORDERS)
}

/**
 * App navigation. Back-stack handling matches the old activities, which each
 * called finish() before opening the next one: every step removes the previous
 * screen, so Back exits the app from Login, SignUp and Home, as before. From OTP,
 * Back (and "Change") returns to Login. Orders goes back to Home.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    val currentEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = currentEntry?.destination?.route
    val onMapScreens = currentRoute in AppRoutes.mapScreens
    val onRestaurantScreens = isRestaurantScreen(currentEntry)

    // Account has an amber header on a white page, so it uses dark bar icons like the auth screens
    SystemBarsForRoute(
        defaultBars = (onMapScreens && currentRoute != AppRoutes.ACCOUNT) || onRestaurantScreens
    )

    // The old MapActivity onResume/onPause work (ETA receiver, map session) while a map screen is shown.
    if (onMapScreens) MapSessionEffect()

    // The old RestaurantActivity payment work (Razorpay checkout and result) while a restaurant screen is shown.
    // After a successful payment the flow is closed (Home is current again) and the
    // confirmation opens over Home, so Back to Home and system Back both return to the map.
    if (onRestaurantScreens) RestaurantPaymentEffect(
        navController,
        openerRoute = AppRoutes.HOME,
        onPaymentConfirmed = { confirmation ->
            navController.currentBackStackEntry?.savedStateHandle?.set(AppRoutes.ARG_PAYMENT, confirmation)
            navController.navigate(AppRoutes.PAYMENT_CONFIRMED) { launchSingleTop = true }
        }
    )

    NavHost(navController = navController, startDestination = AppRoutes.SPLASH) {

        composable(AppRoutes.SPLASH) {
            SplashRoute(
                onLoggedIn = { navController.navigateAndRemove(AppRoutes.HOME, AppRoutes.SPLASH) },
                onNotLoggedIn = { navController.navigateAndRemove(AppRoutes.LOGIN, AppRoutes.SPLASH) }
            )
        }

        composable(AppRoutes.LOGIN) {
            LoginRoute(
                onLoginSuccess = { mobile ->
                    navController.navigateAndRemove(AppRoutes.otp(mobile), AppRoutes.LOGIN)
                },
                onCreateAccount = { navController.navigateAndRemove(AppRoutes.SIGN_UP, AppRoutes.LOGIN) }
            )
        }

        composable(AppRoutes.SIGN_UP) {
            SignUpRoute(
                onSignUpSuccess = { mobile ->
                    navController.navigateAndRemove(AppRoutes.otp(mobile), AppRoutes.SIGN_UP)
                }
            )
        }

        composable(
            route = AppRoutes.OTP,
            arguments = listOf(navArgument(AppRoutes.OTP_ARG_MOBILE) {
                type = NavType.StringType
                defaultValue = ""
            })
        ) { entry ->
            OtpRoute(
                mobileNumber = entry.arguments?.getString(AppRoutes.OTP_ARG_MOBILE).orEmpty(),
                onVerified = { navController.navigateAndRemove(AppRoutes.HOME, AppRoutes.OTP) },
                onChangeNumber = { navController.navigateAndRemove(AppRoutes.LOGIN, AppRoutes.OTP) }
            )
        }

        composable(AppRoutes.HOME) {
            HomeRoute(
                onRestaurantClick = { restaurant -> navController.openRestaurant(restaurant) },
                onProfileClick = { navController.navigate(AppRoutes.ACCOUNT) { launchSingleTop = true } }
            )
        }

        composable(AppRoutes.ACCOUNT) {
            AccountRoute(
                onBack = { navController.popBackStack() },
                onMyOrders = { navController.navigate(AppRoutes.ORDERS) { launchSingleTop = true } },
                // Forget the session and start again at Login, with nothing to go Back to
                onLogOut = {
                    SharedPrefManager.clearAllPreferences()
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoutes.ORDERS) {
            OrdersRoute(onBack = { navController.popBackStack() })
        }

        composable(AppRoutes.PAYMENT_CONFIRMED) {
            val confirmation = remember {
                navController.previousBackStackEntry?.savedStateHandle
                    ?.get<PaymentConfirmation>(AppRoutes.ARG_PAYMENT)
            }
            if (confirmation == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                PaymentConfirmationScreen(
                    confirmation = confirmation,
                    onBackToHome = { navController.popBackStack(AppRoutes.HOME, inclusive = false) }
                )
            }
        }

        // Restaurant home, search, cart, coupon (former RestaurantActivity). Back from its
        // first screen returns to the map, as finishing RestaurantActivity did.
        restaurantGraph(navController, openerRoute = AppRoutes.HOME)
    }
}

/**
 * Auth screens are always light, so they force dark status/nav bar icons.
 * Map and restaurant screens use the default style (icons follow light/dark mode),
 * as MapActivity and RestaurantActivity had.
 */
@Composable
private fun SystemBarsForRoute(defaultBars: Boolean) {
    val activity = LocalContext.current.findActivity() as ComponentActivity
    LaunchedEffect(defaultBars) {
        if (defaultBars) {
            activity.enableEdgeToEdge()
        } else {
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            )
        }
    }
}

/** Navigate to [route] and drop [current] from the back stack (old `startActivity + finish()`). */
private fun NavHostController.navigateAndRemove(route: String, current: String) {
    navigate(route) {
        popUpTo(current) { inclusive = true }
        launchSingleTop = true
    }
}
