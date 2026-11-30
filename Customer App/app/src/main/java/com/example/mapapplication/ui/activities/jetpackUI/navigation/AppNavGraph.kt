package com.example.mapapplication.ui.activities.jetpackUI.navigation

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.mapapplication.ui.activities.jetpackUI.screens.home.HomeRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.home.MapSessionEffect
import com.example.mapapplication.ui.activities.jetpackUI.screens.home.OrdersRoute
import com.example.mapapplication.utility.findActivity

/** Routes of the single-activity graph. Phase 3 adds the restaurant routes here. */
object AppRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"

    const val OTP_ARG_MOBILE = "mobile"
    const val OTP = "otp?$OTP_ARG_MOBILE={$OTP_ARG_MOBILE}"
    fun otp(mobileNumber: String) = "otp?$OTP_ARG_MOBILE=$mobileNumber"

    // Former MapActivity. Names kept: HomeWithDrawer navigates to "orders".
    const val HOME = "home_root"
    const val ORDERS = "orders"

    /** Screens of the former MapActivity; while one is shown, Home is in the back stack. */
    val mapScreens = setOf(HOME, ORDERS)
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
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val onMapScreens = currentRoute in AppRoutes.mapScreens

    SystemBarsForRoute(onMapScreens)

    // The old MapActivity onResume/onPause work (ETA receiver, map session) while Home is in the stack.
    if (onMapScreens) MapSessionEffect()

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
            HomeRoute(navController = navController)
        }

        composable(AppRoutes.ORDERS) {
            OrdersRoute(onBack = { navController.popBackStack() })
        }
    }
}

/**
 * Auth screens are always light, so they force dark status/nav bar icons.
 * Map screens use the default style (icons follow light/dark mode), as MapActivity had.
 */
@Composable
private fun SystemBarsForRoute(onMapScreens: Boolean) {
    val activity = LocalContext.current.findActivity() as ComponentActivity
    LaunchedEffect(onMapScreens) {
        if (onMapScreens) {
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
