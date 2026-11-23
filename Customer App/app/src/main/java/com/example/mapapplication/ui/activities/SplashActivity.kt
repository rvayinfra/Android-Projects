package com.example.mapapplication.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.example.mapapplication.databinding.ActivitySplashBinding
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager


class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val isLoggedIn =
            SharedPrefManager.getBooleanPreference(Constants.IS_LOGGED_IN)

        Handler(mainLooper).postDelayed({

            val targetActivity = if (isLoggedIn) {
                MapActivity::class.java
            } else {
                LoginActivity::class.java
            }

            startActivity(
                Intent(this, targetActivity).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
            finish()

        }, 3000)
    }
}