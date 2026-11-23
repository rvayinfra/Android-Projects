package com.example.mapapplication.ui.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mapapplication.R
import com.example.mapapplication.adapters.OrdersAdapter
import com.example.mapapplication.databinding.ActivityOrdersBinding
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.HomeViewModel
import com.example.mapapplication.viewmodel.OrdersViewModel

class OrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrdersBinding
    private lateinit var adapter: OrdersAdapter
    private lateinit var viewModel: OrdersViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_orders)

        adapter = OrdersAdapter()
        binding.ordersRecyclerView.adapter = adapter
        binding.ordersRecyclerView.layoutManager =
            LinearLayoutManager(this)

        createViewModelInstance()

        viewModel.orders.observe(this) {
            adapter.submitList(it)
        }

        viewModel.fetchOrders(SharedPrefManager.getStringPreference(Constants.USER_ID))
    }

    private fun createViewModelInstance(){
        val mainRepository = MainRepository(this)
        viewModel = ViewModelProvider(this, MainViewModelFactory(mainRepository, this))
            .get(OrdersViewModel::class.java)
        binding.ordersViewModel = viewModel
        binding.lifecycleOwner = this
    }
}