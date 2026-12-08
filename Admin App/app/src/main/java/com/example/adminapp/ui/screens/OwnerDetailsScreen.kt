package com.example.adminapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.LabeledEditTextField
import com.example.adminapp.components.LabeledText
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.model.data.OwnerDetails
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.OnBoardingUIState
import com.example.adminapp.ui.theme.PurpleGrey80
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.viewmodel.IOwnerDetailsViewModelInterface
import com.example.adminapp.viewmodel.RestaurantDetailsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDetailsScreen(
    navController: NavController,
    viewModel: IOwnerDetailsViewModelInterface
) {

    val context = LocalContext.current
    val ownerDetails by viewModel.ownerDetails.collectAsState()
    val onboardingState by  viewModel.onboardingUiState.collectAsState()
    val isOwnerDetailsFilled = ownerDetails?.name?.isNotBlank() == true &&
            ownerDetails?.phone?.isNotBlank() == true &&
            ownerDetails?.email?.isNotBlank() == true

    LaunchedEffect(onboardingState.isSuccess, onboardingState.successHandled) {
        if (onboardingState.isSuccess && !onboardingState.successHandled) {
            onboardingState.businessId?.let { id ->
                navController.navigate(Screen.LicenceUpload.createRoute(id)){
                    launchSingleTop = true
                }
            }
            viewModel.markOnboardingSuccessHandled()
           // navController.navigate("license_upload")
        }
    }

    LaunchedEffect(onboardingState.errorMessage) {
        onboardingState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(VeryLightGrey)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LabeledText(
                    text = "Owner Details",
                    style = MaterialTheme.typography.titleLarge,
                )
                LabeledText(
                    text = "Fill in the restaurant owner details accurately",
                    style = MaterialTheme.typography.bodyMedium
                )
                LabeledEditTextField(
                    value = ownerDetails?.name ?: "",
                    onValueChange = {
                        viewModel.updateOwnerDetails(ownerDetails?.copy(name = it))
                    },
                    label = "Owner Name"
                )
                LabeledEditTextField(
                    value = ownerDetails?.phone ?: "",
                    onValueChange = {
                        val filtered = it.filter { char -> char.isDigit() }.take(10)
                        viewModel.updateOwnerDetails(ownerDetails?.copy(phone = filtered))
                    },
                    label = "Owner Phone No.",
                    keyboardType = KeyboardType.Phone
                )
                LabeledEditTextField(
                    value = ownerDetails?.email ?: "",
                    onValueChange = {
                        viewModel.updateOwnerDetails(ownerDetails?.copy(email = it))
                    },
                    label = "Owner Email Id",
                )

                onboardingState.errorMessage?.let {
                    Text(text = it, color = Color.Red, style = MaterialTheme.typography.bodyMedium)
                }

                AnimatedVisibility(visible = isOwnerDetailsFilled) {
                    PrimaryButton(
                        text = "Submit",
                        isLoading = onboardingState.isLoading,
                        onClick = {
                            viewModel.onBoardRestaurantAPI()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                    )
                }
            }
        }
    }
}
class PreviewIOwnerDetailsViewModelInterface : IOwnerDetailsViewModelInterface{
    override val ownerDetails: MutableStateFlow<OwnerDetails?> =
        MutableStateFlow(getPreviewOwnerDetails())
    override val onboardingUiState: StateFlow<OnBoardingUIState> =
        MutableStateFlow(OnBoardingUIState(isLoading = true))

    override fun updateOwnerDetails(updated: OwnerDetails?) {}
    override fun onBoardRestaurantAPI() {}
    override fun markOnboardingSuccessHandled() {}

}

fun getPreviewOwnerDetails() : OwnerDetails{
    return OwnerDetails(
        name = "Adams",
        phone = "9876543210",
        email = "test@gmail.com"
    )
}
@Preview
@Composable
fun PreviewOwnerDetailsScreen(){
    OwnerDetailsScreen(
        navController = rememberNavController(),
        viewModel = PreviewIOwnerDetailsViewModelInterface()
    )
}