package com.example.mapapplication.factory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.viewmodel.HomeViewModel
import com.example.mapapplication.viewmodel.HomeViewModel1
import com.example.mapapplication.viewmodel.LoginViewModel
import com.example.mapapplication.viewmodel.MainActivityViewModel
import com.example.mapapplication.viewmodel.OrdersViewModel
import com.example.mapapplication.viewmodel.OrdersViewModel1
import com.example.mapapplication.viewmodel.RestaurantViewModel
import com.example.mapapplication.viewmodel.SignUpViewModel

class MainViewModelFactory(private val mainRepository: MainRepository, private val context : Context) : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        val appContext = context.applicationContext

        return when(modelClass){
            LoginViewModel::class.java -> LoginViewModel(this.mainRepository,this.context) as T
            SignUpViewModel::class.java -> SignUpViewModel(this.mainRepository,this.context) as T
            MainActivityViewModel::class.java -> MainActivityViewModel(this.mainRepository, this.context) as T
            HomeViewModel::class.java -> HomeViewModel(this.mainRepository, this.context) as T
            HomeViewModel1::class.java -> HomeViewModel1(this.mainRepository, appContext) as T
            RestaurantViewModel::class.java -> RestaurantViewModel(mainRepository, context) as T
            OrdersViewModel::class.java -> OrdersViewModel(mainRepository, context) as T
            OrdersViewModel1::class.java -> OrdersViewModel1(mainRepository, context) as T
            else -> throw IllegalArgumentException("ViewModel Not Found")
        }
    }
}