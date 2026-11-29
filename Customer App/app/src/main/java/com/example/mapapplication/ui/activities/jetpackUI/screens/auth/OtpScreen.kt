package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapapplication.R
import com.example.mapapplication.components.common.LoadingOverlay
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.Constants.Companion.PREF_BG_PERMISSION_REQUESTED
import com.example.mapapplication.utility.ObserveLiveData
import com.example.mapapplication.utility.OnLifecycleEvent
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.utility.findActivity
import com.example.mapapplication.viewmodel.MainActivityViewModel

private const val OTP_LENGTH = 4

/**
 * Ported from the old XML MainActivity with the same behavior:
 *  - Start validates the 4-digit OTP, then fetches the token.
 *  - After the token is saved, walks through the foreground → background location
 *    permission flow, with the same dialogs, and finally opens the map.
 *  - On resume, if both permissions were granted (e.g. from Settings) and the token
 *    was fetched, opens the map.
 */
@Composable
fun OtpRoute(
    onVerified: () -> Unit,
    viewModel: MainActivityViewModel = viewModel(factory = rememberAppViewModelFactory()),
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    var otpDigits by rememberSaveable { mutableStateOf(List(OTP_LENGTH) { "" }) }
    var isFetchTokenSuccess by rememberSaveable { mutableStateOf(false) }
    val loading by viewModel.loading.observeAsState(false)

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

    OtpScreen(
        otpDigits = otpDigits,
        onOtpDigitsChange = { digits ->
            otpDigits = digits
            viewModel.collectOtp(digits)
        },
        loading = loading,
        onStartClick = {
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
    otpDigits: List<String>,
    onOtpDigitsChange: (List<String>) -> Unit,
    loading: Boolean,
    onStartClick: () -> Unit,
) {
    val focusRequesters = remember { List(otpDigits.size) { FocusRequester() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            Text(
                text = stringResource(R.string.enter_otp),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Spacer(Modifier.height(40.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

        Button(
            onClick = onStartClick,
            modifier = Modifier.align(Alignment.Center),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Brand,
                contentColor = AppColors.OnBrand
            )
        ) {
            Text(stringResource(R.string.start))
        }

        LoadingOverlay(visible = loading)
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
    val shape = RoundedCornerShape(8.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            color = AppColors.TextPrimary,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        ),
        cursorBrush = SolidColor(AppColors.TextPrimary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (isLast) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        modifier = Modifier
            .size(48.dp)
            .focusRequester(focusRequester),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppColors.Background, shape)
                    .border(2.dp, AppColors.OtpBorder, shape),
                contentAlignment = Alignment.Center
            ) { inner() }
        }
    )
}

// -------------------- LOCATION PERMISSIONS --------------------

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

@Preview(showBackground = true)
@Composable
private fun OtpScreenPreview() {
    OtpScreen(
        otpDigits = listOf("1", "2", "", ""),
        onOtpDigitsChange = {},
        loading = false,
        onStartClick = {},
    )
}
