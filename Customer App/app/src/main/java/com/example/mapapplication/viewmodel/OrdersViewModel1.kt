package com.example.mapapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapapplication.model.responses.OrdersListItem
import com.example.mapapplication.repositories.MainRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrdersViewModel1(
    private val repository: MainRepository,
    val context: Context
) : ViewModel() {

    private val _orders = MutableStateFlow<List<OrdersListItem>>(emptyList())
    val orders: StateFlow<List<OrdersListItem>> = _orders

    fun fetchOrders(userId: String?) {
        viewModelScope.launch {
            val response = repository.fetchOrdersHistory(userId)
            if (response.isSuccessful) {
                _orders.value =
                    response.body()?.ordersListResponse?.ordersList
                        ?.filterNotNull()
                        ?: emptyList()
            }
        }
    }
}