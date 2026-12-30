package com.example.adminapp.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandFormScreen
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.LicenceFile
import com.example.adminapp.ui.state.LicenceFileStatus
import com.example.adminapp.ui.state.LicenceUploadUiState
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.DisabledFill
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.ui.theme.FieldErrorText
import com.example.adminapp.ui.theme.HelpText
import com.example.adminapp.ui.theme.SmallButtonLabel
import com.example.adminapp.ui.theme.TextLink
import com.example.adminapp.utils.enums.LicenceType
import com.example.adminapp.viewmodel.ILicenceUploadViewModel
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun LicenceUploadScreen(
    navController: NavController,
    viewModel: ILicenceUploadViewModel,
    businessId: String
) {
    val context = LocalContext.current
    val licenceState by viewModel.licenceUiState.collectAsState()
    var selectedType by rememberSaveable { mutableStateOf<LicenceType?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            val type = selectedType
            if (uri != null && type != null) viewModel.selectFile(type, uri)
        }
    )

    LaunchedEffect(licenceState.isSuccess, licenceState.successHandled) {
        if (licenceState.isSuccess && !licenceState.successHandled) {
            licenceState.businessId?.let { id ->
                navController.navigate(Screen.FacilitiesAmenities.createRoute(id)){
                    launchSingleTop = true
                }
            }
            Toast.makeText(context, "Uploaded Successfully!", Toast.LENGTH_SHORT).show()
            viewModel.markSuccessHandled()
        }
    }

    BrandFormScreen(
        heading = "License Upload",
        subtitle = "Upload a clear image of each license.",
        onBack = { navController.popBackStack() }
    ) {
        Spacer(Modifier.height(2.dp))
        Column(
            // The cards sit 12 from the screen edges, 8 further out than the text and Submit.
            modifier = Modifier.extendSides(8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LicenceType.entries.forEach { type ->
                LicenceCard(
                    title = type.title,
                    file = licenceState.files[type],
                    onUpload = {
                        selectedType = type
                        launcher.launch("image/*")
                    },
                    onRetry = { viewModel.retry(businessId) },
                    onClear = { viewModel.clearFile(type) }
                )
            }
        }

        Spacer(Modifier.height(40.dp))
        BrandButton(
            text = "Submit",
            onClick = { viewModel.uploadCertificates(businessId) },
            enabled = licenceState.canSubmit,
            loading = licenceState.isLoading,
            showArrow = false
        )
        licenceState.errorMessage?.let {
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

/** One certificate: not chosen (Upload), chosen or sent (tick), uploading (bar) or failed (Retry). */
@Composable
private fun LicenceCard(
    title: String,
    file: LicenceFile?,
    onUpload: () -> Unit,
    onRetry: () -> Unit,
    onClear: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val shadowColor = Color.Black.copy(alpha = 0.5f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .background(Color.White)
            .heightIn(min = 88.dp)
            .padding(start = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(BrandAmber, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (file?.status == LicenceFileStatus.SELECTED) Icons.Rounded.Check
                else Icons.Outlined.Description,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SmallButtonLabel,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = when (file?.status) {
                    null -> "Not uploaded yet"
                    LicenceFileStatus.SELECTED -> file.name
                    LicenceFileStatus.UPLOADING -> "Uploading ${file.progress}%"
                    LicenceFileStatus.FAILED -> "Upload failed. Try again."
                },
                style = if (file?.status == LicenceFileStatus.FAILED) FieldErrorText else HelpText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (file?.status == LicenceFileStatus.UPLOADING) {
                UploadProgressBar(
                    percent = file.progress,
                    modifier = Modifier.padding(top = 12.dp, end = 22.dp)
                )
            }
        }

        when (file?.status) {
            null -> CardButton(text = "Upload", filled = true, onClick = onUpload)
            LicenceFileStatus.FAILED -> CardButton(text = "Retry", filled = false, onClick = onRetry)
            LicenceFileStatus.SELECTED, LicenceFileStatus.UPLOADING -> {
                // 48 touch area; puts the icon's centre 32 from the card's right edge.
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove $title",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CardButton(text: String, filled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(start = 6.dp, end = 14.dp)
            .size(88.dp, 40.dp)
            .clip(CircleShape)
            .then(
                if (filled) Modifier.background(BrandAmber)
                else Modifier.border(1.dp, Color.Black, CircleShape)
            )
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = TextLink, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun UploadProgressBar(percent: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
            .background(DisabledFill)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(percent / 100f)
                .background(BrandAmber, CircleShape)
        )
    }
}

/** Makes the element [amount] wider on both sides than its parent's padding allows. */
private fun Modifier.extendSides(amount: Dp): Modifier = layout { measurable, constraints ->
    val extra = amount.roundToPx()
    val width = constraints.maxWidth + extra * 2
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) {
        placeable.place(-extra, 0)
    }
}

class PreviewILicenceUploadViewModel : ILicenceUploadViewModel {
    override val licenceUiState: MutableStateFlow<LicenceUploadUiState> =
        MutableStateFlow(
            LicenceUploadUiState(
                files = mapOf(
                    LicenceType.FOOD to LicenceFile(Uri.EMPTY, "food_license.jpg"),
                    LicenceType.GST to LicenceFile(Uri.EMPTY, "gst_certificate.jpg"),
                    LicenceType.TRADE to LicenceFile(
                        Uri.EMPTY, "trade_license.jpg", LicenceFileStatus.UPLOADING, 60
                    ),
                    LicenceType.WATER to LicenceFile(
                        Uri.EMPTY, "water_license.jpg", LicenceFileStatus.FAILED
                    )
                )
            )
        )

    override fun selectFile(type: LicenceType, uri: Uri) {}
    override fun clearFile(type: LicenceType) {}
    override fun uploadCertificates(businessId: String) {}
    override fun retry(businessId: String) {}
    override fun markSuccessHandled() {}
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
fun PreviewLicenseUpload() {
    LicenceUploadScreen(
        navController = rememberNavController(),
        viewModel = PreviewILicenceUploadViewModel(),
        businessId = "abcdef45",
    )
}
