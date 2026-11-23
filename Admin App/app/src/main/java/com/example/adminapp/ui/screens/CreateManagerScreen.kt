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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.adminapp.components.DatePickerField
import com.example.adminapp.components.DropdownSelector
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.LabeledEditTextField
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.utils.SharedPrefManager
import com.example.adminapp.utils.enums.ManagerField
import com.example.adminapp.viewmodel.ICreateManagerViewModel

@Composable
fun CreateManagerScreen(
    navController: NavController,
    viewModel: ICreateManagerViewModel,
    businessId: String
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val cachedRoles = remember {
        SharedPrefManager.getObjectPreference<List<String>>("roles") ?: emptyList()
    }
    // Filter roles that start with "RESTAURANT"
    val restaurantRoles = remember(cachedRoles) {
        cachedRoles.filter { it.startsWith("RESTAURANT", ignoreCase = true) }
    }
    val selectedRole = state.roles.firstOrNull()


    val onNavigateBack: () -> Unit = {
        navController.previousBackStackEntry
            ?.savedStateHandle
            ?.set("navigate_to_manager_tab", true)
        navController.popBackStack()
    }

    LaunchedEffect(state.success) {
        if (state.success) {
            Toast.makeText(context, "New Manager Created", Toast.LENGTH_SHORT).show()
            onNavigateBack()
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("manager_created", true)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.updateField(ManagerField.BusinessID, businessId)
    }

    BackHandler {
        onNavigateBack()
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Create Manager",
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
                    onValueChange = { viewModel.updateField(ManagerField.UserName, it) },
                    label = "Username"
                )
                LabeledEditTextField(
                    value = state.password,
                    onValueChange = { viewModel.updateField(ManagerField.Password, it) },
                    label = "Password"
                )
                LabeledEditTextField(
                    value = state.firstName,
                    onValueChange = { viewModel.updateField(ManagerField.FirstName, it) },
                    label = "First Name"
                )
                LabeledEditTextField(
                    value = state.lastName.orEmpty(),
                    onValueChange = { viewModel.updateField(ManagerField.LastName, it) },
                    label = "Last Name"
                )
                LabeledEditTextField(
                    value = state.mobileNumber,
                    onValueChange = {
                        val filtered = it.filter { char -> char.isDigit() }.take(10)
                        viewModel.updateField(ManagerField.MobileNumber, filtered) },
                    label = "Mobile Number",
                    keyboardType = KeyboardType.Number
                )
                LabeledEditTextField(
                    value = state.gender,
                    onValueChange = {
                        viewModel.updateField(ManagerField.Gender, it) },
                    label = "Gender"
                )
                DropdownSelector(
                    label = "Select Role",
                    selectedValue = selectedRole,
                    options = restaurantRoles
                ) { selected ->
                    viewModel.updateField(ManagerField.Role, selected)
                }
                DatePickerField(
                    label = "Date of Birth",
                    selectedDate = state.dateOfBirth,
                    onDateSelected = { viewModel.updateField(ManagerField.DateOfBirth, it) }
                )
                LabeledEditTextField(
                    value = state.businessType,
                    onValueChange = {
                        viewModel.updateField(ManagerField.BusinessType, it) },
                    label = "BusinessType"
                )
                LabeledEditTextField(
                    value = state.region,
                    onValueChange = {
                        viewModel.updateField(ManagerField.Region, it) },
                    label = "Region"
                )

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(
                    text = if (state.isLoading) "Creating..." else "Create Manager",
                    onClick = {
                        viewModel.createManager()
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