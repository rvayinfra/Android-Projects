package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapapplication.R
import com.example.mapapplication.components.common.LegacyClickableField
import com.example.mapapplication.components.common.LegacyPrimaryButton
import com.example.mapapplication.components.common.LegacyTextField
import com.example.mapapplication.components.common.FieldError
import com.example.mapapplication.components.common.LoadingOverlay
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.ObserveLiveData
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.SignUpViewModel

/** Values typed into the sign-up form. */
data class SignUpForm(
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
)

/**
 * Same logic as the old SignUpActivity: validate, call sign-up, then on the
 * response show its message, save user id and device id, and continue to OTP.
 */
@Composable
fun SignUpRoute(
    onSignUpSuccess: (mobileNumber: String) -> Unit,
    viewModel: SignUpViewModel = viewModel(factory = rememberAppViewModelFactory()),
) {
    val context = LocalContext.current

    var email by rememberSaveable { mutableStateOf("") }
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }

    val selectedDate by viewModel.selectedDate.observeAsState("")
    val loading by viewModel.loading.observeAsState(false)
    val emailError by viewModel.emailErrorVisible.observeAsState(false)
    val firstNameError by viewModel.firstNameErrorVisible.observeAsState(false)
    val phoneError by viewModel.phoneNoErrorVisible.observeAsState(false)
    val dateError by viewModel.dateErrorVisible.observeAsState(false)

    ObserveLiveData(viewModel.signUpResponse) { response ->
        Log.d("SignUp response is ", "" + response?.customerSignUpResponse?.userId)
        Toast.makeText(context, response?.customerSignUpResponse?.message, Toast.LENGTH_LONG).show()
        SharedPrefManager.setStringPreference(Constants.USER_ID, response?.customerSignUpResponse?.userId)
        SharedPrefManager.setStringPreference(Constants.DEVICE_ID, response?.customerSignUpResponse?.deviceId)
        onSignUpSuccess(phoneNumber)
    }

    SignUpScreen(
        form = SignUpForm(email, firstName, lastName, phoneNumber),
        onEmailChange = { email = it },
        onFirstNameChange = { firstName = it },
        onLastNameChange = { lastName = it },
        onPhoneNumberChange = { phoneNumber = it },
        selectedDate = selectedDate ?: "",
        onDateClick = viewModel::onDateClicked,
        emailError = emailError,
        firstNameError = firstNameError,
        phoneError = phoneError,
        dateError = dateError,
        loading = loading,
        onContinueClick = {
            if (viewModel.isValidEmail(email, firstName, phoneNumber)) {
                viewModel.customerSignUp(email, firstName, lastName, phoneNumber.toLong())
            }
        },
    )
}

@Composable
fun SignUpScreen(
    form: SignUpForm,
    onEmailChange: (String) -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    selectedDate: String,
    onDateClick: () -> Unit,
    emailError: Boolean,
    firstNameError: Boolean,
    phoneError: Boolean,
    dateError: Boolean,
    loading: Boolean,
    onContinueClick: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Brand)
            .systemBarsPadding()
            .imePadding()
    ) {
        // Old layout placed the title on a guideline at 20% of the screen height.
        val topOffset = maxHeight * 0.2f

        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(topOffset))
                Text(
                    text = stringResource(R.string.create_account),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = stringResource(R.string.details_request),
                    fontSize = 18.sp,
                    color = AppColors.SecondaryGrey, // the lighter legacy grey is hard to read on orange
                    modifier = Modifier.padding(20.dp)
                )

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    LegacyTextField(
                        value = form.email,
                        onValueChange = onEmailChange,
                        hint = stringResource(R.string.email)
                    )
                    ErrorSlot(stringResource(R.string.error_email), emailError)

                    LegacyTextField(
                        value = form.firstName,
                        onValueChange = onFirstNameChange,
                        hint = stringResource(R.string.first_name)
                    )
                    ErrorSlot(stringResource(R.string.error_firstname), firstNameError)

                    LegacyTextField(
                        value = form.lastName,
                        onValueChange = onLastNameChange,
                        hint = stringResource(R.string.last_name)
                    )
                    ErrorSlot(text = "", visible = false)

                    LegacyTextField(
                        value = form.phoneNumber,
                        onValueChange = onPhoneNumberChange,
                        hint = stringResource(R.string.phone_number),
                        digitsOnly = true,
                        maxLength = 10
                    )
                    ErrorSlot(stringResource(R.string.error_phone), phoneError)

                    LegacyClickableField(
                        value = selectedDate,
                        hint = stringResource(R.string.date_of_birth),
                        onClick = onDateClick
                    )
                    ErrorSlot(stringResource(R.string.error_dob), dateError)
                }
            }

            LegacyPrimaryButton(
                text = stringResource(R.string.continue_text),
                onClick = onContinueClick,
                modifier = Modifier.padding(start = 30.dp, end = 30.dp, bottom = 30.dp)
            )
        }

        LoadingOverlay(visible = loading, color = AppColors.Black)
    }
}

/** Fixed 20dp gap under a field that shows the error text when needed (like the old margins). */
@Composable
private fun ErrorSlot(text: String, visible: Boolean) {
    Box(modifier = Modifier.fillMaxWidth().height(20.dp)) {
        FieldError(text = text, visible = visible)
    }
}

@Preview(showBackground = true)
@Composable
private fun SignUpScreenPreview() {
    SignUpScreen(
        form = SignUpForm(),
        onEmailChange = {},
        onFirstNameChange = {},
        onLastNameChange = {},
        onPhoneNumberChange = {},
        selectedDate = "",
        onDateClick = {},
        emailError = true,
        firstNameError = false,
        phoneError = false,
        dateError = true,
        loading = false,
        onContinueClick = {},
    )
}
