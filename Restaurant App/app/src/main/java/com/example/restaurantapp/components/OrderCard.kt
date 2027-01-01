package com.example.restaurantapp.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.model.response.OrdersListItem
import com.example.restaurantapp.ui.theme.BrandAmber
import com.example.restaurantapp.ui.theme.CardLabel
import com.example.restaurantapp.ui.theme.CardText
import com.example.restaurantapp.ui.theme.CardTitle
import com.example.restaurantapp.ui.theme.DisabledFill
import com.example.restaurantapp.ui.theme.ErrorRed
import com.example.restaurantapp.ui.theme.FieldErrorText
import com.example.restaurantapp.ui.theme.OtpDigit
import com.example.restaurantapp.ui.theme.PlaceholderGrey
import com.example.restaurantapp.ui.theme.Poppins
import com.example.restaurantapp.ui.theme.SecondaryTextGrey
import com.example.restaurantapp.utils.OrderEta
import com.example.restaurantapp.utils.OrderFormat

private val CardShape = RoundedCornerShape(28.dp)
private val OtpBoxShape = RoundedCornerShape(14.dp)
private const val OTP_BOXES = 4

/**
 * White order card. The header opens and closes the details. The buttons depend on the order's
 * status: Reject / Accept, Mark as Ready, or (opened only) the customer's OTP with Complete Order.
 */
@Composable
fun OrderCard(
    order: OrdersListItem,
    isExpanded: Boolean,
    eta: OrderEta?,
    /** False while an update of any order is running. */
    actionsEnabled: Boolean,
    isUpdating: Boolean,
    otp: String,
    otpError: String?,
    isOtpWrong: Boolean,
    onExpandClick: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onReady: () -> Unit,
    onOtpChange: (String) -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = order.orderStatus?.uppercase()
    val shadowColor = Color.Black.copy(alpha = 0.5f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, CardShape, ambientColor = shadowColor, spotColor = shadowColor)
            .background(Color.White)
            .animateContentSize()
    ) {
        OrderCardHeader(order, status, isExpanded, eta, onExpandClick)

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            if (isExpanded) {
                CardDivider()
                CustomerRow(order.customerMobileNo)
                CardDivider()
                OrderItems(order)
                CardDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 9.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Total", style = CardLabel)
                    Text(text = OrderFormat.total(order), style = CardTitle)
                }
            }

            when (status) {
                "CREATED" -> {
                    Spacer(Modifier.height(if (isExpanded) 5.dp else 0.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CardButton(
                            text = "Reject",
                            onClick = onReject,
                            enabled = actionsEnabled,
                            outlined = true,
                            modifier = Modifier.weight(1f)
                        )
                        CardButton(
                            text = "Accept",
                            onClick = onAccept,
                            enabled = actionsEnabled,
                            loading = isUpdating,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }

                "ACCEPTED" -> {
                    Spacer(Modifier.height(if (isExpanded) 5.dp else 0.dp))
                    CardButton(
                        text = "Mark as Ready",
                        onClick = onReady,
                        enabled = actionsEnabled,
                        loading = isUpdating,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                }

                "PREPARED" -> if (isExpanded) {
                    CardDivider()
                    CompleteOrderSection(
                        otp = otp,
                        otpError = otpError,
                        isOtpWrong = isOtpWrong,
                        actionsEnabled = actionsEnabled,
                        isUpdating = isUpdating,
                        onOtpChange = onOtpChange,
                        onComplete = onComplete
                    )
                }

                else -> if (isExpanded) Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun OrderCardHeader(
    order: OrdersListItem,
    status: String?,
    isExpanded: Boolean,
    eta: OrderEta?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = if (isExpanded) "Collapse" else "Expand",
                onClick = onClick
            )
            .padding(start = 20.dp, top = 15.dp, end = 20.dp, bottom = 13.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = order.customerName?.takeIf { it.isNotBlank() } ?: "Customer",
                style = CardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = orderNumber(order.orderId.orEmpty()), style = CardText)
            Text(
                text = if (status == "COMPLETED") OrderFormat.completed(order)
                else OrderFormat.arrival(eta),
                style = CardText
            )
            if (!isExpanded) {
                Text(
                    text = OrderFormat.itemsSummary(order),
                    style = CardText,
                    color = SecondaryTextGrey,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            if (!isExpanded) {
                Text(text = OrderFormat.total(order), style = CardTitle, maxLines = 1)
                Spacer(Modifier.height(15.dp))
            } else {
                Spacer(Modifier.height(3.dp))
            }
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp
                else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/** "Order No. 01012027483915" with the last six digits, which staff compare, in black. */
private fun orderNumber(orderId: String) = buildAnnotatedString {
    withStyle(SpanStyle(color = SecondaryTextGrey)) {
        append("Order No. ")
        append(orderId.dropLast(6))
    }
    withStyle(SpanStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium)) {
        append(orderId.takeLast(6))
    }
}

@Composable
private fun CardDivider() = HorizontalDivider(thickness = 1.dp, color = DisabledFill)

@Composable
private fun CustomerRow(mobileNo: String?) {
    val context = LocalContext.current
    val number = mobileNo?.takeIf { it.isNotBlank() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = "Customer", style = CardLabel)
            Text(
                text = number?.let(OrderFormat::phone) ?: "Phone number not available",
                style = CardText,
                color = SecondaryTextGrey
            )
        }
        if (number != null) {
            Row(
                modifier = Modifier
                    .size(104.dp, 42.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.Black, CircleShape)
                    .clickable(role = Role.Button) {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
                            )
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(context, "No phone app found", Toast.LENGTH_SHORT).show()
                        }
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Phone,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(text = "Call", style = CardLabel, maxLines = 1)
            }
        }
    }
}

@Composable
private fun OrderItems(order: OrdersListItem) {
    Column(
        modifier = Modifier.padding(top = 12.dp, bottom = 11.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = "Items", style = CardLabel, modifier = Modifier.padding(bottom = 2.dp))
        order.items.orEmpty().filterNotNull().forEach { item ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${item.quantity ?: 0} x",
                    style = CardText,
                    color = SecondaryTextGrey
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = OrderFormat.itemName(item),
                    style = CardText,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Text(text = OrderFormat.rupees(item.price), style = CardLabel, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CompleteOrderSection(
    otp: String,
    otpError: String?,
    isOtpWrong: Boolean,
    actionsEnabled: Boolean,
    isUpdating: Boolean,
    onOtpChange: (String) -> Unit,
    onComplete: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    Column(
        modifier = Modifier
            .keepAboveKeyboard()
            .padding(top = 9.dp, bottom = 16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Customer OTP", style = CardLabel, modifier = Modifier.weight(1f))
            OtpField(
                otp = otp,
                isWrong = isOtpWrong,
                enabled = !isUpdating,
                onOtpChange = {
                    onOtpChange(it)
                    if (it.length == OTP_BOXES) focusManager.clearFocus()
                }
            )
        }
        if (otpError != null) {
            Text(
                text = otpError,
                style = FieldErrorText,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
        Spacer(Modifier.height(if (otpError != null) 10.dp else 16.dp))
        CardButton(
            text = "Complete Order",
            onClick = onComplete,
            enabled = actionsEnabled && otp.length == OTP_BOXES && !isOtpWrong,
            loading = isUpdating,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** One hidden text field drawn as four boxes, so typing, deleting and pasting work as usual. */
@Composable
private fun OtpField(
    otp: String,
    isWrong: Boolean,
    enabled: Boolean,
    onOtpChange: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    BasicTextField(
        value = otp,
        onValueChange = onOtpChange,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        modifier = Modifier.semantics { contentDescription = "Customer OTP, 4 digits" },
        decorationBox = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(OTP_BOXES) { index ->
                    Box(
                        modifier = Modifier
                            .size(40.dp, 44.dp)
                            .border(
                                width = if (isWrong) 2.dp else 1.dp,
                                color = if (isWrong) ErrorRed else Color.Black,
                                shape = OtpBoxShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = otp.getOrNull(index)?.toString().orEmpty(), style = OtpDigit)
                    }
                }
            }
        }
    )
}

/** Pill button, 44 high: amber, or white with a black outline. */
@Composable
private fun CardButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
    loading: Boolean = false
) {
    val active = enabled || loading
    val contentColor = if (active) Color.Black else PlaceholderGrey
    val shaped = modifier
        .height(44.dp)
        .clip(CircleShape)
    Box(
        modifier = (
            if (outlined) shaped.border(1.dp, contentColor, CircleShape)
            else shaped.background(if (active) BrandAmber else DisabledFill)
            ).clickable(enabled = enabled && !loading, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
        } else {
            Text(text = text, style = CardLabel, color = contentColor, maxLines = 1)
        }
    }
}
