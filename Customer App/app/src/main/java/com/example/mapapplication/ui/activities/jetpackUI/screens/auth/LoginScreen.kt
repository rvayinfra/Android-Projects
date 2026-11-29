package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapapplication.R
import com.example.mapapplication.components.common.AppPrimaryButton
import com.example.mapapplication.components.common.AppTextField
import com.example.mapapplication.components.common.FieldError
import com.example.mapapplication.components.common.LoadingOverlay
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.ObserveLiveData
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.LoginViewModel

/**
 * Same logic as the old LoginActivity: on a successful login response, save the
 * mobile number, user id and device id, then continue to OTP.
 */
@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onCreateAccount: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = rememberAppViewModelFactory()),
) {
    val mobileNumber by viewModel.mobileNumber.observeAsState("")
    val mobileErrorVisible by viewModel.mobileErrorVisible.observeAsState(false)
    val loading by viewModel.loading.observeAsState(false)
    val serverErrorMessage by viewModel.serverErrorMessage.observeAsState(null)

    ObserveLiveData(viewModel.loginResponse) { response ->
        response ?: return@ObserveLiveData
        SharedPrefManager.setStringPreference(Constants.MOBILE_NUMBER, viewModel.mobileNumber.value)
        SharedPrefManager.setStringPreference(Constants.USER_ID, response.customerSignInResponse?.userId)
        SharedPrefManager.setStringPreference(Constants.DEVICE_ID, response.customerSignInResponse?.deviceId)
        onLoginSuccess()
    }

    LoginScreen(
        mobileNumber = mobileNumber ?: "",
        onMobileNumberChange = { viewModel.mobileNumber.value = it },
        mobileErrorVisible = mobileErrorVisible,
        mobileErrorMessage = serverErrorMessage,
        loading = loading,
        onLoginClick = viewModel::onLoginClicked,
        onCreateAccountClick = onCreateAccount,
    )
}

@Composable
fun LoginScreen(
    mobileNumber: String,
    onMobileNumberChange: (String) -> Unit,
    mobileErrorVisible: Boolean,
    loading: Boolean,
    onLoginClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    mobileErrorMessage: String? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(80.dp))
            Text(
                text = "Login",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                AppTextField(
                    value = mobileNumber,
                    onValueChange = onMobileNumberChange,
                    hint = stringResource(R.string.phone_number),
                    digitsOnly = true,
                    maxLength = 10
                )
                FieldError(
                    text = mobileErrorMessage ?: stringResource(R.string.error_phone),
                    visible = mobileErrorVisible
                )
            }

            AppPrimaryButton(
                text = "Login",
                onClick = onLoginClick,
                modifier = Modifier.padding(30.dp)
            )

            Text(
                text = "Create Account",
                color = AppColors.Link,
                modifier = Modifier.clickable(onClick = onCreateAccountClick)
            )
        }

        LoadingOverlay(visible = loading)
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    LoginScreen(
        mobileNumber = "",
        onMobileNumberChange = {},
        mobileErrorVisible = true,
        loading = false,
        onLoginClick = {},
        onCreateAccountClick = {},
    )
}
