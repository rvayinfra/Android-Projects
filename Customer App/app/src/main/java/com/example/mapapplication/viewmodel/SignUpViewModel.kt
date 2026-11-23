package com.example.mapapplication.viewmodel

import android.app.DatePickerDialog
import android.content.Context
import android.util.Log
import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mapapplication.model.requests.CustomerSignUpRequest
import com.example.mapapplication.model.requests.SignUpRequest
import com.example.mapapplication.model.responses.SignUpResponse
import com.example.mapapplication.repositories.MainRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SignUpViewModel(val mainRepository: MainRepository, val context : Context) : ViewModel() {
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
}