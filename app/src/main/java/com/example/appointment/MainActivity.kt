package com.example.appointment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.appointment.ui.AppNavigation
import com.example.appointment.theme.AppointmentTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.runtime.collectAsState

/**
 * Single-activity host for the Appointment app.
 * Annotated with @AndroidEntryPoint to enable Hilt injection for the activity
 * and all Composables hosted within it.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: com.example.appointment.ui.AppointmentViewModel = androidx.hilt.navigation.compose.hiltViewModel()
            val countersState = viewModel.countersState.collectAsState()
            val counters = countersState.value
            
            AppointmentTheme(themeMode = counters.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        com.example.appointment.ui.components.MeshGradientBackground()
                        AppNavigation(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
