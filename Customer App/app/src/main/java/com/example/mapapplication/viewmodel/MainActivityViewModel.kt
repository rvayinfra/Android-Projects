package com.example.mapapplication.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mapapplication.model.responses.LoginResponse
import com.example.mapapplication.model.responses.LoginTokenResponse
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

    fun collectOtp(digits: List<String>) {
        otp.value = digits.joinToString("")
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