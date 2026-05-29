package com.example.appointment.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.appointment.ui.AppointmentViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun VisitedScreen(
    viewModel: AppointmentViewModel,
    onClearData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val visitedAppointments by viewModel.visitedAppointments.collectAsState()
    val isDark = com.example.appointment.theme.LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current

    var showClearDialog by remember { mutableStateOf(false) }
    var deleteConfirmation by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Visited Patients",
                style = MaterialTheme.typography.titleLarge,
                color = if (isDark) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color.Black
            )
            TextButton(
                onClick = { showClearDialog = true },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Clear Data")
            }
        }

        if (visitedAppointments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No visited appointments.", color = if (isDark) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color.Black)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visitedAppointments, key = { it.id }) { appointment ->
                    AppointmentCard(
                        modifier = Modifier.animateItem(),
                        appointment = appointment,
                        isDark = isDark,
                        onAction = { viewModel.markAsPending(appointment) },
                        onDelete = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.deleteAppointment(appointment)
                        },
                        isVisitedPage = true
                    )
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = {
                showClearDialog = false
                deleteConfirmation = ""
            },
            title = { Text("Delete all records?") },
            text = {
                Column {
                    Text(
                        "This action is permanent and cannot be undone. All appointment records will be deleted."
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = deleteConfirmation,
                        onValueChange = { deleteConfirmation = it },
                        placeholder = { Text("Type DELETE to confirm") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            viewModel.clearData()
                            showClearDialog = false
                            deleteConfirmation = ""
                            onClearData()
                        }
                    },
                    enabled = deleteConfirmation == "DELETE",
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    deleteConfirmation = ""
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
