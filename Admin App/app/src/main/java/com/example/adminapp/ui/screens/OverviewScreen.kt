package com.example.adminapp.ui.screens

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.BusinessOverviewContent
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.components.getSkeletonBusiness
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.OverviewUiState
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.ui.theme.appThemeColor
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.viewmodel.IHomeViewModel
import com.example.adminapp.viewmodel.IOverviewViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun OverViewScreen(
    navController: NavController,
    viewModel: IOverviewViewModel,
    //homeViewModel: IHomeViewModel,
    businessId: String,
    source: OverviewSource
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchOverviewDetails(businessId)
    }

    LaunchedEffect(uiState.isAcceptSuccess, uiState.isAcceptError) {
        if (uiState.isAcceptSuccess) {
            Toast.makeText(context, uiState.responseMessage ?: "Accepted Successfully", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
            }
            viewModel.resetAcceptFlags()
        } else if (uiState.isAcceptError) {
            Toast.makeText(context, uiState.responseMessage ?: "Something went wrong", Toast.LENGTH_SHORT).show()
            viewModel.resetAcceptFlags()
        }
    }
    LaunchedEffect(uiState.isDeclineSuccess) {
        if (uiState.isDeclineSuccess) {
            Toast.makeText(context, "Declined", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
            }
            viewModel.resetAcceptFlags()
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Overview",
                showBackButton = true,
                titleStyle = MaterialTheme.typography.titleLarge,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            when (source) {
                OverviewSource.FACILITIES_SCREEN -> {
                    PrimaryButton(
                        text = "Confirm",
                        onClick = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                           /* coroutineScope.launch {
                                delay(500)
                                //navController.popBackStack(Screen.Home.route, false)
                                 navController.navigate(Screen.Home.route) {
                                     popUpTo(Screen.Home.route) { inclusive = true }
                                 }
                            }*/
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }

                OverviewSource.HOME_SCREEN -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PrimaryButton(
                            text = "Accept",
                            onClick = { viewModel.acceptBusiness(businessId) },
                            modifier = Modifier.weight(1f),
                            containerColor = Color.Green,
                            contentColor = Color.White
                        )
                        PrimaryButton(
                            text = "Decline",
                            onClick = { viewModel.declineBusiness(businessId) },
                            modifier = Modifier.weight(1f),
                            containerColor = Color.Red,
                            contentColor = Color.White
                        )
                    }
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.isLoading) {
                // Full-screen loading indicator
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Main content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VeryLightGrey)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    uiState.business?.let { business ->
                        BusinessOverviewContent(business = business)
                    }
                }
            }
        }
    }
}

class PreviewIOverviewViewModel(isLoading: Boolean = false) : IOverviewViewModel {
    override val uiState: StateFlow<OverviewUiState> =
        MutableStateFlow(
            OverviewUiState(
                business = getSkeletonBusiness(),
                isLoading = isLoading
            )
        )

    override fun fetchOverviewDetails(businessId: String) {}

    override fun acceptBusiness(businessId: String) {}

    override fun declineBusiness(businessId: String) {}
    override fun resetAcceptFlags() {}

}
@Preview
@Composable
fun PreviewOverViewFacilitiesScreen() {
    OverViewScreen(
        navController = rememberNavController(),
        viewModel = PreviewIOverviewViewModel(),
        businessId = "dsfgfdssf23",
        source = OverviewSource.FACILITIES_SCREEN,
        //homeViewModel = PreviewIHomeViewModel(),
    )
}

@Preview
@Composable
fun PreviewOverViewHomeScreen() {
    OverViewScreen(
        navController = rememberNavController(),
        viewModel = PreviewIOverviewViewModel(),
        businessId = "dsfgfdssf23",
        source = OverviewSource.HOME_SCREEN,
       // homeViewModel = PreviewIHomeViewModel(),
    )
}
@Preview
@Composable
fun PreviewOverViewLoading() {
    OverViewScreen(
        navController = rememberNavController(),
        viewModel = PreviewIOverviewViewModel(isLoading = true),
        businessId = "dsfgfdssf23",
        source = OverviewSource.HOME_SCREEN,
       // homeViewModel = PreviewIHomeViewModel(),
    )
}