package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.viewmodel.IMenuQualityCheckViewModel
import androidx.compose.runtime.getValue
import com.example.adminapp.components.FacilityCheckbox
import com.example.adminapp.components.LabeledText
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.utils.extensions.toggleYesNo
import com.example.adminapp.viewmodel.IHomeViewModel

@Composable
fun MenuQualityCheckScreen(
    navController: NavController,
    businessId: String,
    viewModel: IMenuQualityCheckViewModel,
    //homeViewModel: IHomeViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.menuQualityUiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            //homeViewModel.markBusinessesForRefresh()
            Toast.makeText(context, "Submitted Successfully!", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
            }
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
                title = "Menu Quality Check",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VeryLightGrey)
                    .padding(16.dp)
            ) {
                if (!uiState.errorMessage.isNullOrEmpty()) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = Color.Red
                    )
                }

                PrimaryButton(
                    text = "Submit",
                    onClick = { viewModel.submitMenuQualityChecklist(businessId) },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(VeryLightGrey)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LabeledText(
                text = "CHECK LIST",
                style = MaterialTheme.typography.titleLarge
            )

            FacilityCheckbox("Category Checked", uiState.categoryChecked) {
                viewModel.updateState { it.copy(categoryChecked = it.categoryChecked.toggleYesNo()) }
            }

            FacilityCheckbox("Spellings Checked", uiState.spellingsChecked) {
                viewModel.updateState { it.copy(spellingsChecked = it.spellingsChecked.toggleYesNo()) }
            }

            FacilityCheckbox("Items Images Relevance Checked", uiState.imagesRelevanceChecked) {
                viewModel.updateState { it.copy(imagesRelevanceChecked = it.imagesRelevanceChecked.toggleYesNo()) }
            }

            FacilityCheckbox("Image Quality Checked", uiState.imageQualityChecked) {
                viewModel.updateState { it.copy(imageQualityChecked = it.imageQualityChecked.toggleYesNo()) }
            }

            LabeledText(
                text ="MANDATORY LIST",
                style = MaterialTheme.typography.titleLarge
            )

            FacilityCheckbox("Item Name", uiState.itemNameChecked) {
                viewModel.updateState { it.copy(itemNameChecked = it.itemNameChecked.toggleYesNo()) }
            }

            FacilityCheckbox("Price", uiState.priceChecked) {
                viewModel.updateState { it.copy(priceChecked = it.priceChecked.toggleYesNo()) }
            }

            FacilityCheckbox("Quantity", uiState.quantityChecked) {
                viewModel.updateState { it.copy(quantityChecked = it.quantityChecked.toggleYesNo()) }
            }

            FacilityCheckbox("Description of the Item (Ingredients)", uiState.descriptionChecked) {
                viewModel.updateState { it.copy(descriptionChecked = it.descriptionChecked.toggleYesNo()) }
            }
        }
    }
}