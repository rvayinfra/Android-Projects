package com.example.restaurantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.components.LabeledEditTextField
import com.example.restaurantapp.components.LabeledText
import com.example.restaurantapp.components.PasswordTextField
import com.example.restaurantapp.components.PrimaryButton
import com.example.restaurantapp.ui.state.LoginUIState
import com.example.restaurantapp.ui.theme.appThemeColor
import com.example.restaurantapp.viewmodel.ILoginViewModel
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: ILoginViewModel
) {
    val uiState by viewModel.loginUiState.collectAsState()

    if (uiState.isLoggedIn) {
        LaunchedEffect(Unit) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appThemeColor),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .clip(RoundedCornerShape(24.dp))
                .fillMaxWidth()
                .background(Color.White)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LabeledText(
                text = "Login",
                style = MaterialTheme.typography.headlineMedium,
                textColor = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            LabeledEditTextField(
                value = uiState.username,
                onValueChange = viewModel::onUsernameChange,
                label = "Username",
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Password Field with Visibility Toggle
            PasswordTextField(
                password = uiState.password,
                onPasswordChange = viewModel::onPasswordChange,
                isVisible = uiState.isPasswordVisible,
                onToggleVisibility = viewModel::togglePasswordVisibility
            )

            if (!uiState.errorMessage.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LabeledText(
                    text = uiState.errorMessage ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    textColor = Color.Red
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = if (uiState.isLoading) "" else "Submit",
                onClick = { viewModel.login() },
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.isLoading) {
                Spacer(modifier = Modifier.height(8.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = appThemeColor
                )
            }
        }
    }
}

class PreviewILoginViewModel() : ILoginViewModel{
    override val loginUiState: MutableStateFlow<LoginUIState> =
        MutableStateFlow(LoginUIState())
    override fun updateLoginState(update: (LoginUIState) -> LoginUIState) {}

    override fun onUsernameChange(username: String) {}

    override fun onPasswordChange(password: String) {}

    override fun togglePasswordVisibility() {}

    override fun login() {}
}

@Preview
@Composable
fun PreviewLoginScreen(){
    LoginScreen(
        onLoginSuccess = {},
        viewModel = PreviewILoginViewModel()
    )
}