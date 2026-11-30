package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapapplication.components.common.BrandButton
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTheme
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.Constants.Companion.PREF_BG_PERMISSION_REQUESTED
import com.example.mapapplication.utility.ObserveLiveData
import com.example.mapapplication.utility.OnLifecycleEvent
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.utility.findActivity
import com.example.mapapplication.viewmodel.MainActivityViewModel
import kotlinx.coroutines.delay

/** The backend validates 4-digit OTPs. The new design shows 6 boxes; change only this when the backend does. */
private const val OTP_LENGTH = 4
private const val RESEND_COOLDOWN_SECONDS = 30

/**
 * Ported from the old XML MainActivity with the same behavior:
 *  - The button validates the OTP, then fetches the token.
 *  - After the token is saved, walks through the foreground → background location
 *    permission flow, with the same dialogs, and finally opens the map.
 *  - On resume, if both permissions were granted (e.g. from Settings) and the token
 *    was fetched, opens the map.
 * New with the redesign: back / "Change" return to Login, and "Resend OTP" after 30s.
 */
@Composable
fun OtpRoute(
    mobileNumber: String,
    onVerified: () -> Unit,
    onChangeNumber: () -> Unit,
    viewModel: MainActivityViewModel = viewModel(factory = rememberAppViewModelFactory()),
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    var otpDigits by rememberSaveable { mutableStateOf(List(OTP_LENGTH) { "" }) }
    var isFetchTokenSuccess by rememberSaveable { mutableStateOf(false) }
    val loading by viewModel.loading.observeAsState(false)

    // Resend countdown; incrementing resendRound restarts it.
    var resendRound by rememberSaveable { mutableIntStateOf(0) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(RESEND_COOLDOWN_SECONDS) }
    LaunchedEffect(resendRound) {
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    val permissionFlow = remember(activity) { LocationPermissionFlow(activity) }

    permissionFlow.onAllGranted = {
        // Old navigateToMap()
        SharedPrefManager.setBooleanPreference(Constants.IS_LOGGED_IN, true)
        if (isFetchTokenSuccess) {
            isFetchTokenSuccess = false
            onVerified()
        }
    }

    permissionFlow.fineLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> permissionFlow.onFineLocationResult(granted) }

    permissionFlow.backgroundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permissionFlow.onBackgroundLocationResult() }

    // Old onResume()
    OnLifecycleEvent(Lifecycle.Event.ON_RESUME) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            permissionFlow.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) &&
            permissionFlow.hasPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) &&
            isFetchTokenSuccess
        ) {
            permissionFlow.onAllGranted()
        }
    }

    ObserveLiveData(viewModel.fetchTokenResponse) { response ->
        SharedPrefManager.setStringPreference(Constants.ACCESS_TOKEN, response.loginResponse?.token)
        isFetchTokenSuccess = true
        permissionFlow.checkLocationPermission()
    }

    ObserveLiveData(viewModel.error) { message ->
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    ObserveLiveData(viewModel.otpResent) { resent ->
        if (resent) {
            Toast.makeText(context, "OTP sent again", Toast.LENGTH_SHORT).show()
            otpDigits = List(OTP_LENGTH) { "" }
            secondsLeft = RESEND_COOLDOWN_SECONDS
            resendRound++
            viewModel.onOtpResentHandled()
        }
    }

    BackHandler(onBack = onChangeNumber)

    OtpScreen(
        mobileNumber = mobileNumber,
        otpDigits = otpDigits,
        onOtpDigitsChange = { digits ->
            otpDigits = digits
            viewModel.collectOtp(digits)
        },
        loading = loading,
        verified = isFetchTokenSuccess,
        resendSecondsLeft = secondsLeft,
        onResendClick = { if (mobileNumber.isNotEmpty()) viewModel.resendOtp(mobileNumber) },
        onBack = onChangeNumber,
        onChangeNumber = onChangeNumber,
        onVerifyClick = {
            if (!isFetchTokenSuccess) {
                val otp = otpDigits.joinToString("")
                if (otp.length == OTP_LENGTH) {
                    viewModel.validateOtp(otp)
                } else {
                    Toast.makeText(context, "Please enter valid OTP", Toast.LENGTH_SHORT).show()
                }
            } else {
                permissionFlow.checkLocationPermission()
            }
        }
    )

    PermissionDialogs(permissionFlow)
}

@Composable
fun OtpScreen(
    mobileNumber: String,
    otpDigits: List<String>,
    onOtpDigitsChange: (List<String>) -> Unit,
    loading: Boolean,
    verified: Boolean,
    resendSecondsLeft: Int,
    onResendClick: () -> Unit,
    onBack: () -> Unit,
    onChangeNumber: () -> Unit,
    onVerifyClick: () -> Unit,
) {
    AuthScaffold(showFeatures = false, onBack = onBack, headerHeightFraction = 0.4f) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Verify OTP",
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Enter the ${otpDigits.size}-digit code sent to",
                fontSize = 15.sp,
                color = AppColors.TextPrimary
            )
            if (mobileNumber.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatMobileNumber(mobileNumber),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.TextPrimary
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Change",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.TextPrimary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable(onClick = onChangeNumber)
                    )
                }
            }
            Spacer(Modifier.height(28.dp))

            OtpInputRow(otpDigits = otpDigits, onOtpDigitsChange = onOtpDigitsChange)

            Spacer(Modifier.height(28.dp))
            BrandButton(
                // After the token is fetched, the old screen's button re-ran the permission check.
                text = if (verified) "Continue" else "Verify OTP",
                onClick = onVerifyClick,
                loading = loading
            )

            Spacer(Modifier.height(28.dp))
            Text(
                text = "Didn't receive the code?",
                fontSize = 14.sp,
                color = AppColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            if (resendSecondsLeft > 0) {
                Text(
                    text = "Resend OTP in %02d:%02d".format(resendSecondsLeft / 60, resendSecondsLeft % 60),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Resend OTP",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextPrimary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable(enabled = !loading, onClick = onResendClick)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** "9876543210" → "+91 98765 43210" */
private fun formatMobileNumber(number: String): String =
    if (number.length == 10) "+91 ${number.take(5)} ${number.drop(5)}" else "+91 $number"

@Composable
private fun OtpInputRow(
    otpDigits: List<String>,
    onOtpDigitsChange: (List<String>) -> Unit,
) {
    val focusRequesters = remember(otpDigits.size) { List(otpDigits.size) { FocusRequester() } }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
    ) {
        otpDigits.forEachIndexed { index, digit ->
            OtpBox(
                value = digit,
                isLast = index == otpDigits.lastIndex,
                focusRequester = focusRequesters[index],
                onValueChange = { input ->
                    val newDigit = input.filter(Char::isDigit).take(1)
                    if (newDigit == digit) return@OtpBox
                    onOtpDigitsChange(otpDigits.toMutableList().also { it[index] = newDigit })
                    // Same auto-focus rules as the old TextWatcher
                    if (newDigit.length == 1 && index < otpDigits.lastIndex) {
                        focusRequesters[index + 1].requestFocus()
                    } else if (newDigit.isEmpty() && index > 0) {
                        focusRequesters[index - 1].requestFocus()
                    }
                },
                onNext = {
                    if (index < otpDigits.lastIndex) focusRequesters[index + 1].requestFocus()
                }
            )
        }
    }
}

@Composable
private fun OtpBox(
    value: String,
    isLast: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onNext: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            color = AppColors.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        ),
        cursorBrush = SolidColor(AppColors.Brand),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (isLast) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        modifier = Modifier
            .width(56.dp)
            .height(62.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppColors.Background, shape)
                    .border(
                        width = if (focused) 2.dp else 1.5.dp,
                        color = if (focused) AppColors.InputBorderFocused else AppColors.InputBorder,
                        shape = shape
                    ),
                contentAlignment = Alignment.Center
            ) { inner() }
        }
    )
}

// -------------------- LOCATION PERMISSIONS (unchanged) --------------------

private enum class PermissionDialog { None, Rationale, GoToSettings, BackgroundExplanation }

/**
 * Holds the permission steps of the old MainActivity. A plain class (not local
 * functions) so the steps can call each other in any order, like the old methods.
 */
private class LocationPermissionFlow(private val activity: Activity) {

    lateinit var fineLauncher: ManagedActivityResultLauncher<String, Boolean>
    lateinit var backgroundLauncher: ManagedActivityResultLauncher<String, Boolean>
    var onAllGranted: () -> Unit = {}

    var dialog by mutableStateOf(PermissionDialog.None)
    /** Snapshot of the "already asked once" flag taken when the background dialog is shown. */
    var backgroundAlreadyRequested by mutableStateOf(false)
        private set

    fun hasPermission(permission: String) =
        ActivityCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_GRANTED

    private fun shouldShowRationale(permission: String) =
        ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)

    fun checkLocationPermission() {
        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            if (shouldShowRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                dialog = PermissionDialog.Rationale
            } else {
                requestLocationPermission()
            }
        } else {
            checkBackgroundLocation()
        }
    }

    fun requestLocationPermission() {
        fineLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    fun checkBackgroundLocation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (hasPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
                onAllGranted()
            } else {
                showBackgroundPermissionExplanationDialog()
            }
        } else {
            onAllGranted()
        }
    }

    private fun showBackgroundPermissionExplanationDialog() {
        backgroundAlreadyRequested =
            SharedPrefManager.getBooleanPreference(PREF_BG_PERMISSION_REQUESTED)
        dialog = PermissionDialog.BackgroundExplanation
    }

    fun requestBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        } else {
            requestLocationPermission()
        }
    }

    /** Old onRequestPermissionsResult → MY_PERMISSIONS_REQUEST_LOCATION */
    fun onFineLocationResult(granted: Boolean) {
        if (granted) {
            checkBackgroundLocation()
        } else {
            showPermissionDeniedDialog(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    /** Old onRequestPermissionsResult → MY_PERMISSIONS_REQUEST_BACKGROUND_LOCATION */
    fun onBackgroundLocationResult() {
        checkBackgroundLocation()
    }

    private fun showPermissionDeniedDialog(permission: String) {
        if (!shouldShowRationale(permission)) {
            dialog = PermissionDialog.GoToSettings
        } else {
            Toast.makeText(activity, "Permission denied", Toast.LENGTH_LONG).show()
        }
    }

    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", activity.packageName, null)
        activity.startActivity(intent)
    }

    fun onBackgroundAllowClicked() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !backgroundAlreadyRequested) {
            // First attempt → system popup
            SharedPrefManager.setBooleanPreference(PREF_BG_PERMISSION_REQUESTED, true)
            requestBackgroundLocationPermission()
        } else {
            // Second attempt → settings
            openAppSettings()
        }
    }

    fun onBackgroundExitClicked() {
        Toast.makeText(activity, "Background location permission is mandatory", Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun PermissionDialogs(flow: LocationPermissionFlow) {
    val dismiss = { flow.dialog = PermissionDialog.None }

    when (flow.dialog) {
        PermissionDialog.None -> Unit

        PermissionDialog.Rationale -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text("Location Permission Needed") },
            text = { Text("This app needs location permission to continue") },
            confirmButton = {
                TextButton(onClick = { dismiss(); flow.requestLocationPermission() }) { Text("OK") }
            }
        )

        PermissionDialog.GoToSettings -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text("Permission Required") },
            text = { Text("Please enable permission from settings") },
            confirmButton = {
                TextButton(onClick = { dismiss(); flow.openAppSettings() }) { Text("Go to Settings") }
            }
        )

        PermissionDialog.BackgroundExplanation -> AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            title = { Text("Allow Background Location") },
            text = {
                Text(
                    "This app requires background location access to function properly. " +
                            "Without this permission, you will not be able to continue."
                )
            },
            confirmButton = {
                TextButton(onClick = { dismiss(); flow.onBackgroundAllowClicked() }) { Text("Allow") }
            },
            dismissButton = {
                TextButton(onClick = { dismiss(); flow.onBackgroundExitClicked() }) { Text("Exit") }
            }
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun OtpScreenPreview() {
    AppTheme {
        OtpScreen(
            mobileNumber = "9876543210",
            otpDigits = listOf("4", "7", "", ""),
            onOtpDigitsChange = {},
            loading = false,
            verified = false,
            resendSecondsLeft = 30,
            onResendClick = {},
            onBack = {},
            onChangeNumber = {},
            onVerifyClick = {},
        )
    }
}
