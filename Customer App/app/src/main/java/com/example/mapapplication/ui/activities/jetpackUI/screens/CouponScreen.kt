package com.example.mapapplication.ui.activities.jetpackUI.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mapapplication.model.requests.CouponValidateRequest
import com.example.mapapplication.model.requests.CouponValidationRequest
import com.example.mapapplication.model.responses.CouponListItem
import com.example.mapapplication.ui.Theme.CoolLightGrey
import com.example.mapapplication.viewmodel.RestaurantViewModel
import kotlinx.coroutines.launch

@Composable
fun CouponScreen(viewModel: RestaurantViewModel, navController: NavController) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val coupons by viewModel.coupons.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var couponCode by remember { mutableStateOf("") }
    val navigateToCart by viewModel.navigateToCart.collectAsState()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
             viewModel.fetchDiscountCouponsAPI() //  API call
        }
    }
    LaunchedEffect(navigateToCart) {
        if (navigateToCart) {
            navController.popBackStack("cart", inclusive = false)
            viewModel.resetNavigation()
        }
    }
    if (isLoading) {
        // Loading Indicator
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CoolLightGrey)
                .padding(16.dp)
        ) {
            // TextField to Enter Coupon Code
            OutlinedTextField(
                value = couponCode,
                onValueChange = { couponCode = it },
                label = { Text("Enter coupon code") },
                modifier = Modifier
                    .fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    TextButton(onClick = {
                        val couponValidationRequest = CouponValidationRequest(couponCode,viewModel.getTotalCartAmount())
                        val couponValidateRequest = CouponValidateRequest()
                        couponValidateRequest.couponValidationRequest = couponValidationRequest
                        //viewModel.validateCoupon(context,couponValidateRequest)
                    }) {
                        Text("Apply")
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Coupons List
            LazyColumn {
                items(coupons) { coupon ->
                    CouponItem(coupon = coupon){ selectedCoupon ->
                        applyCoupon(context, viewModel, selectedCoupon)
                    }
                }
            }
        }
    }
}

@Composable
fun CouponItem(coupon: CouponListItem?, onApplyClick: (CouponListItem) -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { coupon?.let { onApplyClick(it) } },
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = coupon?.code.toString(), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = coupon?.description.toString())
        }
    }
}
fun applyCoupon(context: Context, viewModel: RestaurantViewModel, coupon: CouponListItem?) {

    if (viewModel.getSubtotal() >= (coupon?.minOrderValue as Double)) {
        viewModel.validateDiscountCouponAPI(coupon)
    } else {
        Toast.makeText(context, "Minimum order amount is ₹${coupon.minOrderValue}", Toast.LENGTH_SHORT).show()
    }
}