package com.example.routezy_compose.routing

import com.example.routezy.routing.Destination

data class RoutingState(
    val drivers: List<String> = emptyList(),
    val assignments: Map<String, Destination> = emptyMap(),
    val selectedDriver: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class RoutingEvent {
    object LoadData : RoutingEvent()
    data class SelectDriver(val driverName: String) : RoutingEvent()
}
