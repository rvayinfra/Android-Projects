package com.example.mapapplication.ui.activities.jetpackUI.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.LoginRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.OtpRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.SignUpRoute
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.SplashRoute

/** Routes of the single-activity graph. Later phases add the home/restaurant routes here. */
object AppRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"

    const val OTP_ARG_MOBILE = "mobile"
    const val OTP = "otp?$OTP_ARG_MOBILE={$OTP_ARG_MOBILE}"
    fun otp(mobileNumber: String) = "otp?$OTP_ARG_MOBILE=$mobileNumber"
}

/**
 * App navigation. Back-stack handling matches the old activities, which each
 * called finish() before opening the next one: every step removes the previous
 * screen, so Back exits the app from Login and SignUp, as before. From OTP, Back
 * (and "Change") now returns to Login, as the new design has a back button.
 *
 * MapActivity is still a separate activity (until Phase 2), so reaching it is a callback.
 */
@Composable
fun AppNavGraph(
    onOpenMapFromSplash: () -> Unit,
    onOpenMapAfterOtp: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = AppRoutes.SPLASH) {

        composable(AppRoutes.SPLASH) {
            SplashRoute(
                onLoggedIn = onOpenMapFromSplash,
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
                onVerified = onOpenMapAfterOtp,
                onChangeNumber = { navController.navigateAndRemove(AppRoutes.LOGIN, AppRoutes.OTP) }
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
