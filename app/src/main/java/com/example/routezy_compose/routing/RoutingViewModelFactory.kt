package com.example.routezy_compose.routing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.routezy.data.DataProvider

class RoutingViewModelFactory(private val dataProvider: DataProvider) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoutingViewModel(dataProvider) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
