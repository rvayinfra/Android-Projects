package com.example.mapapplication.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.ui.Theme.AppColors
import java.util.Locale

/* Shared building blocks for the menu (HomeScreen) and cart (CartScreen) designs. */

val VegGreen = Color(0xFF1E9E48)
val NonVegRed = Color(0xFFD32F2F)
val LightDivider = Color(0xFFEFEFEF)
val SearchBackground = Color(0xFFF1F1F1)

enum class FoodType { VEG, NON_VEG, UNKNOWN }

/** menutype from /getMenuList: "VEG" is veg, anything else set (NON_VEG, EGG…) is non-veg. */
fun foodTypeOf(menuType: String?): FoodType {
    val type = menuType?.trim()?.uppercase(Locale.ROOT)
    return when {
        type.isNullOrEmpty() -> FoodType.UNKNOWN
        type == "VEG" || type == "VEGETARIAN" -> FoodType.VEG
        else -> FoodType.NON_VEG
    }
}

/** Indian veg / non-veg mark: coloured square with a dot. Nothing for unknown types. */
@Composable
fun FoodTypeIcon(menuType: String?, modifier: Modifier = Modifier) {
    val color = when (foodTypeOf(menuType)) {
        FoodType.VEG -> VegGreen
        FoodType.NON_VEG -> NonVegRed
        FoodType.UNKNOWN -> return
    }
    Box(
        modifier = modifier
            .size(15.dp)
            .border(1.5.dp, color, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(7.dp)
                .background(color, CircleShape)
        )
    }
}

/** Orange "ADD⁺" button. */
@Composable
fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .widthIn(min = 84.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AppColors.Brand)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "ADD",
            color = AppColors.OnBrand,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "+",
            color = AppColors.OnBrand,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 6.dp)
        )
    }
}

/** Orange "−  2  +" stepper. */
@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AppColors.Brand),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepperIcon(Icons.Filled.Remove, "Decrease", onDecrement)
        Text(
            text = quantity.toString(),
            color = AppColors.OnBrand,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.widthIn(min = 18.dp)
        )
        StepperIcon(Icons.Filled.Add, "Increase", onIncrement)
    }
}

@Composable
private fun StepperIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = AppColors.OnBrand, modifier = Modifier.size(16.dp))
    }
}

/** White round "<" button used on the orange headers. */
@Composable
fun BackCircleButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(AppColors.Background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = AppColors.TextPrimary,
            modifier = Modifier.size(30.dp)
        )
    }
}

/** Rounded photo, or a grey placeholder while it downloads / if there is none. */
@Composable
fun FoodImage(bitmap: Bitmap?, size: Dp, modifier: Modifier = Modifier) {
    val imageModifier = modifier
        .size(size)
        .clip(RoundedCornerShape(12.dp))
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = imageModifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = imageModifier.background(SearchBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Restaurant,
                contentDescription = null,
                tint = AppColors.TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(size / 3)
            )
        }
    }
}

private val IndianLocale = Locale("en", "IN")

/** 2313.0 → "₹2,313", 117.45 → "₹117.45" */
fun Double.toRupeeText(): String {
    val rounded = Math.round(this * 100) / 100.0
    return if (rounded % 1.0 == 0.0) {
        "₹" + String.format(IndianLocale, "%,d", rounded.toLong())
    } else {
        "₹" + String.format(IndianLocale, "%,.2f", rounded)
    }
}

/** Restaurant ETA for headers: "15 min", or null while it isn't calculated ("ETA" placeholder). */
fun String?.etaOrNull(): String? =
    this?.trim()?.takeIf { it.isNotEmpty() && !it.equals("ETA", ignoreCase = true) }
