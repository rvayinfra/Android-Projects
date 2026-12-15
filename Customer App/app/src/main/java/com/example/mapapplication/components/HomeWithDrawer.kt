package com.example.mapapplication.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.activities.jetpackUI.screens.MapHomeScreen
import com.example.mapapplication.viewmodel.HomeViewModel1
import kotlinx.coroutines.launch

@Composable
fun HomeWithDrawer(
    viewModel: HomeViewModel1,
    navController: NavHostController,
    onRestaurantClick: (RecyclerData) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {

            ModalDrawerSheet(drawerContainerColor = AppColors.Brand) {

                Text(
                    text = "Menu",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )

                // Orders
                NavigationDrawerItem(
                    label = { Text("Orders") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("orders")
                        // 👉 Open old OrdersActivity
                      /*  context.startActivity(
                            Intent(context, OrdersActivity::class.java)
                        )*/
                    }
                )

                // Logout
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }

                        // TODO: logout logic
                    }
                )
            }
        }
    ) {
        MapHomeScreen(
            viewModel = viewModel,
            onRestaurantClick = onRestaurantClick,
            onMenuClick = {
                scope.launch { drawerState.open() }
            }
        )
    }
}