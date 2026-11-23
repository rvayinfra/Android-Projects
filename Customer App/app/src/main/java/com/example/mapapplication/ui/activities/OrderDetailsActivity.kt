package com.example.mapapplication.ui.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mapapplication.R
import com.example.mapapplication.databinding.ActivityOrderDetailsBinding
import com.example.mapapplication.model.data.OrderDetails

class OrderDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val order = intent.getParcelableExtra<OrderDetails>("orderDetails")
        order?.let {
            binding.order = it
        } ?: finish() // Close if data is missing
    }
}