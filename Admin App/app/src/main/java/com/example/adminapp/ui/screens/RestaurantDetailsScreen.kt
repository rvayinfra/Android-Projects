package com.example.adminapp.ui.screens

import android.location.Address
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandFormScreen
import com.example.adminapp.components.FormDropdownField
import com.example.adminapp.components.FormLocationField
import com.example.adminapp.components.FormTextField
import com.example.adminapp.components.PhoneNumberTransformation
import com.example.adminapp.model.data.RestaurantDetails
import com.example.adminapp.model.data.RestaurantLocationState
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.FieldText
import com.example.adminapp.ui.theme.PlaceholderGrey
import com.example.adminapp.ui.theme.SectionHeading
import com.example.adminapp.ui.theme.SmallButtonLabel
import com.example.adminapp.utils.IndianStates
import com.example.adminapp.utils.Validation
import com.example.adminapp.viewmodel.IRestaurantDetailsViewModelInterface
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

@Composable
fun RestaurantDetailsScreen(
    navController: NavController,
    viewModel: IRestaurantDetailsViewModelInterface /*= hiltViewModel()*/
) {
    val savedDetails by viewModel.restaurantDetails.collectAsState()
    val details = savedDetails ?: RestaurantDetails()
    val imageUri by viewModel.restaurantImageUri.collectAsState()
    val context = LocalContext.current

    val launcherGallery =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { viewModel.setRestaurantImage(it) }
        }

    val launcherCamera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let {
                val uri = bitmapToUri(context, it)
                viewModel.setRestaurantImage(uri)
            }
        }

    // Proceed turns amber once everything is filled; tapping it then checks the formats.
    val isFilled = imageUri != null && listOf(
        details.name, details.phone, details.location,
        details.district, details.state, details.pinCode
    ).all { it.isNotBlank() }
    val isPhoneValid = Validation.isPhone(details.phone)
    val isPinCodeValid = Validation.isPinCode(details.pinCode)
    var showErrors by rememberSaveable { mutableStateOf(false) }

    BrandFormScreen(
        heading = "Restaurant Details",
        subtitle = "Fill in the details below accurately.",
        onBack = { navController.popBackStack() }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FormTextField(
                label = "Restaurant Name",
                value = details.name,
                onValueChange = { viewModel.updateRestaurantDetails(details.copy(name = it)) },
                placeholder = "Enter Restaurant Name",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )
            FormTextField(
                label = "Restaurant Phone Number",
                value = details.phone,
                onValueChange = {
                    viewModel.updateRestaurantDetails(
                        details.copy(phone = Validation.phoneDigits(it))
                    )
                },
                placeholder = "Enter Phone Number",
                error = if (showErrors && !isPhoneValid) "Enter a valid phone number" else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                visualTransformation = PhoneNumberTransformation
            )
            FormLocationField(
                value = details.location,
                onValueChange = { viewModel.updateRestaurantDetails(details.copy(location = it)) },
                onOpenMap = { navController.navigate(Screen.MapPicker.route) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )
            FormTextField(
                label = "District",
                value = details.district,
                onValueChange = { viewModel.updateRestaurantDetails(details.copy(district = it)) },
                placeholder = "Enter District",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                )
            )
            FormDropdownField(
                label = "State",
                value = details.state,
                options = IndianStates,
                onSelected = { viewModel.updateRestaurantDetails(details.copy(state = it)) },
                placeholder = "Select State"
            )
            FormTextField(
                label = "PIN Code",
                value = details.pinCode,
                onValueChange = {
                    val digits = it.filter { char -> char.isDigit() }
                        .take(Validation.PIN_CODE_LENGTH)
                    viewModel.updateRestaurantDetails(details.copy(pinCode = digits))
                },
                placeholder = "Enter PIN Code",
                error = if (showErrors && !isPinCodeValid) "Enter a 6 digit PIN Code" else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(text = "Upload Restaurant Image", style = SectionHeading)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RestaurantPhoto(imageUri = imageUri, modifier = Modifier.weight(184f))
            Column(
                modifier = Modifier.weight(172f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PhotoSourceButton(
                    text = "Gallery",
                    icon = Icons.Outlined.Image,
                    onClick = { launcherGallery.launch("image/*") }
                )
                PhotoSourceButton(
                    text = "Camera",
                    icon = Icons.Outlined.CameraAlt,
                    onClick = { launcherCamera.launch(null) }
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        BrandButton(
            text = "Proceed",
            enabled = isFilled,
            onClick = {
                showErrors = true
                if (isPhoneValid && isPinCodeValid) {
                    navController.navigate(Screen.OwnerDetails.route)
                }
            }
        )
    }
}

/** The chosen photo cropped to fill, or a dashed "No Image Yet" box. */
@Composable
private fun RestaurantPhoto(imageUri: Uri?, modifier: Modifier = Modifier) {
    if (imageUri != null) {
        Image(
            painter = rememberAsyncImagePainter(imageUri),
            contentDescription = "Restaurant image",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .height(144.dp)
                .clip(RoundedCornerShape(20.dp))
        )
    } else {
        Column(
            modifier = modifier
                .height(144.dp)
                .dashedBorder(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null,
                tint = PlaceholderGrey,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "No Image Yet",
                style = FieldText.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = PlaceholderGrey
            )
        }
    }
}

private fun Modifier.dashedBorder(): Modifier = drawBehind {
    val strokeWidth = 1.5.dp.toPx()
    val dash = 4.dp.toPx()
    drawRoundRect(
        color = PlaceholderGrey,
        topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
        size = Size(size.width - strokeWidth, size.height - strokeWidth),
        cornerRadius = CornerRadius(20.dp.toPx()),
        style = Stroke(
            width = strokeWidth,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))
        )
    )
}

@Composable
private fun PhotoSourceButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .border(1.dp, Color.Black, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(BrandAmber, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(text = text, style = SmallButtonLabel, maxLines = 1)
    }
}

class PreviewRestaurantDetailsViewModelInterface() : IRestaurantDetailsViewModelInterface{
    override val locationState: MutableStateFlow<RestaurantLocationState?> =
        MutableStateFlow(getPreviewRestaurantLocation())
    override val restaurantDetails: MutableStateFlow<RestaurantDetails?> =
        MutableStateFlow(getPreviewRestaurantDetails())

    override fun setSelectedLocation(
        latLng: LatLng,
        address: Address?
    ) {}

    override fun updateRestaurantDetails(updated: RestaurantDetails?) {}
    override fun setRestaurantImage(uri: Uri) {}

    override val restaurantImageUri: MutableStateFlow<Uri?> =
        MutableStateFlow(null)
}

fun getPreviewRestaurantLocation():RestaurantLocationState{
    return RestaurantLocationState(
        latLng = LatLng(12.9716, 77.5946),
        address = Address(Locale.getDefault()).apply {
            setAddressLine(0, "123 Sample Street")
            subAdminArea = "Bangalore Urban"
            locality = "Bangalore"
            adminArea = "Karnataka"
            postalCode = "560001"
        }
    )
}
fun getPreviewRestaurantDetails(): RestaurantDetails{
    return RestaurantDetails(
        location = "Bangalore Urban",
        district = "Bangalore",
        state = "Karnataka",
        pinCode = "544566"
    )
}
@Preview
@Composable
fun RestaurantDetailsScreenPreview() {
    RestaurantDetailsScreen(
        navController = rememberNavController(),
        viewModel = PreviewRestaurantDetailsViewModelInterface()
    )
}