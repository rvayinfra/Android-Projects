package com.example.mapapplication.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapapplication.model.responses.OrdersListItem
import com.example.mapapplication.repositories.MainRepository
import kotlinx.coroutines.launch

class OrdersViewModel(
    private val repository: MainRepository,val context : Context
) : ViewModel() {

    private val _orders = MutableLiveData<List<OrdersListItem>>()
    val orders: LiveData<List<OrdersListItem>> = _orders

    fun fetchOrders(userId: String?) {
        viewModelScope.launch {
            val response = repository.fetchOrdersHistory(userId)
            if (response.isSuccessful) {
                _orders.value =
                    response.body()?.ordersListResponse?.ordersList
                        ?.filterNotNull()
            }
        }
    }
}