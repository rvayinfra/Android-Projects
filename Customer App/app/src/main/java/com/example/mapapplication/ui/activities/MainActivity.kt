package com.example.mapapplication.ui.activities

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.ui.AppBarConfiguration
import androidx.core.app.ActivityCompat
import com.example.mapapplication.databinding.ActivityMainBinding
import android.Manifest
import android.app.Activity
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.ViewModelProvider
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.Constants.Companion.PREF_BG_PERMISSION_REQUESTED
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.LoginViewModel
import com.example.mapapplication.viewmodel.MainActivityViewModel



class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainActivityViewModel

    private var isFetchTokenSuccess = false
    private var otp = ""

    companion object {
        private const val MY_PERMISSIONS_REQUEST_LOCATION = 99
        private const val MY_PERMISSIONS_REQUEST_BACKGROUND_LOCATION = 66
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        createViewModelInstance()
        setupOtpInputs()
        setupObservers()

        binding.start.setOnClickListener {
            if (!isFetchTokenSuccess) {
                if (otp.length == 4) {
                    viewModel.validateOtp(otp)
                } else {
                    Toast.makeText(this, "Please enter valid OTP", Toast.LENGTH_SHORT).show()
                }
            } else {
                checkLocationPermission()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            val hasForeground =
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            val hasBackground =
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            if (hasForeground && hasBackground && isFetchTokenSuccess) {
                navigateToMap()
            }
        }
    }
    // -------------------- OTP HANDLING --------------------

    private fun setupOtpInputs() {
        val editTexts = listOf(
            binding.otpDigit1,
            binding.otpDigit2,
            binding.otpDigit3,
            binding.otpDigit4
        )

        editTexts.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && index < editTexts.size - 1) {
                        editTexts[index + 1].requestFocus()
                    } else if (s.isNullOrEmpty() && index > 0) {
                        editTexts[index - 1].requestFocus()
                    }

                    otp = editTexts.joinToString("") { it.text.toString() }
                    viewModel.collectOtp(editTexts.map { it.text.toString() })
                }
            })
        }
    }

    // -------------------- OBSERVERS --------------------

    private fun setupObservers() {

        viewModel.loading.observe(this) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.fetchTokenResponse.observe(this) { response ->
            SharedPrefManager.setStringPreference(
                Constants.ACCESS_TOKEN,
                response.loginResponse?.token
            )
            isFetchTokenSuccess = true
            checkLocationPermission()
        }

        viewModel.error.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_LONG).show()
        }
    }

    // -------------------- VIEWMODEL --------------------

    private fun createViewModelInstance() {
        val mainRepository = MainRepository(this)
        viewModel = ViewModelProvider(
            this,
            MainViewModelFactory(mainRepository, this)
        )[MainActivityViewModel::class.java]
    }

    // -------------------- LOCATION PERMISSIONS --------------------

    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            ) {
                AlertDialog.Builder(this)
                    .setTitle("Location Permission Needed")
                    .setMessage("This app needs location permission to continue")
                    .setPositiveButton("OK") { _, _ ->
                        requestLocationPermission()
                    }
                    .show()
            } else {
                requestLocationPermission()
            }
        } else {
            checkBackgroundLocation()
        }
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            MY_PERMISSIONS_REQUEST_LOCATION
        )
    }

    private fun checkBackgroundLocation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                navigateToMap()
            } else {
                showBackgroundPermissionExplanationDialog()
            }

        } else {
            navigateToMap()
        }
    }

    private fun requestBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
                MY_PERMISSIONS_REQUEST_BACKGROUND_LOCATION
            )
        } else {
            requestLocationPermission()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {

            MY_PERMISSIONS_REQUEST_LOCATION -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED
                ) {
                    // Foreground granted → explain background
                    checkBackgroundLocation()
                } else {
                    showPermissionDeniedDialog(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                }
            }

            MY_PERMISSIONS_REQUEST_BACKGROUND_LOCATION -> {
                // NOTE: On Android 11+, this callback may NOT be triggered
                checkBackgroundLocation()
            }
        }
    }

    private fun showPermissionDeniedDialog(permission: String) {
        if (!ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            AlertDialog.Builder(this)
                .setTitle("Permission Required")
                .setMessage("Please enable permission from settings")
                .setPositiveButton("Go to Settings") { _, _ ->
                    launchPermissionSettings()
                }
                .show()
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_LONG).show()
        }
    }

    private fun launchPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
        startActivity(intent)
    }

    private fun showBackgroundPermissionExplanationDialog() {

        val alreadyRequested = SharedPrefManager
            .getBooleanPreference(PREF_BG_PERMISSION_REQUESTED)

        AlertDialog.Builder(this)
            .setTitle("Allow Background Location")
            .setMessage(
                "This app requires background location access to function properly. " +
                        "Without this permission, you will not be able to continue."
            )
            .setCancelable(false)
            .setPositiveButton("Allow") { _, _ ->

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !alreadyRequested) {
                    // First attempt → system popup
                    SharedPrefManager.setBooleanPreference(
                        PREF_BG_PERMISSION_REQUESTED,
                        true
                    )
                    requestBackgroundLocationPermission()
                } else {
                    // Second attempt → settings
                    openAppSettingsForBackgroundPermission()
                }
            }
            .setNegativeButton("Exit") { _, _ ->
                Toast.makeText(
                    this,
                    "Background location permission is mandatory",
                    Toast.LENGTH_LONG
                ).show()
            }
            .show()
    }

    private fun openAppSettingsForBackgroundPermission() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", packageName, null)
        startActivity(intent)
    }

    // -------------------- NAVIGATION --------------------

    private fun navigateToMap() {
        SharedPrefManager.setBooleanPreference(Constants.IS_LOGGED_IN, true)
        //startActivity(Intent(this, HomeActivity::class.java))
        startActivity(Intent(this, MapActivity::class.java))
        isFetchTokenSuccess = false
        finish()
    }
}



//class MainActivity : AppCompatActivity() {
//
//    private lateinit var appBarConfiguration: AppBarConfiguration
//    private lateinit var binding: ActivityMainBinding
//    private lateinit var viewModel : MainActivityViewModel
//    var otp = ""
//
//    companion object {
//        private const val MY_PERMISSIONS_REQUEST_LOCATION = 99
//        private const val MY_PERMISSIONS_REQUEST_BACKGROUND_LOCATION = 66
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        binding = ActivityMainBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//        createViewModelInstance()
//        val editTexts = listOf(
//            binding.otpDigit1,
//            binding.otpDigit2,
//            binding.otpDigit3,
//            binding.otpDigit4
//        )
//        for (i in editTexts.indices) {
//            editTexts[i].addTextChangedListener(object : TextWatcher {
//                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
//
//                override fun afterTextChanged(s: Editable?) {
//                    if (s?.length == 1 && i < editTexts.size - 1) {
//                        editTexts[i + 1].requestFocus()
//                    } else if (s?.isEmpty() == true && i > 0) {
//                        editTexts[i - 1].requestFocus()
//                    }
//                }
//            })
//        }
//        editTexts.last().doOnTextChanged { _, _, _, _ ->
//            otp = editTexts.joinToString("") { it.text.toString() }
//            viewModel.collectOtp(editTexts.map { it.text.toString() })
//        }
//        viewModel.loading.observe(this){
//            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
//        }
//
//        binding.start.setOnClickListener { view ->
//            viewModel.validateOtp(otp)
//            viewModel.fetchTokenResponse.observe(this){
//                Log.d("OTP validation response is ", ""+it?.loginResponse?.token)
//                SharedPrefManager.setStringPreference(Constants.ACCESS_TOKEN, it?.loginResponse?.token)
//                checkLocationPermission()
//              //  Toast.makeText(this,it?.loginResponse?.token,Toast.LENGTH_LONG).show()
//            }
//            //checkBackgroundLocation()
//            //checkLocationPermission()
//            /*startActivity(Intent(this, MapActivity::class.java))
//            finish()*/
//        }
//    }
//
//
//    private fun createViewModelInstance(){
//        val mainRepository = MainRepository(this)
//        viewModel = ViewModelProvider(this, MainViewModelFactory(mainRepository, this))
//            .get(MainActivityViewModel::class.java)
//    }
//    private fun checkLocationPermission() {
//        if (ActivityCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//            // Should we show an explanation?
//            if (ActivityCompat.shouldShowRequestPermissionRationale(
//                    this, Manifest.permission.ACCESS_FINE_LOCATION
//                )
//            ) {
//                // Show an explanation to the user *asynchronously* -- don't block
//                // this thread waiting for the user's response! After the user
//                // sees the explanation, try again to request the permission.
//                Log.d("Permission ", " If shouldShowRequestPermissionRationale")
//                AlertDialog.Builder(this)
//                    .setTitle("Location Permission Needed")
//                    .setMessage("This app needs the Location permission, please accept to use location functionality")
//                    .setPositiveButton(
//                        "OK"
//                    ) { _, _ ->
//                        //Prompt the user once explanation has been shown
//                        requestLocationPermission()
//                    }
//                    .create()
//                    .show()
//            } else {
//                // No explanation needed, we can request the permission.
//                Log.d("Permission ", " Else shouldShowRequestPermissionRationale")
//                requestLocationPermission()
//            }
//        } else {
//            Log.d("Permission ", " Else Else shouldShowRequestPermissionRationale")
//            /*startActivity(Intent(this, MapActivity::class.java))
//            finish()*/
//            checkBackgroundLocation()
//        }
//    }
//
//    private fun requestLocationPermission() {
//        ActivityCompat.requestPermissions(
//            this, arrayOf(
//                Manifest.permission.ACCESS_FINE_LOCATION,
//            ), MY_PERMISSIONS_REQUEST_LOCATION
//        )
//    }
//    private fun checkBackgroundLocation() {
//        if (ActivityCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_BACKGROUND_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//                Log.d("Permission ", " Background not granted")
//                requestBackgroundLocationPermission()
//        } else {
//            startActivity(Intent(this, MapActivity::class.java))
//            finish()
//        }
//    }
//    private fun requestBackgroundLocationPermission() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            ActivityCompat.requestPermissions(
//                this,
//                arrayOf(
//                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
//                ),
//                MY_PERMISSIONS_REQUEST_BACKGROUND_LOCATION
//            )
//        } else {
//            ActivityCompat.requestPermissions(
//                this,
//                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
//                MY_PERMISSIONS_REQUEST_LOCATION
//            )
//        }
//    }
//    override fun onRequestPermissionsResult(
//        requestCode: Int,
//        permissions: Array<out String>,
//        grantResults: IntArray
//    ) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        when (requestCode) {
//            MY_PERMISSIONS_REQUEST_LOCATION -> {
//                // If request is cancelled, the result arrays are empty.
//                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//
//                    // permission is granted,
//                    // location-related task you need to do.
//                    Log.d("Permission ", " Granted")
//                    if (ContextCompat.checkSelfPermission(
//                            this, Manifest.permission.ACCESS_FINE_LOCATION
//                        ) == PackageManager.PERMISSION_GRANTED
//                    ) {
//                        Log.d("Permission ", " Granted1")
//                        /*startActivity(Intent(this, MapActivity::class.java))
//                        finish()*/
//                        checkBackgroundLocation()
//                    }
//                } else {
//                    // permission denied,  Disable the
//                    // functionality that depends on this permission.
//                    Toast.makeText(this, "permission denied", Toast.LENGTH_LONG).show()
//
//                    // Check if we are in a state where the user has denied the permission and
//                    // selected Don't ask again
//                    if (!ActivityCompat.shouldShowRequestPermissionRationale(
//                            this,
//                            Manifest.permission.ACCESS_FINE_LOCATION
//                        )
//                    ) {
//                        AlertDialog.Builder(this)
//                            .setTitle("Go To Settings ")
//                            .setMessage("Please Allow location permission from Settings")
//                            .setPositiveButton(
//                                "OK"
//                            ) { _, _ ->
//                                launchPermissionSettings(this)
//                            }
//                            .create()
//                            .show()
//                        Log.d("Permission ", " Denied")
//                    }
//                }
//                return
//            }
//            MY_PERMISSIONS_REQUEST_BACKGROUND_LOCATION -> {
//                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                    if (ContextCompat.checkSelfPermission(
//                            this, Manifest.permission.ACCESS_FINE_LOCATION
//                        ) == PackageManager.PERMISSION_GRANTED
//                    ) {
//                        startActivity(Intent(this, MapActivity::class.java))
//                        finish()
//                        //checkBackgroundLocation()
//                    }
//                } else {
//                    Toast.makeText(this, "background permission denied", Toast.LENGTH_LONG).show()
//                    Log.d("Permission ", " background " + ActivityCompat.shouldShowRequestPermissionRationale(
//                        this,
//                        Manifest.permission.ACCESS_BACKGROUND_LOCATION
//                    ))
//                    if (!ActivityCompat.shouldShowRequestPermissionRationale(
//                            this,
//                            Manifest.permission.ACCESS_BACKGROUND_LOCATION
//                        )
//                    ) {
//                        AlertDialog.Builder(this)
//                            .setTitle("Go To Settings ")
//                            .setMessage("Please Allow location All time permission from Settings")
//                            .setPositiveButton(
//                                "OK"
//                            ) { _, _ ->
//                                launchPermissionSettings(this)
//                            }
//                            .create()
//                            .show()
//                    }
//                }
//                return
//            }
//        }
//    }
//
//    private fun launchPermissionSettings(activity: Activity) {
//        val intent = Intent()
//        intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
//        intent.data = Uri.fromParts("package", activity.packageName, null)
//        activity.startActivity(intent)
//    }
//}