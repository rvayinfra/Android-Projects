package com.example.restaurantapp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.restaurantapp.components.HomeTopBar
import com.example.restaurantapp.utils.Constants
import com.example.restaurantapp.utils.Session
import com.example.restaurantapp.utils.SharedPrefManager
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color

@Composable
fun MainScaffold(
    navController: NavController,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val businessId = SharedPrefManager.getStringPreference(Constants.BUSINESS_ID)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.Black
            ) {
                DrawerHeader("Menu")

                DrawerItem("Home") {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Home.route) {
                        popUpTo("mainRoot")
                        launchSingleTop = true
                    }
                }

                DrawerItem("MenuItems") {
                    scope.launch { drawerState.close() }
                    navController.navigate(
                        Screen.MenuHome.createRoute(businessId ?: "", false)
                    )
                }

                DrawerItem("Billing") {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Billing.route)
                }

                DrawerItem("Profile") {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Profile.createRoute(businessId ?: ""))
                }

                DrawerItem("Logout") {
                    scope.launch { drawerState.close() }
                    Session.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo("mainRoot") { inclusive = true }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                HomeTopBar(
                    title = getTitle(navController),
                    showMenuIcon = true,
                    onMenuClick = {
                        scope.launch {
                            if (drawerState.isClosed) drawerState.open()
                            else drawerState.close()
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                content() // ✅ Screen content here
            }
        }
    }
}

@Composable
fun getTitle(navController: NavController): String {
    val backStackEntry by navController.currentBackStackEntryAsState()
    return when (backStackEntry?.destination?.route) {
        Screen.Home.route -> "Orders"
        Screen.MenuHome.route -> "Menu"
        Screen.Billing.route -> "Billing"
        Screen.Profile.route -> "Profile"
        else -> ""
    }
}