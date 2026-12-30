package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.BottomActionBar
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandHeader
import com.example.adminapp.components.OutlinedPill
import com.example.adminapp.components.RestaurantPhoto
import com.example.adminapp.components.cardShadow
import com.example.adminapp.components.getSkeletonBusiness
import com.example.adminapp.model.response.Business
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.OverviewUiState
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.ButtonLabel
import com.example.adminapp.ui.theme.CompactFieldText
import com.example.adminapp.ui.theme.DetailLabel
import com.example.adminapp.ui.theme.FormSubtitle
import com.example.adminapp.ui.theme.ScreenHeading
import com.example.adminapp.ui.theme.SectionHeading
import com.example.adminapp.ui.theme.TextLink
import com.example.adminapp.utils.enums.LicenceType
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.utils.extensions.fullAddress
import com.example.adminapp.viewmodel.IOverviewViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun OverViewScreen(
    navController: NavController,
    viewModel: IOverviewViewModel,
    businessId: String,
    source: OverviewSource
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val canDecide = source == OverviewSource.HOME_SCREEN

    val goHome = {
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Home.route) { inclusive = true }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.fetchOverviewDetails(businessId)
    }

    LaunchedEffect(uiState.isAcceptSuccess, uiState.isDeclineSuccess) {
        if (uiState.isAcceptSuccess || uiState.isDeclineSuccess) {
            val message = if (uiState.isAcceptSuccess) {
                uiState.responseMessage ?: "Approved Successfully"
            } else {
                "Rejected"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            goHome()
            viewModel.resetAcceptFlags()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BrandHeader(onBack = { navController.popBackStack() })

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 12.dp, top = 20.dp, end = 12.dp, bottom = 20.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(text = "Overview", style = ScreenHeading)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (canDecide) "Check the details, then approve or reject."
                    else "Check the details, then confirm.",
                    style = FormSubtitle
                )
            }
            Spacer(Modifier.height(16.dp))

            val business = uiState.business
            if (business != null) {
                BusinessCards(
                    business = business,
                    uiState = uiState,
                    onEdit = {
                        // The server can't change a submitted restaurant yet.
                        Toast.makeText(context, "Editing is not available yet", Toast.LENGTH_SHORT).show()
                    }
                )
            } else if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = BrandAmber,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 80.dp)
                )
            }
        }

        BottomActions(
            uiState = uiState,
            canDecide = canDecide,
            onReject = { viewModel.declineBusiness(businessId) },
            onApprove = { viewModel.acceptBusiness(businessId) },
            onConfirm = goHome
        )
    }
}

@Composable
private fun BottomActions(
    uiState: OverviewUiState,
    canDecide: Boolean,
    onReject: () -> Unit,
    onApprove: () -> Unit,
    onConfirm: () -> Unit
) {
    BottomActionBar(error = uiState.errorMessage) {
        if (canDecide) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val enabled = uiState.business != null && !uiState.isSubmitting
                OutlinedPill(
                    text = "Reject",
                    onClick = onReject,
                    large = true,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.weight(1f)) {
                    BrandButton(
                        text = "Approve",
                        onClick = onApprove,
                        enabled = uiState.business != null,
                        loading = uiState.isSubmitting,
                        showArrow = false
                    )
                }
            }
        } else {
            BrandButton(text = "Confirm", onClick = onConfirm, showArrow = false)
        }
    }
}

@Composable
private fun BusinessCards(business: Business, uiState: OverviewUiState, onEdit: () -> Unit) {
    val address = business.address
    val owner = business.ownerInfo
    val facilities = business.approvalData

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionCard(title = "Restaurant Details", rowGap = 8, onEdit = onEdit) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                RestaurantPhoto(bitmap = uiState.photo, size = 84.dp, shape = RoundedCornerShape(20.dp))
                Spacer(Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = business.name.orDash(), style = SectionHeading)
                    Text(text = formatPhone(business.phoneNo), style = CompactFieldText)
                }
            }
            DetailRow("Address", address?.fullAddress())
            DetailRow("District", address?.district)
            DetailRow("State", address?.state)
            DetailRow("PIN Code", address?.pincode)
        }

        SectionCard(title = "Owner Details", rowGap = 8, onEdit = onEdit) {
            DetailRow("Owner Name", owner?.name)
            DetailRow("Phone Number", formatPhone(owner?.mobileNo))
            DetailRow("Email ID", owner?.emailId)
        }

        SectionCard(title = "Licenses", rowGap = 10, onEdit = onEdit) {
            LicenceType.entries.forEach { type ->
                LicenceRow(title = type.title, uploaded = business.hasCertificate(type))
            }
        }

        SectionCard(title = "Facilities and Amenities", rowGap = 9, onEdit = onEdit) {
            FacilityRow("Air Conditioning (A/C)", yesNo(facilities?.aC))
            FacilityRow("Purified Water", yesNo(facilities?.purifiedWater))
            FacilityRow("Kitchen Hygiene", facilities?.kitchenHygiene?.let(::ratingLabel))
            FacilityRow("Seating Capacity", facilities?.seatCapacity)
            FacilityRow("Restaurant Cleanliness", facilities?.restaurantCleanliness?.let(::ratingLabel))
            FacilityRow("Car Parking Capacity", facilities?.carParkingCapacity)
            FacilityRow("Restroom Cleanliness", facilities?.restRoomCapacity?.let(::ratingLabel))
            FacilityRow("Restaurant Ambiance", facilities?.ambiance?.let(::ratingLabel))
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    rowGap: Int,
    onEdit: () -> Unit,
    rows: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardShadow(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(top = 5.dp, bottom = 18.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = ButtonLabel, modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onEdit)
                    .semantics { contentDescription = "Edit $title" }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "Edit", style = TextLink)
            }
        }
        Spacer(Modifier.height(1.dp))
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(rowGap.dp),
            content = rows
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String?) {
    Row {
        Text(text = label, style = DetailLabel, modifier = Modifier.width(122.dp))
        Text(text = value.orDash(), style = CompactFieldText, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun FacilityRow(label: String, value: String?) {
    Row {
        Text(text = label, style = CompactFieldText, modifier = Modifier.weight(1f))
        Text(text = value.orDash(), style = TextLink)
    }
}

@Composable
private fun LicenceRow(title: String, uploaded: Boolean) {
    val shape = RoundedCornerShape(6.dp)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = title, style = CompactFieldText, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(22.dp)
                .then(
                    if (uploaded) Modifier.background(BrandAmber, shape)
                    else Modifier.border(1.dp, Color.Black, shape)
                )
                .semantics { contentDescription = if (uploaded) "Uploaded" else "Not uploaded" },
            contentAlignment = Alignment.Center
        ) {
            if (uploaded) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/** The server's certificate type is the part name without its number, e.g. "GSTCertificate". */
private fun Business.hasCertificate(type: LicenceType): Boolean {
    val serverType = type.partName.substringBefore('_')
    return certificates.orEmpty().any {
        !it?.fileName.isNullOrBlank() &&
            it?.type?.substringBefore('_').equals(serverType, ignoreCase = true)
    }
}

private fun String?.orDash(): String = if (isNullOrBlank()) "-" else this

private fun yesNo(value: String?): String? = when (value?.uppercase()) {
    "YES" -> "Yes"
    "NO" -> "No"
    else -> value
}

/** "9000000000" as "90000 00000"; anything else as it is. */
private fun formatPhone(phone: String?): String {
    val number = phone.orDash()
    return if (number.length == 10 && number.all { it.isDigit() } && !number.startsWith("0")) {
        number.take(5) + " " + number.drop(5)
    } else number
}

class PreviewIOverviewViewModel(isLoading: Boolean = false) : IOverviewViewModel {
    override val uiState: StateFlow<OverviewUiState> =
        MutableStateFlow(
            OverviewUiState(
                business = if (isLoading) null else getSkeletonBusiness(),
                isLoading = isLoading
            )
        )

    override fun fetchOverviewDetails(businessId: String) {}

    override fun acceptBusiness(businessId: String) {}

    override fun declineBusiness(businessId: String) {}
    override fun resetAcceptFlags() {}

}
@Preview(widthDp = 412, heightDp = 1482)
@Composable
fun PreviewOverViewHomeScreen() {
    OverViewScreen(
        navController = rememberNavController(),
        viewModel = PreviewIOverviewViewModel(),
        businessId = "dsfgfdssf23",
        source = OverviewSource.HOME_SCREEN,
    )
}
@Preview(widthDp = 412, heightDp = 915)
@Composable
fun PreviewOverViewFacilitiesScreen() {
    OverViewScreen(
        navController = rememberNavController(),
        viewModel = PreviewIOverviewViewModel(),
        businessId = "dsfgfdssf23",
        source = OverviewSource.FACILITIES_SCREEN,
    )
}
