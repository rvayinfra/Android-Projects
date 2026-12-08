package com.example.adminapp.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.adminapp.model.response.Address
import com.example.adminapp.model.response.ApprovalData
import com.example.adminapp.model.response.Business
import com.example.adminapp.model.response.CertificatesItem
import com.example.adminapp.model.response.OwnerInfo
import com.example.adminapp.utils.RestaurantTimings
import com.example.adminapp.utils.enums.MenuSession

@Composable
fun BusinessOverviewContent(business: Business, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OverviewCard(title = "Business Information") {
            InfoRow(label = "ID", value = business.id)
            InfoRow(label = "Type", value = business.type)
            InfoRow(label = "Restaurant Name", value = business.name)
            InfoRow(label = "Phone No", value = business.phoneNo)
        }

        OverviewCard(title = "Timings & Availability") {
            InfoRow(
                label = "Status",
                value = when {
                    business.temporarilyClosed == true -> "Temporarily closed"
                    business.isOpenNow == true -> "Open now"
                    business.isOpenNow == false -> "Closed now"
                    else -> "-"
                }
            )
            business.reopenAt?.let {
                InfoRow(label = "Reopens at", value = RestaurantTimings.displayReopenAt(it))
            }
            InfoRow(
                label = "Operating Hours",
                value = business.operatingHours.orEmpty().filterNotNull()
                    .joinToString(", ") { "${it.open ?: "?"}–${it.close ?: "?"}" }
                    .ifBlank { "Not set" }
            )
            business.sessionTimings.orEmpty().filterNotNull().forEach { t ->
                val label = MenuSession.entries.firstOrNull { it.name == t.session }?.label ?: t.session.orEmpty()
                InfoRow(label = label, value = "${t.open ?: "?"}–${t.close ?: "?"}")
            }
        }

        business.address?.let { address ->
            OverviewCard(title = "Business Address") {
                InfoRow(label = "Line 1", value = address.line1)
                InfoRow(label = "Line 2", value = address.line2?.toString())
                InfoRow(label = "Pin code", value = address.pincode)
                InfoRow(label = "District", value = address.district)
                InfoRow(label = "State", value = address.state)
            }
        }

        business.ownerInfo?.let { owner ->
            OverviewCard(title = "Owner Details") {
                InfoRow(label = "Name", value = owner.name)
                InfoRow(label = "Mobile No", value = owner.mobileNo)
                InfoRow(label = "Email Id", value = owner.emailId)
            }
        }

        business.certificates?.let { certs ->
            OverviewCard(title = "Business Certificates") {
                certs.filter { !it?.fileName.isNullOrBlank() }.forEach { cert ->
                    InfoRow(label = "${cert?.type ?: "Unknown"} ", value = cert?.number ?: "null")
                }
            }
        }
        business.approvalData?.let { approval ->
            OverviewCard(title = "Restaurant Amenities") {
                //InfoRow(label = "Seat Capacity", value = approval.seatCapacity ?: "10-15")
                InfoRow(label = "Ambiance", value = approval.ambiance ?: "None")
                InfoRow(label = "AC", value = approval.aC ?: "10-15")
                InfoRow(label = "Kitchen Hygiene", value = approval.kitchenHygiene ?: "10-15")
                InfoRow(label = "Restaurant Cleanliness", value = approval.restaurantCleanliness ?: "10-15")

            }
        }
    }
}

@Preview
@Composable
fun PreviewBusinessOverviewContent(){
    BusinessOverviewContent(business = getSkeletonBusiness())
}

fun getSkeletonBusiness() : Business{
    val business = Business(
        id = "677aa97d108d975c3ef2ebff",
        name = "demo Restaurant",
        phoneNo = "8500207004",
        type = "RESTAURANT",
        address = Address(
            line1 = "248/2",
            line2 = "Street 248/2",
            pincode = "562149",
            district = "Bengaluru",
            state = "Karnataka"
        ),
        ownerInfo = OwnerInfo(
            name = "demo Restaurant",
            mobileNo = "8500207044",
            emailId = "demorestaurant@gmail.com"
        ),
        certificates = getSkeletonCertificates(),
        approvalData = ApprovalData(
            //seatCapacity = "10-15",
            ambiance = "None",
            aC = "Yes",
            kitchenHygiene = "Good",
            restaurantCleanliness = "Average"
        )
    )
    return business
}

fun getSkeletonCertificates(): List<CertificatesItem>{
    return listOf(CertificatesItem(
        type = "FoodLicenseCerficate",
        fileName = "260e28bc-cb8a-44a1-9e11-d3ba91ed49fd_upload_7353263903421679986.jpg",
        number = "1234"
      ),
        CertificatesItem(
            type = "GSTCertificate",
            fileName = "097a9a21-1e1d-4e8f-8b87-5c24d52714d6_upload_1707201498151438029.jpg",
            number = "345"
        )
    )
}