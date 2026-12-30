package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandFormScreen
import com.example.adminapp.components.FormTextField
import com.example.adminapp.components.PhoneNumberTransformation
import com.example.adminapp.components.keepAboveKeyboard
import com.example.adminapp.model.data.OwnerDetails
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.OnBoardingUIState
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.utils.Validation
import com.example.adminapp.viewmodel.IOwnerDetailsViewModelInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun OwnerDetailsScreen(
    navController: NavController,
    viewModel: IOwnerDetailsViewModelInterface
) {

    val context = LocalContext.current
    val savedOwner by viewModel.ownerDetails.collectAsState()
    val owner = savedOwner ?: OwnerDetails()
    val onboardingState by viewModel.onboardingUiState.collectAsState()

    val isPhoneValid = Validation.isMobile(owner.phone)
    val isEmailValid = Validation.isEmail(owner.email)

    // Which field is being typed in: its error waits until the user moves on.
    var isPhoneFocused by remember { mutableStateOf(false) }
    var isEmailFocused by remember { mutableStateOf(false) }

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

    BrandFormScreen(
        heading = "Owner Details",
        subtitle = "Fill in the restaurant owner details accurately.",
        onBack = { navController.popBackStack() }
    ) {
        FormTextField(
            label = "Owner Name",
            value = owner.name,
            onValueChange = { viewModel.updateOwnerDetails(owner.copy(name = it)) },
            placeholder = "Enter Owner Name",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            )
        )
        Spacer(Modifier.height(12.dp))

        Column(modifier = Modifier.keepAboveKeyboard()) {
            FormTextField(
                label = "Owner Phone Number",
                value = owner.phone,
                onValueChange = {
                    val digits = it.filter { char -> char.isDigit() }
                        .take(Validation.MOBILE_LENGTH)
                    viewModel.updateOwnerDetails(owner.copy(phone = digits))
                },
                placeholder = "Enter Phone Number",
                error = if (owner.phone.isNotEmpty() && !isPhoneValid && !isPhoneFocused) {
                    "Enter a 10 digit phone number"
                } else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                visualTransformation = PhoneNumberTransformation,
                modifier = Modifier.onFocusChanged { isPhoneFocused = it.hasFocus }
            )
            Spacer(Modifier.height(12.dp))
            FormTextField(
                label = "Owner Email ID",
                value = owner.email,
                onValueChange = {
                    viewModel.updateOwnerDetails(owner.copy(email = it.trim()))
                },
                placeholder = "Enter Email ID",
                error = if (owner.email.isNotEmpty() && !isEmailValid && !isEmailFocused) {
                    "Enter a valid Email ID"
                } else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.onFocusChanged { isEmailFocused = it.hasFocus }
            )

            Spacer(Modifier.height(30.dp))
            BrandButton(
                text = "Proceed",
                enabled = owner.name.isNotBlank() && isPhoneValid && isEmailValid,
                loading = onboardingState.isLoading,
                onClick = { viewModel.onBoardRestaurantAPI() }
            )
            onboardingState.errorMessage?.let {
                Text(
                    text = it,
                    style = ErrorText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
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