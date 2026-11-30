package com.example.mapapplication.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mapapplication.model.responses.LoginResponse
import com.example.mapapplication.model.responses.LoginTokenResponse
import com.example.mapapplication.model.responses.SignInResponse
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.model.responses.SignUpResponse
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivityViewModel(val mainRepository: MainRepository, val context: Context) :
    ViewModel() {

    val otp = MutableLiveData<String>()
    val loading = MutableLiveData(false)

    private val _otpValidationResponse = MutableLiveData<SignUpResponse>()
    val otpValidationResponse: LiveData<SignUpResponse> = _otpValidationResponse

    private val _fetchTokenResponse = MutableLiveData<LoginTokenResponse>()
    val fetchTokenResponse: LiveData<LoginTokenResponse> = _fetchTokenResponse

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    /** True once after a successful resend; the screen calls [onOtpResentHandled] after reacting. */
    private val _otpResent = MutableLiveData(false)
    val otpResent: LiveData<Boolean> = _otpResent

    fun collectOtp(digits: List<String>) {
        otp.value = digits.joinToString("")
    }

    /**
     * Requests a new OTP. There is no dedicated resend endpoint, so this calls the
     * same `customer/login` API as "Get OTP" and saves the same prefs as Login does.
     */
    fun resendOtp(mobileNumber: String) {
        loading.value = true
        mainRepository.doCustomerLogin(mobileNumber)
            .enqueue(object : Callback<SignInResponse> {

                override fun onResponse(
                    call: Call<SignInResponse>,
                    response: Response<SignInResponse>
                ) {
                    loading.value = false
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        SharedPrefManager.setStringPreference(Constants.MOBILE_NUMBER, mobileNumber)
                        SharedPrefManager.setStringPreference(Constants.USER_ID, body.customerSignInResponse?.userId)
                        SharedPrefManager.setStringPreference(Constants.DEVICE_ID, body.customerSignInResponse?.deviceId)
                        _otpResent.value = true
                    } else {
                        Log.e("MainActivityViewModel", "Resend OTP failed: HTTP ${response.code()}")
                        _error.value = "Could not resend OTP"
                    }
                }

                override fun onFailure(call: Call<SignInResponse>, t: Throwable) {
                    loading.value = false
                    _error.value = t.message
                }
            })
    }

    fun onOtpResentHandled() {
        _otpResent.value = false
    }

    fun validateOtp(otp: String) {
        loading.value = true

        mainRepository
            .otpValidation(
                SharedPrefManager.getStringPreference(Constants.USER_ID),
                otp
            )
            .enqueue(object : Callback<SignUpResponse> {

                override fun onResponse(
                    call: Call<SignUpResponse>,
                    response: Response<SignUpResponse>
                ) {
                    if (response.isSuccessful &&
                        response.body()?.customerSignUpResponse?.code == "33"
                    ) {
                        fetchTokenAPI()
                    } else {
                        loading.value = false
                        _error.value = "OTP validation failed"
                    }
                }

                override fun onFailure(call: Call<SignUpResponse>, t: Throwable) {
                    loading.value = false
                    _error.value = t.message
                }
            })
    }

    private fun fetchTokenAPI() {
        mainRepository.fetchToken(
            SharedPrefManager.getStringPreference(Constants.USER_ID),
            SharedPrefManager.getStringPreference(Constants.DEVICE_ID)
        )
            .enqueue(object : Callback<LoginTokenResponse> {

                override fun onResponse(
                    call: Call<LoginTokenResponse>,
                    response: Response<LoginTokenResponse>
                ) {
                    loading.value = false
                    if (response.isSuccessful && response.body() != null) {
                        _fetchTokenResponse.value = response.body()
                    } else {
                        _error.value = "Token fetch failed"
                    }
                }

                override fun onFailure(call: Call<LoginTokenResponse>, t: Throwable) {
                    loading.value = false
                    _error.value = t.message
                }
            })
    }
}