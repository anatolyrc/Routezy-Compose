package com.example.routezy_compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.routezy.data.DataProvider
import com.example.routezy_compose.routing.RoutingEvent
import com.example.routezy_compose.routing.RoutingState
import com.example.routezy_compose.routing.RoutingViewModel
import com.example.routezy_compose.routing.RoutingViewModelFactory
import com.example.routezy_compose.ui.theme.RoutezyComposeTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoutezyComposeTheme {
                val context = LocalContext.current
                val dataProvider = remember { DataProvider(context) }
                val viewModel: RoutingViewModel = viewModel(
                    factory = RoutingViewModelFactory(dataProvider)
                )
                
                LaunchedEffect(Unit) {
                    viewModel.onEvent(RoutingEvent.LoadData)
                }

                val state by viewModel.state.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text(text = resources.getString(R.string.app_name)) }
                        )
                    }
                ) { innerPadding ->
                    RoutingScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun RoutingScreen(
    state: RoutingState,
    onEvent: (RoutingEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Top 80% - Drivers List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.8f)
        ) {
            items(state.drivers) { driver ->
                val isSelected = state.selectedDriver == driver
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEvent(RoutingEvent.SelectDriver(driver)) },
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                ) {
                    Text(
                        text = driver,
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    )
                }
                HorizontalDivider()
            }
        }

        // Bottom 20% - Details
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.3f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {
            val selectedDriver = state.selectedDriver
            val assignment = selectedDriver?.let { state.assignments[it] }

            if (assignment != null) {
                Column {
                    Text(
                        text = "Driver: $selectedDriver",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Destination: ${assignment.address}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Suitability Score: ${assignment.score}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Text(
                    text = if (state.isLoading) "Loading..." else "Select a driver to see details",
                    modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
                )
            }
        }
    }
}
