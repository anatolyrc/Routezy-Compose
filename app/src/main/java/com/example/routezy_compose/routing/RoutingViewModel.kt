package com.example.routezy_compose.routing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.routezy.data.DataProvider
import com.example.routezy.routing.TopSecretRoutingAlgorithm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoutingViewModel(private val dataProvider: DataProvider) : ViewModel() {

    private val _state = MutableStateFlow(RoutingState())
    val state: StateFlow<RoutingState> = _state.asStateFlow()

    fun onEvent(event: RoutingEvent) {
        when (event) {
            is RoutingEvent.LoadData -> loadData()
            is RoutingEvent.SelectDriver -> {
                _state.update { it.copy(selectedDriver = event.driverName) }
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val success = dataProvider.loadTestData("test_data.json")
            if (success) {
                val drivers = dataProvider.drivers
                val destinations = dataProvider.destinations
                val assignments = TopSecretRoutingAlgorithm.calculateAssignments(drivers, destinations)
                _state.update { 
                    it.copy(
                        drivers = drivers,
                        assignments = assignments,
                        isLoading = false
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false, error = "Failed to load data") }
            }
        }
    }
}
