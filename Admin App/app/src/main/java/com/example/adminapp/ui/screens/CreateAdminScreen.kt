package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.adminapp.components.DatePickerField
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.LabeledEditTextField
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.utils.enums.AdminField
import com.example.adminapp.viewmodel.ICreateAdminViewModel

@Composable
fun CreateAdminScreen(
    navController: NavController,
    viewModel: ICreateAdminViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val onNavigateBack: () -> Unit = {
        navController.previousBackStackEntry
            ?.savedStateHandle
            ?.set("navigate_to_admin_tab", true)
        navController.popBackStack()
    }

    LaunchedEffect(state.success) {
        if (state.success) {
            Toast.makeText(context, "New Admin Created", Toast.LENGTH_SHORT).show()
            onNavigateBack()
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("admin_created", true)
            //navController.popBackStack()
            //navController.popBackStack() // Go back to Admin list
        }
    }

    BackHandler {
        onNavigateBack()
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Create Admin",
                showBackButton = true,
                onBackClick = { onNavigateBack() }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(VeryLightGrey) // Full background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LabeledEditTextField(
                    value = state.userName,
                    onValueChange = { viewModel.updateField(AdminField.UserName, it) },
                    label = "Username"
                )
                LabeledEditTextField(
                    value = state.password,
                    onValueChange = { viewModel.updateField(AdminField.Password, it) },
                    label = "Password"
                )
                LabeledEditTextField(
                    value = state.firstName,
                    onValueChange = { viewModel.updateField(AdminField.FirstName, it) },
                    label = "First Name"
                )
                LabeledEditTextField(
                    value = state.lastName.orEmpty(),
                    onValueChange = { viewModel.updateField(AdminField.LastName, it) },
                    label = "Last Name"
                )
                LabeledEditTextField(
                    value = state.mobileNumber,
                    onValueChange = {
                        val filtered = it.filter { char -> char.isDigit() }.take(10)
                        viewModel.updateField(AdminField.MobileNumber, filtered) },
                    label = "Mobile Number",
                    keyboardType = KeyboardType.Number
                )
                LabeledEditTextField(
                    value = state.gender,
                    onValueChange = {
                        viewModel.updateField(AdminField.Gender, it) },
                    label = "Gender"
                )
                DatePickerField(
                    label = "Date of Birth",
                    selectedDate = state.dateOfBirth,
                    onDateSelected = { viewModel.updateField(AdminField.DateOfBirth, it) }
                )


                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(
                    text = if (state.isLoading) "Creating..." else "Create Admin",
                    onClick = {
                        viewModel.createAdmin()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                )

                state.error?.let {
                    Text(
                        text = it,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}