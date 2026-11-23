package com.example.adminapp.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.LabeledText
import com.example.adminapp.components.LabeledTextWithBorder
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.LicenceUploadUiState
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.utils.enums.LicenceType
import com.example.adminapp.viewmodel.ILicenceUploadViewModel
import com.example.adminapp.viewmodel.LicenceUploadViewModel
import kotlinx.coroutines.flow.MutableStateFlow

//@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenceUploadScreen(
    navController: NavController,
    viewModel: ILicenceUploadViewModel,
    businessId: String
) {
    val context = LocalContext.current
    val licenceState by viewModel.licenceUiState.collectAsState()
    val selectedType = remember { mutableStateOf<LicenceType?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            selectedType.value?.let { viewModel.updateFile(it, uri) }
        }
    )

    LaunchedEffect(licenceState.isSuccess, licenceState.successHandled) {
        if (licenceState.isSuccess  && !licenceState.successHandled) {
            licenceState.businessId?.let { id ->
                navController.navigate(Screen.FacilitiesAmenities.createRoute(id)){
                    launchSingleTop = true
                }
            }
            Toast.makeText(context, "Uploaded Successfully!", Toast.LENGTH_SHORT).show()
            viewModel.markSuccessHandled()
        }
    }

    LaunchedEffect(licenceState.errorMessage) {
        licenceState.errorMessage?.let {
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
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!licenceState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = licenceState.errorMessage ?: "",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                PrimaryButton(
                    text = "Submit",
                    onClick = { viewModel.uploadCertificates(businessId) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !licenceState.isLoading
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(VeryLightGrey)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LabeledText(
                text = "License Upload",
                style = MaterialTheme.typography.titleLarge,
            )
            LabeledText(
                text = "Upload Images of the below mentioned licenses",
                style = MaterialTheme.typography.bodyMedium
            )
            LicenseItem(
                title = "Food License Certificate",
                uri = licenceState.foodUri,
                onUploadClick = {
                    selectedType.value = LicenceType.FOOD
                    launcher.launch("image/*")
                },
                onClearClick = {
                    viewModel.clearFile(LicenceType.FOOD)
                }
            )
            LicenseItem(
                title = "GST Certificate",
                uri = licenceState.gstUri,
                onUploadClick = {
                    selectedType.value = LicenceType.GST
                    launcher.launch("image/*")
                },
                onClearClick = {
                    viewModel.clearFile(LicenceType.GST)
                }
            )
            LicenseItem(
                title = "Trade License Certificate",
                uri = licenceState.tradeUri,
                onUploadClick = {
                    selectedType.value = LicenceType.TRADE
                    launcher.launch("image/*")
                },
                onClearClick = {
                    viewModel.clearFile(LicenceType.TRADE)
                }
            )
            LicenseItem(
                title = "Water License Certificate",
                uri = licenceState.waterUri,
                {
                    selectedType.value = LicenceType.WATER
                    launcher.launch("image/*")
                },
                onClearClick = {
                    viewModel.clearFile(LicenceType.WATER)
                }
            )
            LicenseItem(
                title = "Pest Control Certificate",
                uri = licenceState.pestUri,
                onUploadClick = {
                    selectedType.value = LicenceType.PEST
                    launcher.launch("image/*")
                },
                onClearClick = {
                    viewModel.clearFile(LicenceType.PEST)
                }
            )
        }
    }
}

@Composable
fun LicenseItem(
    title: String,
    uri: Uri?,
    onUploadClick: () -> Unit,
    onClearClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LabeledTextWithBorder(
            text = title,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        PrimaryButton(
            text = "Upload",
            onClick = onUploadClick,
        )

        Spacer(modifier = Modifier.width(8.dp))

        if (uri != null) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear",
                tint = Color.Red,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clickable { onClearClick?.invoke() }
            )
        } else {
            // ☁️ Not uploaded
            Icon(
                imageVector = Icons.Default.CloudUpload,
                contentDescription = "Not Uploaded",
                tint = LocalContentColor.current
            )
        }
    }
}

class PreviewILicenceUploadViewModel : ILicenceUploadViewModel {
    override val licenceUiState: MutableStateFlow<LicenceUploadUiState> =
        MutableStateFlow(LicenceUploadUiState())

    override fun updateFile(
        type: LicenceType,
        uri: Uri?
    ) {
    }

    override fun uploadCertificates(businessId: String) {}
    override fun markSuccessHandled() {}
    override fun clearFile(type: LicenceType) {}
}

@Preview
@Composable
fun PreviewLicenseUpload() {
    LicenceUploadScreen(
        navController = rememberNavController(),
        viewModel = PreviewILicenceUploadViewModel(),
        businessId = "abcdef45",
    )
}