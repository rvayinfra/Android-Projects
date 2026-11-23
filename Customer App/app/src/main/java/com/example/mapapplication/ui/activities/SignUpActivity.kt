package com.example.mapapplication.ui.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.example.mapapplication.R
import com.example.mapapplication.databinding.ActivitySignUpBinding
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.SignUpViewModel

class SignUpActivity : AppCompatActivity() {

    private lateinit var viewModel : SignUpViewModel
    lateinit var binding : ActivitySignUpBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_sign_up)
        createViewModelInstance()
        viewModel.loading.observe(this){
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
        binding.continueButton.setOnClickListener {
            if (viewModel.isValidEmail(binding.etEmail.text.toString(),binding.etFirstName.text.toString(),
                    binding.etPhoneNumber.text.toString())) {
                viewModel.customerSignUp(
                    binding.etEmail.text.toString(),
                    binding.etFirstName.text.toString(),
                    binding.etLastName.text.toString(),
                    binding.etPhoneNumber.text.toString().toLong()
                )
                viewModel.signUpResponse.observe(this) {
                    Log.d("SignUp response is ", "" + it?.customerSignUpResponse?.userId)
                    Toast.makeText(this, it?.customerSignUpResponse?.message, Toast.LENGTH_LONG)
                        .show()
                    SharedPrefManager.setStringPreference(
                        Constants.USER_ID,
                        it?.customerSignUpResponse?.userId
                    )
                    SharedPrefManager.setStringPreference(
                        Constants.DEVICE_ID,
                        it?.customerSignUpResponse?.deviceId
                    )
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
    private fun createViewModelInstance(){
        val mainRepository = MainRepository(this)
        viewModel = ViewModelProvider(this, MainViewModelFactory(mainRepository, this))
            .get(SignUpViewModel::class.java)
        binding.viewmodel = viewModel
        binding.lifecycleOwner = this
    }
}