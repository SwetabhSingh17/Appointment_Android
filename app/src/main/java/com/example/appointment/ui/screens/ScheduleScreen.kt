package com.example.appointment.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appointment.data.Appointment
import com.example.appointment.ui.AppointmentViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun ScheduleScreen(
    viewModel: AppointmentViewModel,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val counters by viewModel.countersState.collectAsState()
    val appointments by viewModel.pendingAppointments.collectAsState()
    val isDark = com.example.appointment.theme.LocalIsDarkTheme.current
    
    val haptic = LocalHapticFeedback.current

    val todayCount = counters.todayOfflineBooked + counters.todayOnlineBooked + counters.todayUrgentBooked
    val tomorrowCount = counters.tomorrowOfflineBooked + counters.tomorrowOnlineBooked + counters.tomorrowUrgentBooked

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = activeTab,
            modifier = Modifier.fillMaxWidth(),
            containerColor = Color.Transparent
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { viewModel.setActiveTab(0) },
                text = { Text("Today ($todayCount)", color = if (isDark) Color.White else Color.Black) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { viewModel.setActiveTab(1) },
                text = { Text("Tomorrow ($tomorrowCount)", color = if (isDark) Color.White else Color.Black) }
            )
        }

        com.example.appointment.ui.components.GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val off = if (activeTab == 0) counters.todayOfflineBooked else counters.tomorrowOfflineBooked
                val on = if (activeTab == 0) counters.todayOnlineBooked else counters.tomorrowOnlineBooked
                val urg = if (activeTab == 0) counters.todayUrgentBooked else counters.tomorrowUrgentBooked

                CounterItem("Offline", off, isDark)
                CounterItem("Online", on, isDark)
                CounterItem("Urgent", urg, isDark)
            }
        }

        if (appointments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No pending appointments.", color = if (isDark) Color.White else Color.Black)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appointments, key = { it.id }) { appointment ->
                    AppointmentCard(
                        modifier = Modifier.animateItem(),
                        appointment = appointment,
                        isDark = isDark,
                        onAction = { viewModel.markAsVisited(appointment) },
                        onDelete = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.deleteAppointment(appointment)
                        },
                        isVisitedPage = false
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AppointmentCard(
    modifier: Modifier = Modifier,
    appointment: Appointment,
    isDark: Boolean,
    onAction: () -> Unit,
    onDelete: () -> Unit,
    isVisitedPage: Boolean = false
) {
    val typeColor = when (appointment.type) {
        "OFFLINE" -> Color(0xFF1976D2)
        "ONLINE" -> Color(0xFF388E3C)
        "URGENT" -> Color(0xFFD32F2F)
        else -> Color.Gray
    }

    com.example.appointment.ui.components.GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { /* Could open details */ },
                onLongClick = onDelete
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Token Prominent
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${appointment.tokenNumber}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White else Color.Black
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appointment.patientName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else Color.Black
                )
                Text(
                    text = appointment.gender,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) Color.LightGray else Color.DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = typeColor.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = appointment.type,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = appointment.createdAt,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color.LightGray else Color.DarkGray
                    )
                }
            }

            // Action Button (Green Check or Red Cross)
            val actionIcon = if (isVisitedPage) Icons.Default.Close else Icons.Default.Check
            val actionTint = if (isVisitedPage) Color(0xFFD32F2F) else Color(0xFF4CAF50)
            val actionLabel = if (isVisitedPage) "Move to Pending" else "Mark as Visited"

            IconButton(
                onClick = onAction,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = actionTint.copy(alpha = 0.2f),
                    contentColor = actionTint
                ),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = actionLabel,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun CounterItem(label: String, count: Int, isDark: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color.White else MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) Color.LightGray else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
