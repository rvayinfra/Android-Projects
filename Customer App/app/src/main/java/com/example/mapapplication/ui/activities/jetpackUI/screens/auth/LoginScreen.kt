package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapapplication.R
import com.example.mapapplication.components.common.BrandButton
import com.example.mapapplication.components.common.FieldError
import com.example.mapapplication.components.common.PhoneNumberField
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTextStyles
import com.example.mapapplication.ui.Theme.AppTheme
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
    onLoginSuccess: (mobileNumber: String) -> Unit,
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
        onLoginSuccess(viewModel.mobileNumber.value ?: "")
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

@OptIn(ExperimentalLayoutApi::class)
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
    // Spec: terms sit 36 above the screen's bottom edge. The sheet already pads for the
    // navigation bar, so only the remainder is added here.
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val termsBottomPadding = maxOf(36.dp - navBarBottom, 12.dp)
    // With the keyboard open the terms scroll with the form instead of taking fixed room
    val imeVisible = WindowInsets.isImeVisible

    AuthScaffold(showFeatures = true) {
        // Sheet padding: 28 top, 20 left and right.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 28.dp)
        ) {
            Text(text = "Get Started", style = AppTextStyles.ScreenHeading)
            Spacer(Modifier.height(6.dp))
            Text(text = "Enter your mobile number to get an OTP.", style = AppTextStyles.Subtitle)
            Spacer(Modifier.height(20.dp))

            // Number, error and "Get OTP" are kept in view above the keyboard
            Column(modifier = Modifier.keepAboveKeyboard()) {
                PhoneNumberField(
                    value = mobileNumber,
                    onValueChange = onMobileNumberChange,
                    isError = mobileErrorVisible
                )
                FieldError(
                    text = mobileErrorMessage ?: stringResource(R.string.error_phone),
                    visible = mobileErrorVisible,
                    modifier = Modifier.padding(start = 20.dp, top = 4.dp)
                )
                Spacer(Modifier.height(16.dp))

                BrandButton(text = "Get OTP", onClick = onLoginClick, loading = loading)
            }

            // Not in the design: kept so SignUp stays reachable (was "Create Account").
            // Styled with the spec's body font so it doesn't stand out.
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("New to Rvay? ", style = AppTextStyles.Subtitle.copy(color = AppColors.SecondaryGrey, fontSize = 14.sp))
                Text(
                    text = "Create Account",
                    style = AppTextStyles.Subtitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable(onClick = onCreateAccountClick)
                )
            }
            Spacer(Modifier.height(24.dp))

            if (imeVisible) {
                TermsFooter(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            }
        }

        // Pinned to the bottom of the sheet; 24 left and right.
        if (!imeVisible) {
            TermsFooter(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = termsBottomPadding)
            )
        }
    }
}

/**
 * "By continuing, you agree to our Terms of Service and Privacy Policy".
 * Spec: Noto Sans 12/18, #444444, centred; links Medium 500, underlined.
 * Not clickable yet (link targets are not defined in the spec).
 */
@Composable
private fun TermsFooter(modifier: Modifier = Modifier) {
    val link = SpanStyle(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
    Text(
        text = buildAnnotatedString {
            append("By continuing, you agree to our ")
            withStyle(link) { append("Terms of Service") }
            append("\nand ")
            withStyle(link) { append("Privacy Policy") }
        },
        style = AppTextStyles.Terms,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun LoginScreenPreview() {
    AppTheme {
        LoginScreen(
            mobileNumber = "",
            onMobileNumberChange = {},
            mobileErrorVisible = false,
            loading = false,
            onLoginClick = {},
            onCreateAccountClick = {},
        )
    }
}
