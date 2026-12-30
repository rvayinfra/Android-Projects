package com.example.adminapp.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandFormScreen
import com.example.adminapp.components.OptionSheet
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.FacilitiesUiState
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.CompactFieldText
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.ui.theme.PlaceholderGrey
import com.example.adminapp.ui.theme.SmallButtonLabel
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.utils.extensions.toggleYesNo
import com.example.adminapp.viewmodel.IFacilitiesViewModel
import kotlinx.coroutines.flow.MutableStateFlow

/** Rating values as the server stores them; see [ratingLabel] for the text shown. */
private val RatingOptions = listOf("Poor", "Average", "Good", "VeryGood", "Excellent")

internal fun ratingLabel(value: String) = if (value == "VeryGood") "Very Good" else value

private const val MAX_CAPACITY_DIGITS = 4

@Composable
fun FacilitiesAndAmenitiesScreen(
    navController: NavController,
    viewModel: IFacilitiesViewModel,
    businessId: String
) {
    val context = LocalContext.current
    val uiState by viewModel.facilitiesUiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Submitted Successfully!", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Overview.createRoute(businessId, OverviewSource.FACILITIES_SCREEN)){
                launchSingleTop = true
            }
            viewModel.markSuccessHandled()
        }
    }

    BrandFormScreen(
        heading = "Facilities and Amenities",
        subtitle = "Tick, select or enter what applies.",
        onBack = { navController.popBackStack() }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            TickRow("Air Conditioning (A/C)", uiState.airConditioning == "YES") {
                viewModel.updateFacility { it.copy(airConditioning = it.airConditioning.toggleYesNo()) }
            }
            TickRow("Purified Water", uiState.purifiedWater == "YES") {
                viewModel.updateFacility { it.copy(purifiedWater = it.purifiedWater.toggleYesNo()) }
            }
            RatingRow("Kitchen Hygiene", uiState.kitchenHygiene) { selected ->
                viewModel.updateFacility { it.copy(kitchenHygiene = selected) }
            }
            NumberRow("Seating Capacity", uiState.seatingCapacity) { number ->
                viewModel.updateFacility { it.copy(seatingCapacity = number) }
            }
            RatingRow("Restaurant Cleanliness", uiState.restaurantCleanliness) { selected ->
                viewModel.updateFacility { it.copy(restaurantCleanliness = selected) }
            }
            NumberRow("Car Parking Capacity", uiState.carParkingCapacity) { number ->
                viewModel.updateFacility { it.copy(carParkingCapacity = number) }
            }
            RatingRow("Restroom Cleanliness", uiState.restroomCleanliness) { selected ->
                viewModel.updateFacility { it.copy(restroomCleanliness = selected) }
            }
            RatingRow("Restaurant Ambiance", uiState.restaurantAmbiance) { selected ->
                viewModel.updateFacility { it.copy(restaurantAmbiance = selected) }
            }
        }

        Spacer(Modifier.height(44.dp))
        BrandButton(
            text = "Submit",
            onClick = { viewModel.submitFacilities(businessId) },
            enabled = uiState.canSubmit,
            loading = uiState.isLoading,
            showArrow = false
        )
        uiState.errorMessage?.let {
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

@Composable
private fun TickRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    FacilityRow(
        label = label,
        modifier = Modifier.toggleable(
            value = checked,
            role = Role.Checkbox,
            onValueChange = { onToggle() }
        )
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .then(
                    if (checked) Modifier.background(BrandAmber, shape)
                    else Modifier.border(1.dp, Color.Black, shape)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** Opens a sheet with the ratings. */
@Composable
private fun RatingRow(label: String, value: String?, onSelected: (String) -> Unit) {
    var showOptions by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    FacilityRow(label = label) {
        Row(
            modifier = Modifier
                .size(FieldWidth, FieldHeight)
                .clip(FieldShape)
                .border(1.dp, Color.Black, FieldShape)
                .clickable(role = Role.DropdownList) {
                    focusManager.clearFocus()
                    showOptions = true
                }
                .semantics { contentDescription = label }
                .padding(start = 19.dp, end = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value?.let(::ratingLabel) ?: "Select",
                style = CompactFieldText,
                color = if (value == null) PlaceholderGrey else Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }
    }

    if (showOptions) {
        OptionSheet(
            title = label,
            options = RatingOptions,
            selected = value,
            onSelected = onSelected,
            onDismiss = { showOptions = false },
            optionLabel = ::ratingLabel
        )
    }
}

@Composable
private fun NumberRow(label: String, value: String?, onValueChange: (String) -> Unit) {
    val text = value.orEmpty()
    FacilityRow(label = label) {
        BasicTextField(
            value = text,
            onValueChange = { input ->
                onValueChange(input.filter { it.isDigit() }.take(MAX_CAPACITY_DIGITS))
            },
            modifier = Modifier
                .width(FieldWidth)
                .semantics { contentDescription = label },
            singleLine = true,
            textStyle = CompactFieldText,
            cursorBrush = SolidColor(Color.Black),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .size(FieldWidth, FieldHeight)
                        .border(1.dp, Color.Black, FieldShape)
                        .padding(horizontal = 19.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = "Enter Number",
                            style = CompactFieldText,
                            color = PlaceholderGrey,
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

private val FieldWidth = 156.dp
private val FieldHeight = 46.dp
private val FieldShape = RoundedCornerShape(23.dp)

@Composable
private fun FacilityRow(
    label: String,
    modifier: Modifier = Modifier,
    control: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = FieldHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = SmallButtonLabel,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        control()
    }
}

class PreviewIFacilitiesViewModel : IFacilitiesViewModel{
    override val facilitiesUiState: MutableStateFlow<FacilitiesUiState> =
        MutableStateFlow(FacilitiesUiState())

    override fun updateFacility(update: (FacilitiesUiState) -> FacilitiesUiState) {}

    override fun submitFacilities(businessId: String) {}

    override fun markSuccessHandled() {}

}
@Preview(widthDp = 412, heightDp = 915)
@Composable
fun PreviewFacilitiesAndAmenities(){
    FacilitiesAndAmenitiesScreen(
        navController = rememberNavController(),
        viewModel = PreviewIFacilitiesViewModel(),
        businessId = "2ghfghewhgew"
    )
}
