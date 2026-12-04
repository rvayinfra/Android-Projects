package com.example.mapapplication.ui.activities.jetpackUI.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mapapplication.components.BackCircleButton
import com.example.mapapplication.components.FoodTypeIcon
import com.example.mapapplication.components.LightDivider
import com.example.mapapplication.components.QuantityStepper
import com.example.mapapplication.components.VegGreen
import com.example.mapapplication.components.etaOrNull
import com.example.mapapplication.components.toRupeeText
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.model.menuList.CartItem
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.utility.PlateType
import com.example.mapapplication.viewmodel.RestaurantViewModel

private val CartSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val OutlineColor = Color(0xFFE3E3E3)
private val BillBackground = Color(0xFFF6F6F6)

/** "Your Order": cart items, add more, coupon, bill summary and the Place Order bar. */
@Composable
fun CartScreen(
    viewModel: RestaurantViewModel,
    navController: NavController,
    restaurant: RecyclerData? = null
) {
    val cartItems = viewModel.cartItems
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val itemTotal = viewModel.getSubtotal()
    val discount = viewModel.getDiscountAmount()
    val gst = viewModel.getCGST() + viewModel.getSGST()
    val toPay = viewModel.getFinalTotalWithGST()

    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val entries = cartItems.entries.toList()

    // Height of the floating Place Order bar (incl. navigation bar inset), so the
    // end of the list (Bill Summary) can always scroll fully above it
    val density = LocalDensity.current
    var placeOrderBarHeight by remember { mutableStateOf(110.dp) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Brand)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ---------------- Orange header ----------------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackCircleButton(onClick = { backDispatcher?.onBackPressed() })
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Your Order",
                        color = AppColors.OnBrand,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    val subtitle = listOfNotNull(
                        restaurantNameOrNull(),
                        restaurant?.estimatedTime.etaOrNull()?.let { "ETA $it" }
                    ).joinToString(" · ")
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            color = AppColors.OnBrand.copy(alpha = 0.75f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // ---------------- White sheet ----------------
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = CartSheetShape,
                color = AppColors.Background
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 8.dp,
                        bottom = placeOrderBarHeight + 16.dp // room for the Place Order bar
                    )
                ) {
                    if (entries.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = "Your cart is empty.",
                                color = AppColors.TextSecondary,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    }

                    itemsIndexed(entries, key = { _, entry -> entry.key }) { index, (_, cartItem) ->
                        CartItemRow(
                            cartItem = cartItem,
                            onIncrement = { viewModel.incrementItem(cartItem.item, cartItem.plateType) },
                            onDecrement = { viewModel.decrementItem(cartItem.item, cartItem.plateType) }
                        )
                        if (index != entries.lastIndex) {
                            HorizontalDivider(color = LightDivider)
                        }
                    }

                    item(key = "actions") {
                        Box(modifier = Modifier.padding(top = 16.dp)) {
                            OutlinedPill(Icons.Filled.Add, "Add more items") {
                                navController.popBackStack()
                            }
                        }
                    }

                    item(key = "coupon") {
                        CouponCard(
                            appliedCode = appliedCoupon?.code,
                            discount = discount,
                            onOpen = { navController.navigate("coupon") },
                            onRemove = { viewModel.clearCoupon() }
                        )
                    }

                    item(key = "bill") {
                        BillSummary(
                            itemTotal = itemTotal,
                            discount = discount,
                            gst = gst,
                            toPay = toPay
                        )
                    }
                }
            }
        }

        // ---------------- Total + Place Order, above the navigation bar ----------------
        PlaceOrderBar(
            total = toPay,
            enabled = entries.isNotEmpty(),
            onPlaceOrder = { viewModel.createOrderRequestAPI() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { size ->
                    placeOrderBarHeight = with(density) { size.height.toDp() }
                }
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

/** Global set by HomeScreen; may be unset after process death. */
private fun restaurantNameOrNull(): String? =
    runCatching { restaurantName }.getOrNull()?.takeIf { it.isNotBlank() && it != "null" }

@Composable
private fun CartItemRow(
    cartItem: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val food = cartItem.item
    val name = food?.name ?: "Unnamed"
    val title = if (food?.isHalfPlateEnabled == true) {
        "$name (${if (cartItem.plateType == PlateType.HALF) "Half" else "Full"})"
    } else {
        name
    }

    Column(modifier = Modifier.padding(vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            FoodTypeIcon(food?.menuType, modifier = Modifier.padding(top = 3.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = AppColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${cartItem.unitPrice().toRupeeText()} each",
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            QuantityStepper(cartItem.quantity, onDecrement, onIncrement)
        }
        Text(
            text = cartItem.rowTotal().toRupeeText(),
            color = AppColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 6.dp)
        )
    }
}

@Composable
private fun OutlinedPill(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = AppColors.Background,
        border = BorderStroke(1.dp, OutlineColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = AppColors.Brand, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun CouponCard(
    appliedCode: String?,
    discount: Double,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        onClick = { if (appliedCode == null) onOpen() },
        shape = RoundedCornerShape(14.dp),
        color = AppColors.Background,
        border = BorderStroke(1.dp, OutlineColor),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ConfirmationNumber,
                contentDescription = null,
                tint = AppColors.Brand,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (appliedCode == null) "Coupons" else "Coupon applied: $appliedCode",
                    color = AppColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (appliedCode == null) {
                        "Apply a coupon to save on this order"
                    } else {
                        "You save ${discount.toRupeeText()}"
                    },
                    color = if (appliedCode == null) AppColors.TextSecondary else VegGreen,
                    fontSize = 13.sp
                )
            }
            if (appliedCode == null) {
                Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Open coupons", tint = AppColors.TextPrimary)
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove coupon", tint = AppColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun BillSummary(itemTotal: Double, discount: Double, gst: Double, toPay: Double) {
    Column(modifier = Modifier.padding(top = 22.dp)) {
        Text(
            text = "Bill Summary",
            color = AppColors.TextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BillBackground)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            BillRow("Item total", itemTotal.toRupeeText())
            if (discount > 0.0) {
                BillRow("Coupon discount", "−" + discount.toRupeeText(), valueColor = VegGreen)
            }
            BillRow("GST (govt. taxes)", gst.toRupeeText())
            HorizontalDivider(color = OutlineColor, modifier = Modifier.padding(vertical = 4.dp))
            BillRow("To pay", toPay.toRupeeText(), bold = true)
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = AppColors.TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = if (bold) AppColors.TextPrimary else AppColors.TextSecondary,
            fontSize = if (bold) 16.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = if (bold) 16.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun PlaceOrderBar(
    total: Double,
    enabled: Boolean,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Black,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = total.toRupeeText(),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "TOTAL",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }
            Surface(
                onClick = onPlaceOrder,
                enabled = enabled,
                shape = RoundedCornerShape(12.dp),
                color = if (enabled) AppColors.Brand else AppColors.Brand.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Place Order", color = AppColors.OnBrand, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = AppColors.OnBrand)
                }
            }
        }
    }
}
