package com.example.mapapplication.ui.activities.jetpackUI.screens.payment

import android.os.Parcelable
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.R
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTextStyles
import kotlinx.parcelize.Parcelize
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data for the Payment Confirmation screen, built when the payment is confirmed.
 * [orderNumber] and [paymentMethod] are not sent by the backend yet; their parts of
 * the screen are hidden while they are null.
 */
@Parcelize
data class PaymentConfirmation(
    val orderNumber: String?,
    val amount: Double,
    val paymentMethod: String?,
    val transactionId: String?,
    val paidAtMillis: Long,
) : Parcelable

/*
 * Payment Confirmation (Payment Confirmation guidelines v1.0), shown after the payment
 * gateway confirms success. Positions follow the spec's 412 × 915 dp artboard:
 * amber header 0–362 dp with badge, title and order pill, then a white sheet with the
 * amount, the details card and the thank-you line. The Back to Home button is pinned
 * to the bottom; the sheet scrolls above it when the content does not fit.
 */

private val HeaderHeight = 362.dp
private val SheetRadius = 30.dp
private val SideMargin = 18.dp
private val ContentWidth = 376.dp
private const val ENTRANCE_MS = 400

@Composable
fun PaymentConfirmationScreen(
    confirmation: PaymentConfirmation,
    onBackToHome: () -> Unit,
) {
    val amountText = remember(confirmation.amount) { formatRupees(confirmation.amount) }
    val dateText = remember(confirmation.paidAtMillis) { formatPaidAt(confirmation.paidAtMillis) }
    val orderText = confirmation.orderNumber?.takeIf { it.isNotBlank() }

    // Accessibility: announce the result once when the screen appears.
    val view = LocalView.current
    LaunchedEffect(Unit) {
        val order = orderText?.let { " for order $it" }.orEmpty()
        @Suppress("DEPRECATION")
        view.announceForAccessibility("Payment confirmed. $amountText paid$order.")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Brand)
    ) {
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            // The sheet always reaches the button, even when its content is short.
            val minSheetHeight = (maxHeight - HeaderHeight).coerceAtLeast(0.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                SuccessHeader(orderText)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minSheetHeight)
                        .background(
                            AppColors.White,
                            RoundedCornerShape(topStart = SheetRadius, topEnd = SheetRadius)
                        )
                        .padding(horizontal = SideMargin),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(30.dp))   // amount block top 392
                    Text(text = "Amount Paid", style = AppTextStyles.PaymentAmountLabel)
                    AmountText(amountText)
                    Spacer(Modifier.height(18.dp))   // card top 472
                    DetailsCard(
                        paymentMethod = confirmation.paymentMethod,
                        transactionId = confirmation.transactionId,
                        dateText = dateText
                    )
                    Spacer(Modifier.height(46.dp))   // thank-you line top 712
                    ThankYouLine()
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        // Pinned button on white, 29 dp above the bottom edge (clear of the gesture bar).
        val navBottom = with(LocalDensity.current) {
            WindowInsets.navigationBars.getBottom(this).toDp()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.White)
                .padding(
                    start = SideMargin,
                    end = SideMargin,
                    top = 8.dp,
                    bottom = maxOf(29.dp, navBottom + 8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            BackToHomeButton(onClick = onBackToHome)
        }
    }
}

// ---------------------------------------------------------------- header

@Composable
private fun SuccessHeader(orderText: String?) {
    // Entrance: badge scales in and the burst fades in once (~400 ms); skipped when
    // the system has animations turned off ("reduce motion").
    val context = LocalContext.current
    val animate = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    var played by rememberSaveable { mutableStateOf(!animate) }
    val progress = remember { Animatable(if (played) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!played) {
            progress.animateTo(1f, tween(ENTRANCE_MS))
            played = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HeaderHeight),
        contentAlignment = Alignment.TopCenter
    ) {
        // Decorative burst, drawn at its artboard size behind the badge (0,0 on a 412 dp width).
        Image(
            painter = painterResource(R.drawable.ic_success_burst),
            contentDescription = null,
            modifier = Modifier
                .requiredSize(412.dp, HeaderHeight)
                .alpha(progress.value)
        )

        // Badge: 112 dp, top 105. Shadow drawn in code (0 8 20, 35% amber-brown).
        Image(
            painter = painterResource(R.drawable.ic_success_badge),
            contentDescription = null,
            modifier = Modifier
                .offset(y = 105.dp)
                .size(112.dp)
                .scale(0.6f + 0.4f * progress.value)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = AppColors.BadgeShadow,
                    spotColor = AppColors.BadgeShadow
                )
        )

        Text(
            text = "Payment Confirmed",
            style = AppTextStyles.PaymentTitle,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .offset(y = 232.dp)
                .padding(horizontal = SideMargin)
                .semantics { heading() }
        )

        if (orderText != null) {
            Box(
                modifier = Modifier
                    .offset(y = 288.dp)
                    .height(38.dp)
                    .widthIn(min = 120.dp)
                    .background(AppColors.White, RoundedCornerShape(19.dp))
                    .padding(horizontal = 16.dp)
                    .semantics { contentDescription = "Order number $orderText" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$orderText",
                    style = AppTextStyles.PaymentOrderPill,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

// ---------------------------------------------------------------- sheet

/** The amount never wraps or truncates: it steps down in size until it fits. */
@Composable
private fun AmountText(amountText: String) {
    var fontSize by remember(amountText) { mutableStateOf(AppTextStyles.PaymentAmount.fontSize) }
    Text(
        text = amountText,
        style = AppTextStyles.PaymentAmount.copy(fontSize = fontSize),
        maxLines = 1,
        softWrap = false,
        onTextLayout = { result ->
            if (result.didOverflowWidth && fontSize.value > 20f) fontSize = (fontSize.value - 2f).sp
        }
    )
}

@Composable
private fun DetailsCard(paymentMethod: String?, transactionId: String?, dateText: String) {
    val rows = buildList {
        paymentMethod?.takeIf { it.isNotBlank() }?.let {
            add(Triple(R.drawable.ic_payment_method_tile, "Payment Method", it))
        }
        transactionId?.takeIf { it.isNotBlank() }?.let {
            add(Triple(R.drawable.ic_transaction_id_tile, "Transaction ID", it))
        }
        add(Triple(R.drawable.ic_date_time_tile, "Date & Time", dateText))
    }

    Surface(
        modifier = Modifier.widthIn(max = ContentWidth).fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = AppColors.White,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            rows.forEachIndexed { index, (icon, label, value) ->
                if (index > 0) HorizontalDivider(thickness = 1.dp, color = AppColors.RowDivider)
                DetailRow(icon = icon, label = label, value = value)
            }
        }
    }
}

@Composable
private fun DetailRow(icon: Int, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .padding(vertical = 6.dp)
            // Read as "Payment method, UPI Google Pay"; the tile is decorative.
            .clearAndSetSemantics { contentDescription = "$label, ${value.replace("·", "")}" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(text = label, style = AppTextStyles.PaymentRowLabel)
            Text(text = value, style = AppTextStyles.PaymentRowValue, maxLines = 2)
        }
    }
}

@Composable
private fun ThankYouLine() {
    Row(
        modifier = Modifier.widthIn(max = ContentWidth),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Thank You for Your Payment!",
            style = AppTextStyles.PaymentThankYou,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(Modifier.width(8.dp))
        Image(
            painter = painterResource(R.drawable.ic_heart),
            contentDescription = null,
            modifier = Modifier.size(21.dp, 19.dp)
        )
    }
}

/** Amber 376 × 56 dp, radius 22; darkens slightly while pressed. */
@Composable
private fun BackToHomeButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .widthIn(max = ContentWidth)
            .fillMaxWidth()
            .height(56.dp)
            .semantics { role = Role.Button },
        shape = RoundedCornerShape(22.dp),
        color = if (pressed) lerp(AppColors.Brand, Color.Black, 0.08f) else AppColors.Brand,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = "Back to Home", style = AppTextStyles.PaymentButtonLabel)
        }
    }
}

// ---------------------------------------------------------------- formatting

/** ₹1,24,500.00: rupee symbol, two decimals, Indian digit grouping. */
private fun formatRupees(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(amount)

/** 24 Nov 2026, 9:41 AM in the customer's local time. */
private fun formatPaidAt(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH).format(Date(millis))
