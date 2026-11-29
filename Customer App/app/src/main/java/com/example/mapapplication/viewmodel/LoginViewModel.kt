package com.example.mapapplication.viewmodel

import android.app.Application
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mapapplication.R
import com.example.mapapplication.model.errorBody.RestaurantErrorBody
import com.google.gson.Gson
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.model.requests.CustomerSignUpRequest
import com.example.mapapplication.model.requests.SignUpRequest
import com.example.mapapplication.model.responses.CustomerSignUpResponse
import com.example.mapapplication.model.responses.SignInResponse
import com.example.mapapplication.model.responses.SignUpResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class LoginViewModel(
    private val repository: MainRepository,
    private val context: Context
) : ViewModel() {

    val mobileNumber = MutableLiveData<String>("")
    val loginResponse = MutableLiveData<SignInResponse>()
    val loading = MutableLiveData(false)

    private val _mobileErrorVisible = MutableLiveData(false)
    val mobileErrorVisible: LiveData<Boolean> = _mobileErrorVisible

    /** Message from the server when it rejects the login; null = show the default "Invalid Phone Number". */
    private val _serverErrorMessage = MutableLiveData<String?>(null)
    val serverErrorMessage: LiveData<String?> = _serverErrorMessage

    fun onLoginClicked() {
        val mobile = mobileNumber.value ?: ""
        _serverErrorMessage.value = null

        if (!isValidMobile(mobile)) {
            _mobileErrorVisible.value = true
            return
        }

        _mobileErrorVisible.value = false
        callLoginApi(mobile)
    }

    private fun showLoginRejected(response: Response<SignInResponse>) {
        val rawError = try { response.errorBody()?.string() } catch (e: Exception) { null }
        Log.e("LoginViewModel", "Login rejected: HTTP ${response.code()} body=$rawError")

        val serverMessage = parseErrorMessage(rawError)
            ?: response.body()?.customerSignInResponse?.message
        _serverErrorMessage.value = serverMessage
            ?: if (response.code() >= 500) context.getString(R.string.error_generic) else null
        _mobileErrorVisible.value = true
    }

    /** Accepts either {"CustomerSignInResponse":{"message":..}} or a flat {"message":..}. */
    private fun parseErrorMessage(json: String?): String? {
        if (json.isNullOrBlank()) return null
        val gson = Gson()
        return try {
            gson.fromJson(json, SignInResponse::class.java)?.customerSignInResponse?.message
                ?: gson.fromJson(json, RestaurantErrorBody::class.java)?.message
        } catch (e: Exception) {
            null
        }?.takeIf { it.isNotBlank() }
    }

    private fun isValidMobile(mobile: String): Boolean {
        return mobile.length == 10 && Patterns.PHONE.matcher(mobile).matches()
    }

    private fun callLoginApi(mobile: String) {
        loading.value = true

        repository.doCustomerLogin(mobile)
            .enqueue(object : Callback<SignInResponse> {

                override fun onResponse(
                    call: Call<SignInResponse>,
                    response: Response<SignInResponse>
                ) {
                    loading.value = false
                    if (response.isSuccessful && response.body() != null) {
                        loginResponse.postValue(response.body())
                    } else {
                        showLoginRejected(response)
                    }
                }

                override fun onFailure(call: Call<SignInResponse>, t: Throwable) {
                    loading.value = false
                    Toast.makeText(context, t.message, Toast.LENGTH_SHORT).show()
                }
            })
    }
}

/*
class LoginViewModel(val mainRepository: MainRepository, val context : Context) : ViewModel() {

    private val _selectedDate = MutableLiveData("")
    val selectedDate: LiveData<String> = _selectedDate
    lateinit var signUpResponse : MutableLiveData<SignUpResponse>
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading

    private val _emailErrorVisible = MutableLiveData(false)
    val emailErrorVisible: LiveData<Boolean> = _emailErrorVisible
    private val _firstNameErrorVisible = MutableLiveData(false)
    val firstNameErrorVisible: LiveData<Boolean> = _firstNameErrorVisible
    private val _phoneNoErrorVisible = MutableLiveData(false)
    val phoneNoErrorVisible: LiveData<Boolean> = _phoneNoErrorVisible
    private val _dateErrorVisible = MutableLiveData(false)
    val dateErrorVisible: LiveData<Boolean> = _dateErrorVisible

    fun isValidEmail(email: String?, firstName: String?, phoneNumber: String?): Boolean {
        val isValidEmail = !email.isNullOrEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isValidName = !firstName.isNullOrEmpty()
        val isValidPhoneNumber = !phoneNumber.isNullOrEmpty() && Patterns.PHONE.matcher(phoneNumber).matches()
        val isValidDate = !selectedDate.value.isNullOrEmpty()
        _emailErrorVisible.value = !isValidEmail
        _firstNameErrorVisible.value = !isValidName
        _phoneNoErrorVisible.value = !isValidPhoneNumber
        _dateErrorVisible.value = !isValidDate
        return (isValidEmail && isValidName && isValidPhoneNumber && isValidDate)
    }

    fun customerSignUp(email : String, firstName : String, lastName : String, phoneNumber : Long){
        _loading.value = true
        signUpResponse = MutableLiveData<SignUpResponse>()
        val customerSignUpRequest = CustomerSignUpRequest()
        customerSignUpRequest.dateOfBirth = selectedDate.value
        customerSignUpRequest.email = email
        customerSignUpRequest.firstName = firstName
        customerSignUpRequest.lastName = lastName
        customerSignUpRequest.mobileNumber = phoneNumber
        val signUpRequest = SignUpRequest()
        signUpRequest.customerSignUpRequest = customerSignUpRequest
        mainRepository.doCustomerSignUp(signUpRequest).enqueue(object : Callback<SignUpResponse>{
            override fun onResponse(call: Call<SignUpResponse>, response: Response<SignUpResponse>) {
                _loading.value = false
                if (response != null){
                    if (response.body() != null) {
                        Log.d("SignUp response is ", ""+response.body()?.customerSignUpResponse?.message)
                        signUpResponse.postValue(response.body())
                    }
                }
            }

            override fun onFailure(call: Call<SignUpResponse>, t: Throwable) {
                _loading.value = false
                Log.e("TAG", "onFailure: " + t.message)
            }

        })
    }
    fun onDateClicked() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedCal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                _selectedDate.value = sdf.format(selectedCal.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
}*/
