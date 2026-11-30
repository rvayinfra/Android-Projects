package com.example.mapapplication.ui.activities.jetpackUI.screens.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavHostController
import com.example.mapapplication.components.HomeWithDrawer
import com.example.mapapplication.ui.activities.RestaurantActivity
import com.example.mapapplication.ui.activities.jetpackUI.screens.OrdersScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.auth.rememberAppViewModelFactory
import com.example.mapapplication.utility.findActivity
import com.example.mapapplication.viewmodel.HomeViewModel1
import com.example.mapapplication.viewmodel.OrdersViewModel1

/*
 * Home (map + drawer) and Orders, moved from the old MapActivity.
 *
 * The ViewModels stay scoped to the activity, exactly as MapActivity created them
 * with ViewModelProvider(this, ...). The map screens are wrapped in a plain
 * MaterialTheme because MapActivity did not use AppTheme (keeps their colors).
 */

@Composable
private fun hostActivity(): ComponentActivity = LocalContext.current.findActivity() as ComponentActivity

@Composable
fun homeViewModel(): HomeViewModel1 =
    viewModel(viewModelStoreOwner = hostActivity(), factory = rememberAppViewModelFactory())

@Composable
fun HomeRoute(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel = homeViewModel()
    MaterialTheme {
        HomeWithDrawer(
            viewModel = viewModel,
            navController = navController,
            onRestaurantClick = { restaurant ->
                // RestaurantActivity is still separate until Phase 3.
                val intent = Intent(context, RestaurantActivity::class.java)
                intent.putExtra("RESTAURANT", restaurant)
                context.startActivity(intent)
            }
        )
    }
}

@Composable
fun OrdersRoute(onBack: () -> Unit) {
    val ordersViewModel: OrdersViewModel1 =
        viewModel(viewModelStoreOwner = hostActivity(), factory = rememberAppViewModelFactory())
    MaterialTheme {
        OrdersScreen(viewModel = ordersViewModel, onBack = onBack)
    }
}

/**
 * MapActivity's onResume/onPause, kept while the home screen is in the back stack
 * (also while Orders is on top, as Orders was inside MapActivity):
 *  - resume: register the ETA receiver, restoreActiveOrderIfAny(), startMapSession()
 *  - pause:  unregister the receiver, stopMapSession()
 * It follows the activity lifecycle, so opening RestaurantActivity pauses the map
 * session and coming back resumes it, as before.
 */
@Composable
fun MapSessionEffect() {
    val activity = hostActivity()
    val viewModel = homeViewModel()

    DisposableEffect(activity, viewModel) {
        val etaReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val eta = intent?.getStringExtra("ETA") ?: return
                val distance = intent.getStringExtra("DISTANCE") ?: return
                viewModel.updateEtaDistance(eta = eta, distance = distance)
            }
        }
        val broadcasts = LocalBroadcastManager.getInstance(activity)
        var active = false

        fun resume() {
            if (active) return
            active = true
            broadcasts.registerReceiver(etaReceiver, IntentFilter("ETA_UPDATE"))
            viewModel.restoreActiveOrderIfAny()
            viewModel.startMapSession()
        }

        fun pause() {
            if (!active) return
            active = false
            broadcasts.unregisterReceiver(etaReceiver)
            viewModel.stopMapSession()
        }

        // Added while the activity is already resumed, this immediately receives ON_RESUME,
        // like MapActivity's first onResume().
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> resume()
                Lifecycle.Event.ON_PAUSE -> pause()
                else -> Unit
            }
        }
        activity.lifecycle.addObserver(observer)

        onDispose {
            activity.lifecycle.removeObserver(observer)
            pause()
        }
    }
}
