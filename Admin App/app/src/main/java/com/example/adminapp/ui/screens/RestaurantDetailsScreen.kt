package com.example.adminapp.ui.screens

import android.location.Address
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.LabeledText
import com.example.adminapp.components.LabeledEditTextField
import com.example.adminapp.components.LocationField
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.model.data.RestaurantDetails
import com.example.adminapp.model.data.RestaurantLocationState
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.viewmodel.IRestaurantDetailsViewModelInterface
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.adminapp.components.OperatingHoursEditor
import com.example.adminapp.model.request.TimeSlot
import com.example.adminapp.utils.RestaurantTimings
import java.util.Locale


@Composable
fun RestaurantDetailsScreen(
    navController: NavController,
    viewModel: IRestaurantDetailsViewModelInterface /*= hiltViewModel()*/
) {
    val restaurantDetails by viewModel.restaurantDetails.collectAsState()

    val isLocationFilled = restaurantDetails?.location?.isNotBlank() == true &&
            restaurantDetails?.district?.isNotBlank() == true &&
            restaurantDetails?.state?.isNotBlank() == true &&
            restaurantDetails?.pinCode?.isNotBlank() == true

    val context = LocalContext.current
    val imageUri by viewModel.restaurantImageUri.collectAsState()
    val operatingHours by viewModel.operatingHours.collectAsState()
    val hoursError = remember(operatingHours) { RestaurantTimings.validateOperatingHours(operatingHours) }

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

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LabeledText(
                    text = "Restaurant Details",
                    style = MaterialTheme.typography.titleLarge,
                )
                LabeledText(
                    text = "Fill in the below details accurately",
                    style = MaterialTheme.typography.bodyMedium,
                )

                LabeledEditTextField(
                    value = restaurantDetails?.name ?: "",
                    onValueChange = {
                        viewModel.updateRestaurantDetails(restaurantDetails?.copy(name = it))
                    },
                    label = "Restaurant Name"
                )

                LabeledEditTextField(
                    value = restaurantDetails?.phone ?: "",
                    onValueChange = {
                        val filtered = it.filter { char -> char.isDigit() }.take(10)
                        viewModel.updateRestaurantDetails(restaurantDetails?.copy(phone = filtered))
                    },
                    label = "Restaurant Phone No.",
                    keyboardType = KeyboardType.Phone
                )

                LocationField(
                    location = restaurantDetails?.location ?: "",
                    onLocationChange = {
                        viewModel.updateRestaurantDetails(restaurantDetails?.copy(location = it))
                    },
                    onClickMapPicker = { navController.navigate(Screen.MapPicker.route) }
                )

                LabeledEditTextField(
                    value = restaurantDetails?.district ?: "",
                    onValueChange = {
                        viewModel.updateRestaurantDetails(restaurantDetails?.copy(district = it))
                    },
                    label = "District"
                )

                LabeledEditTextField(
                    value = restaurantDetails?.state ?: "",
                    onValueChange = {
                        viewModel.updateRestaurantDetails(restaurantDetails?.copy(state = it))
                    },
                    label = "State"
                )

                LabeledEditTextField(
                    value = restaurantDetails?.pinCode ?: "",
                    onValueChange = {
                        viewModel.updateRestaurantDetails(restaurantDetails?.copy(pinCode = it))
                    },
                    label = "PinCode",
                    keyboardType = KeyboardType.Number
                )

                LabeledText(
                    text = "Upload Restaurant Image:",
                    style = MaterialTheme.typography.bodyMedium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val imageModifier = Modifier
                        .width(200.dp)
                        .height(150.dp)
                        .clip(RoundedCornerShape(8.dp))

                    if (imageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(imageUri),
                            contentDescription = "Selected Restaurant Image",
                            modifier = imageModifier
                        )
                    } else {
                        Box(
                            modifier = imageModifier
                                .background(Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No Image", fontSize = 14.sp, color = Color.DarkGray)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gallery Button
                        Column(
                            modifier = Modifier
                                .clickable { launcherGallery.launch("image/*") }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Gallery",
                                modifier = Modifier.size(32.dp)
                            )
                            LabeledText(
                                text = "Gallery",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        // Camera Button
                        Column(
                            modifier = Modifier
                                .clickable { launcherCamera.launch(null) }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                modifier = Modifier.size(32.dp)
                            )
                            LabeledText(
                                text = "Camera",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                SectionCard(
                    title = "Operating Hours",
                    subtitle = "Daily opening slots (India time). A slot can run past midnight, " +
                        "e.g. 18:00 – 02:00. Slots must not overlap. You can change these later."
                ) {
                    OperatingHoursEditor(
                        slots = operatingHours,
                        enabled = true,
                        onSlotChange = viewModel::updateOperatingSlot,
                        onAddSlot = viewModel::addOperatingSlot,
                        onRemoveSlot = viewModel::removeOperatingSlot
                    )
                    hoursError?.let {
                        Text(it, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                    }
                }

                AnimatedVisibility(visible = isLocationFilled && hoursError == null) {
                    PrimaryButton(
                        text = "Proceed",
                        onClick = { navController.navigate(Screen.OwnerDetails.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                    )
                }
            }
        }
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

    override val operatingHours: StateFlow<List<TimeSlot>> =
        MutableStateFlow(listOf(RestaurantTimings.DEFAULT_OPERATING_SLOT))
    override fun addOperatingSlot() {}
    override fun removeOperatingSlot(index: Int) {}
    override fun updateOperatingSlot(index: Int, slot: TimeSlot) {}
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