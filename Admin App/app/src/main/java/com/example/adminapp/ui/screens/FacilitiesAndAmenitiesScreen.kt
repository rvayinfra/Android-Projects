package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.adminapp.components.DropdownSelector
import com.example.adminapp.components.FacilityCheckbox
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.viewmodel.IFacilitiesViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.FacilitiesUiState
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.utils.extensions.toggleYesNo
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun FacilitiesAndAmenitiesScreen(
    navController: NavController,
    viewModel: IFacilitiesViewModel,
    businessId: String
) {
    val context = LocalContext.current
    val uiState by viewModel.facilitiesUiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Submitted Successfully!", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.RestaurantTimings.createRoute(businessId, TimingsScreenMode.ONBOARDING)){
                launchSingleTop = true
            }
            viewModel.markSuccessHandled()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Facilities and Amenities",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!uiState.errorMessage.isNullOrEmpty()) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = Color.Red,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                PrimaryButton(
                    text = "Submit",
                    onClick = { viewModel.submitFacilities(businessId) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(VeryLightGrey)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
           /* FacilityCheckbox("Kitchen Hygiene", uiState.kitchenHygiene) {
                viewModel.updateFacility { it.copy(kitchenHygiene = it.kitchenHygiene.toggleYesNo()) }
            }*/

            FacilityCheckbox("Air Conditioning (A/C)", uiState.airConditioning) {
                viewModel.updateFacility { it.copy(airConditioning = it.airConditioning.toggleYesNo()) }
            }

            FacilityCheckbox("Purified Water", uiState.purifiedWater) {
                viewModel.updateFacility { it.copy(purifiedWater = it.purifiedWater.toggleYesNo()) }
            }

            DropdownSelector("Kitchen Hygiene", uiState.kitchenHygiene, TextOptions.options) { selected ->
                viewModel.updateFacility { it.copy(kitchenHygiene = selected) }
            }

            DropdownSelector("Seating Capacity", uiState.seatingCapacity, NumbersOptions.options) { selected ->
                viewModel.updateFacility { it.copy(seatingCapacity = selected) }
            }

            DropdownSelector("Restaurant Cleanliness", uiState.restaurantCleanliness, TextOptions.options) { selected ->
                viewModel.updateFacility { it.copy(restaurantCleanliness = selected) }
            }

            DropdownSelector("Car Parking Capacity", uiState.carParkingCapacity, NumbersOptions.options) { selected ->
                viewModel.updateFacility { it.copy(carParkingCapacity = selected) }
            }

            DropdownSelector("Restroom Cleanliness", uiState.restroomCleanliness, TextOptions.options) { selected ->
                viewModel.updateFacility { it.copy(restroomCleanliness = selected) }
            }

            DropdownSelector("Restaurant Ambiance", uiState.restaurantAmbiance, TextOptions.options) { selected ->
                viewModel.updateFacility { it.copy(restaurantAmbiance = selected) }
            }
        }
    }
}

object SeatingOptions {
    val options = listOf("1-5", "6-10", "10-15", "15Above")
}

object CleanlinessOptions {
    val options = listOf("Poor", "Average", "Good", "VeryGood", "Excellent")
}

object ParkingOptions {
    val options = listOf("None", "1-5", "6-10", "10-15", "15Above")
}

object RestroomOptions {
    val options = listOf("Poor", "Average", "Good", "VeryGood", "Excellent")
}

object AmbianceOptions {
    val options = listOf("Poor", "Average", "Good", "VeryGood", "Excellent")
}

object NumbersOptions {
    val options = listOf("1-5", "6-10", "10-15", "15Above")
}
object TextOptions {
    val options = listOf("Poor", "Average", "Good", "VeryGood", "Excellent")
}
class PreviewIFacilitiesViewModel : IFacilitiesViewModel{
    override val facilitiesUiState: MutableStateFlow<FacilitiesUiState> =
        MutableStateFlow(FacilitiesUiState())

    override fun updateFacility(update: (FacilitiesUiState) -> FacilitiesUiState) {}

    override fun submitFacilities(businessId: String) {}

    override fun markSuccessHandled() {}

}
@Preview
@Composable
fun PreviewFacilitiesAndAmenities(){
    FacilitiesAndAmenitiesScreen(
        navController = rememberNavController(),
        viewModel = PreviewIFacilitiesViewModel(),
        businessId = "2ghfghewhgew"
    )
}