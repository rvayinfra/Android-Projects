package com.example.adminapp.ui.screens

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
import com.example.adminapp.components.LabeledEditTextField
import com.example.adminapp.components.LabeledText
import com.example.adminapp.components.PasswordTextField
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.ui.state.LoginUIState
import com.example.adminapp.ui.theme.appThemeColor
import com.example.adminapp.viewmodel.ILoginViewModel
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
/*
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState

    if (uiState.isLoggedIn) {
        LaunchedEffect(Unit) {
            onLoginSuccess()
        }
    }

    // Yellow full-screen background
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appThemeColor),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // White rounded box for form content
        Column(
            modifier = Modifier
                .padding(24.dp)
                .clip(RoundedCornerShape(24.dp))
                .fillMaxWidth()
                .background(Color.White, shape = MaterialTheme.shapes.medium)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Login",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.username,
                onValueChange = viewModel::onUsernameChange,
                label = { Text("Username", color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.Black,fontSize = MaterialTheme.typography.bodyLarge.fontSize)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Password", color = Color.Black) },
                visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val visibilityIcon = if (uiState.isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility
                    IconButton(onClick = viewModel::togglePasswordVisibility) {
                        Icon(imageVector = visibilityIcon, contentDescription = "Toggle password visibility")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.Black, fontSize = MaterialTheme.typography.bodyLarge.fontSize)
            )

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(uiState.errorMessage, color = Color.Red)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.login() },
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = appThemeColor, // Background color
                    contentColor = Color.Black     // Text or content color
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.Black // Make sure spinner is visible on yellow
                    )
                } else {
                    Text(
                        modifier = Modifier.padding(5.dp),
                        text = "Submit", color = Color.Black)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    AdminAppTheme {
        LoginScreen(onLoginSuccess = {})
    }
}*/
