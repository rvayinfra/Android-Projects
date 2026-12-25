package com.example.mapapplication.ui.Theme

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.mapapplication.R

/**
 * Bundled fonts from the design specs (do not rely on system fonts).
 * Poppins: headings, labels, buttons. Noto Sans: body text and inputs,
 * and the fallback for Indian-language text.
 */
object AppFonts {
    val Poppins = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_medium, FontWeight.Medium),
        Font(R.font.poppins_semibold, FontWeight.SemiBold),
        Font(R.font.poppins_bold, FontWeight.Bold),
    )
    val NotoSans = FontFamily(
        Font(R.font.noto_sans_regular, FontWeight.Normal),
        Font(R.font.noto_sans_medium, FontWeight.Medium),
    )
}

/** Text styles from the screen specs. Sizes are sp, line heights as specified. */
object AppTextStyles {
    // ---- Shared ----
    /** Primary pill button label, e.g. "Get OTP". */
    val ButtonLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        color = AppColors.Black,
    )

    // ---- Auth header (Login spec, section 4) ----
    /**
     * Deliberately differs from the spec (13 sp, letter-spacing 4.05, text spanning 222 of the
     * 250 pill): smaller and tighter, so the text spans ~200 and has ~25 dp each side of the pill.
     */
    val Tagline = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 3.5.sp,
        color = AppColors.White,
    )
    val FeatureLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        color = AppColors.Black,
    )

    // ---- Login sheet ----
    val ScreenHeading = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        color = AppColors.Black,
    )
    val Subtitle = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        color = AppColors.Black,
    )
    val CountryCode = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        color = AppColors.Black,
    )
    /** Typed phone number; the placeholder uses the same style in [AppColors.PlaceholderGrey]. */
    val PhoneInput = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        color = AppColors.Black,
    )
    // ---- OTP screen (OTP spec, section 4) ----
    // Font, weight, size and colour follow the spec. The spec's line heights
    // (15/24, 14/25) are intentionally left out so the OTP screen's spacing stays as it is.
    /** "Enter the 4-digit code sent to". */
    val OtpSubtitle = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        color = AppColors.Black,
    )
    /** Phone number and the underlined "Change" link. */
    val OtpPhone = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        color = AppColors.Black,
    )
    val OtpDigit = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        color = AppColors.Black,
    )
    /** "Didn't receive the code?" */
    val ResendPrompt = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = AppColors.SecondaryGrey,
    )
    /** "Resend OTP in 00:30" (and the tappable "Resend OTP"). */
    val ResendTimer = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        color = AppColors.Black,
    )

    // ---- Landing screen, no destination yet (Landing spec, section 4) ----
    /** "Welcome to rVay!" */
    val LandingHeading = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        color = AppColors.Black,
    )
    /**
     * "Enter your destination to discover...". The spec says 16/23; the screen keeps its
     * existing 22 line height so the layout spacing does not change.
     */
    val LandingSubtitle = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = AppColors.SecondaryGrey,
    )
    /** "No U-Turns" / "No Sudden Stops" / "Easy Access", centred under the tiles. */
    val LandingPointLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = AppColors.Black,
    )

    // ---- Home screen, restaurants listed (Home guidelines, section 2) ----
    /** "Tap on the restaurant of your choice" above the list. */
    val SheetHeading = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = AppColors.Black,
    )
    /** Restaurant card title; stays on one line. */
    val RestaurantName = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = AppColors.Black,
    )
    /** Rating, distance and ETA on the restaurant card. */
    val RestaurantMeta = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = AppColors.Black,
    )
    // ---- Order status sheet (Order Status guidelines v2.0, section 9) ----
    // Font, weight, size, colour and letter-spacing follow the spec. Line heights are
    // left as the screen already had them so the sheet's spacing does not change.
    /** Distance, You'll reach in, Order Status, OTP instruction. */
    val OrderSmallLabel = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** 47.9 km, 74 min. */
    val OrderMetricValue = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        color = AppColors.Black,
    )
    /** Order Placed / Order Accepted / Preparing / Ready to Serve. */
    val OrderStatus = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        color = AppColors.Black,
    )
    /** The four OTP digits. */
    val OrderOtp = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        letterSpacing = 8.sp,
        color = AppColors.Black,
    )
    /** "You may choose to come back after some time..." */
    val OrderMessage = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = AppColors.SecondaryGrey,
    )
    /** "Order Summary". */
    val OrderSectionTitle = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = AppColors.Black,
    )
    /** "View items (3)", underlined where used. */
    val OrderLink = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = AppColors.Black,
    )
    val OrderRestaurantName = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = AppColors.Black,
    )
    val OrderAddress = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** "Total Amount". */
    val OrderTotalLabel = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = AppColors.SecondaryGrey,
    )
    /** ₹771.75 */
    val OrderAmount = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = AppColors.Black,
    )

    // ---- Restaurant menu screen (Menu guidelines v1.0, section 5) ----
    val MenuRestaurantName = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = AppColors.Black,
    )
    /** Cuisine / description line under the restaurant name. */
    val MenuCuisine = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** Rating in the menu header (Poppins Medium 16, black). */
    val MenuRating = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = AppColors.Black,
    )
    /** Distance and "ETA" label in the menu header (Poppins Regular 14, grey); same size as the restaurant card. */
    val MenuMetaLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** ETA value inside the "ETA 15 min" text: black, same Regular weight. */
    val MenuMetaValue = SpanStyle(
        color = AppColors.Black,
    )
    /** "Search dishes in <restaurant>" placeholder. */
    val MenuSearchHint = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** "Veg" / "Non-veg" next to the switches. */
    val MenuToggleLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        color = AppColors.Black,
    )
    /** Category heading, e.g. "All Items". */
    val MenuSectionHeading = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        color = AppColors.Black,
    )
    val MenuDishName = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        color = AppColors.Black,
    )
    val MenuDishPrice = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = AppColors.Black,
    )
    /** "ADD" on the amber button. */
    val MenuAddLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = AppColors.Black,
    )
    /** "Menu" on the black floating button. */
    val MenuButtonLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        color = AppColors.White,
    )
    /** "2 items · ₹658" on the cart bar. */
    val CartBarSummary = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = AppColors.White,
    )
    /** "From <restaurant>" on the cart bar. */
    val CartBarSource = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = AppColors.White,
    )
    /** "View Cart" on the cart bar. */
    val CartBarAction = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = AppColors.Brand,
    )

    // ---- Cart screen (Cart guidelines v1.0, section 2) ----
    /** "Your Order" in the amber header. */
    val CartTitle = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        color = AppColors.Black,
    )
    /** "Spice Route Dhaba · ETA 15 min"; colour is set where used (spec gives none). */
    val CartHeaderSubtitle = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
    )
    val CartItemName = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        color = AppColors.Black,
    )
    /** "₹329 each". */
    val CartUnitPrice = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** Item total under the stepper. */
    val CartItemTotal = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = AppColors.Black,
    )
    /** Quantity inside the amber stepper (shared by Menu and Cart). */
    val StepperQuantity = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = AppColors.Black,
    )
    /** "Add more items", "Coupons". */
    val CartRowTitle = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = AppColors.Black,
    )
    /** "Apply a coupon to save on this order". */
    val CartRowSubtitle = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** "Bill Summary". */
    val CartSectionHeading = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = AppColors.Black,
    )
    /** Item total, GST... labels in the bill card. */
    val BillLabel = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        color = AppColors.Grey800,
    )
    /** Amounts in the bill card. */
    val BillValue = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = AppColors.Black,
    )
    /** Final "To pay" line (label and amount). */
    val BillToPay = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = AppColors.Black,
    )
    /** Total on the black Place Order bar. */
    val BarTotal = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = AppColors.White,
    )
    /** "TOTAL" under the bar total, letter-spaced 0.06 em. */
    val BarCaption = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        letterSpacing = 0.06.em,
        color = AppColors.BarCaptionGrey,
    )
    /** "Place Order". */
    val PlaceOrderLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = AppColors.Black,
    )

    // ---- Payment Confirmation screen (Payment Confirmation guidelines v1.0, section 5) ----
    /** "Payment Confirmed". */
    val PaymentTitle = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 46.sp,
        color = AppColors.Black,
    )
    /** "#RV20481" in the white pill. */
    val PaymentOrderPill = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = AppColors.Black,
    )
    /** "Amount Paid". */
    val PaymentAmountLabel = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** "₹487.00". */
    val PaymentAmount = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 46.sp,
        color = AppColors.Black,
    )
    /** Payment Method, Transaction ID, Date & Time. */
    val PaymentRowLabel = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 15.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** Value under each row label. */
    val PaymentRowValue = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
        color = AppColors.Black,
    )
    /** "Thank You for Your Payment!" */
    val PaymentThankYou = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        color = AppColors.Black,
    )
    /** "Back to Home". */
    val PaymentButtonLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = AppColors.Black,
    )

    // ---- Account screen (Account spec v12) ----
    /** "Home" in the white back pill. */
    val AccountBackLabel = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = AppColors.Black,
    )
    /** "Account". */
    val AccountTitle = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        color = AppColors.Black,
    )
    /** Menu row name, e.g. "My Details". */
    val AccountRowName = TextStyle(
        fontFamily = AppFonts.Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        color = AppColors.Black,
    )
    /** Menu row subtitle, e.g. "Name, Mobile, Email". */
    val AccountRowSubtitle = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = AppColors.PlaceholderGrey,
    )
    /** "rVay version 1.0.0". */
    val AccountVersion = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = AppColors.PlaceholderGrey,
    )

    /** Legal footer; links use Medium + underline on top of this. */
    val Terms = TextStyle(
        fontFamily = AppFonts.NotoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = AppColors.SecondaryGrey,
    )
}
