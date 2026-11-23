package com.example.mapapplication.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.example.mapapplication.R
import com.example.mapapplication.databinding.ActivityLoginBinding
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.LoginViewModel


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)

        val repository = MainRepository(this)
        viewModel = ViewModelProvider(
            this,
            MainViewModelFactory(repository, this)
        )[LoginViewModel::class.java]

        binding.viewmodel = viewModel
        binding.lifecycleOwner = this

        viewModel.loginResponse.observe(this) {
            it?.let { response ->

                SharedPrefManager.setStringPreference(
                    Constants.MOBILE_NUMBER,
                    viewModel.mobileNumber.value
                )

                SharedPrefManager.setStringPreference(
                    Constants.USER_ID,
                    it.customerSignInResponse?.userId
                )

                SharedPrefManager.setStringPreference(
                    Constants.DEVICE_ID,
                    it.customerSignInResponse?.deviceId
                )

                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra(
                    Constants.MOBILE_NUMBER,
                    viewModel.mobileNumber.value
                )
                startActivity(intent)
                finish()
            }
        }

        binding.tvCreateAccount.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }
}

/*
class LoginActivity : AppCompatActivity() {
    private lateinit var viewModel : LoginViewModel
    lateinit var binding : ActivityLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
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
                }
            }
        }
    }
    private fun createViewModelInstance(){
        val mainRepository = MainRepository(this)
        viewModel = ViewModelProvider(this, MainViewModelFactory(mainRepository, this))
            .get(LoginViewModel::class.java)
        binding.viewmodel = viewModel
        binding.lifecycleOwner = this
    }
}*/
