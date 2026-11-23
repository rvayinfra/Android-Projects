package com.example.mapapplication.ui.activities.jetpackUI.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mapapplication.model.menuList.CartItem
import com.example.mapapplication.ui.Theme.BottleGreen
import com.example.mapapplication.ui.Theme.CoolLightGrey
import com.example.mapapplication.utility.PlateType
import com.example.mapapplication.viewmodel.RestaurantViewModel
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(viewModel: RestaurantViewModel, navController: NavController) {
    val cartItems = viewModel.cartItems
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val subTotal = viewModel.getSubtotal()
    val discount = viewModel.getDiscountAmount()
    val cgst = viewModel.getCGST()
    val sgst = viewModel.getSGST()
    val totalAmount = viewModel.getFinalTotal()
    val totalAmountWithGST = viewModel.getFinalTotalWithGST()
    var showCookingDialog by remember { mutableStateOf(false) }
    var cookingNote by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        //viewModel.getCustomerTokenAPI()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CoolLightGrey)
            //.padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // 🔹 Top App Bar with back button
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Your Cart",
                        style = MaterialTheme.typography.titleMedium, // Smaller font size
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )

            // Scrollable content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Cart Items

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(5.dp)
                ) {
                    Column(modifier = Modifier.padding(5.dp)) {
                        // List of items
                        cartItems.entries.forEach { (_, cartItem) ->
                            CartItemRow(
                                cartItem = cartItem,
                                onIncrement = {
                                    viewModel.incrementItem(cartItem.item, cartItem.plateType)
                                },
                                onDecrement = {
                                    viewModel.decrementItem(cartItem.item, cartItem.plateType)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // 🔹 Row: Add More Items + Cooking Instructions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                               // .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Add More Items Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CoolLightGrey)
                                    .clickable { navController.popBackStack() }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add",
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Items", fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp)) // Space between buttons

                            // Cooking Instructions Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CoolLightGrey)
                                    .clickable { showCookingDialog = true }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cooking Instructions", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Coupon Input
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        //.padding(8.dp)
                        .clickable {
                            if (appliedCoupon == null) {
                                // Navigate to CouponScreen only if no coupon is applied
                                navController.navigate("coupon")
                            } else {
                                // If coupon is applied, clear it
                                //viewModel.clearCoupon()
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = com.example.mapapplication.R.drawable.coupon_icon),
                                contentDescription = "Coupon Icon",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (appliedCoupon != null) "Coupon Applied: ${appliedCoupon?.code}" else "Apply Coupon",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Icon(
                            imageVector = if (appliedCoupon == null) Icons.Default.ArrowForward else Icons.Filled.Clear,
                            contentDescription = if (appliedCoupon != null) "Remove Coupon" else "Go to Coupon Screen",
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable {
                                    if (appliedCoupon != null) {
                                        viewModel.clearCoupon()
                                    } else {
                                        navController.navigate("coupon")
                                    }
                                }
                        )
                    }
                }
               /* Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = couponCode,
                        onValueChange = { couponCode = it.uppercase() },
                        label = { Text("Enter Coupon Code") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 20.sp,
                            letterSpacing = 1.sp
                        ),
                        trailingIcon = {
                            val isCodeEntered = couponCode.isNotBlank()
                            Text(
                                text = "APPLY",
                                color = if (isCodeEntered) Color.Blue else Color.Gray,
                                modifier = Modifier
                                    .then(
                                        if (isCodeEntered) {
                                            Modifier.clickable {
                                                // Apply coupon logic here
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(end = 16.dp)
                            )
                        }
                    )
                }*/

                Spacer(modifier = Modifier.height(12.dp))

                // Amount Breakdown
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    Column {
                        AmountRow(label = "Subtotal", amount = subTotal)
                        if (discount > 0.0) {
                            AmountRow(label = "Discount", amount = -discount) // negative sign to show deduction
                        }
                        AmountRow(label = "CGST (2.5%)", amount = cgst)
                        AmountRow(label = "SGST (2.5%)", amount = sgst)
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        AmountRow(label = "Total", amount = totalAmountWithGST, bold = true)
                    }
                }
            }

            // Fixed bottom total
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = WindowInsets.navigationBars
                            .asPaddingValues()
                            .calculateBottomPadding() + 16.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        viewModel.createOrderRequestAPI()
                        //createOrderRequest(cartItems, appliedCoupon?.code, subTotal,discount,totalAmount, viewModel)
                        //viewModel.triggerPayment(totalAmount)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BottleGreen), // Swiggy-like green
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(50.dp)
                ) {
                    Text(
                        text = "Pay ₹%.2f".format(totalAmountWithGST),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp)
                    )
                }
            }
        }


        // Call the bottom sheet dialog
        CookingNoteBottomSheet(
            showCookingDialog = showCookingDialog,
            onDismiss = { showCookingDialog = false },
            cookingNote = cookingNote,
            onNoteChange = { cookingNote = it }
        )
    }
}


@Composable
fun CartItemRow(
    cartItem: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val itemName = cartItem.item?.name ?: "Unnamed"

    val itemText =
        if (cartItem.item?.isHalfPlateEnabled == true) {
            "$itemName ${cartItem.plateType.name}"
        } else {
            itemName
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = itemText,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
        ) {
            IconButton(onClick = onDecrement) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease")
            }
            Text(cartItem.quantity.toString())
            IconButton(onClick = onIncrement) {
                Icon(Icons.Default.Add, contentDescription = "Increase")
            }
        }

        Text(
            text = "₹%.2f".format(cartItem.rowTotal()),
            modifier = Modifier.padding(start = 10.dp),
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall
        )
    }
}


@Composable
fun AmountRow(label: String, amount: Double, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodySmall
        )
        Text(
            text = "₹%.2f".format(amount),
            style = if (bold) MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookingNoteBottomSheet(
    showCookingDialog: Boolean,
    onDismiss: () -> Unit,
    cookingNote: String,
    onNoteChange: (String) -> Unit
) {
    if (showCookingDialog) {
        ModalBottomSheet(
            onDismissRequest = { onDismiss() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Cooking Instructions",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Borderless input
                BasicTextField(
                    value = cookingNote,
                    onValueChange = onNoteChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .padding(8.dp),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 18.sp,
                        color = Color.Black
                    ),
                    decorationBox = { innerTextField ->
                        if (cookingNote.isEmpty()) {
                            Text(
                                "e.g. Less spicy, no onions",
                                style = LocalTextStyle.current.copy(
                                    fontSize = 18.sp,
                                    color = Color.Gray
                                )
                            )
                        }
                        innerTextField()
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = {
                        onNoteChange("")
                        //onDismiss()
                    }) {
                        Text("Clear")
                    }
                    TextButton(onClick = { onDismiss() }) {
                        Text("OK")
                    }
                }
            }
        }
    }
}
