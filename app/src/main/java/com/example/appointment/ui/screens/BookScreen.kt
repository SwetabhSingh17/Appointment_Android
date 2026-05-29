package com.example.appointment.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

import androidx.compose.runtime.collectAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScreen(
    viewModel: com.example.appointment.ui.AppointmentViewModel,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    
    var targetDay by remember { mutableStateOf(0) } // 0: Today, 1: Tomorrow
    var patientName by remember { mutableStateOf("") }
    var genderIndex by remember { mutableStateOf(0) }
    var typeIndex by remember { mutableStateOf(0) }
    var isUrgent by remember { mutableStateOf(false) }

    var showDialog by remember { mutableStateOf(false) }
    var dialogToken by remember { mutableStateOf(0) }
    var dialogTime by remember { mutableStateOf("") }
    var dialogType by remember { mutableStateOf("") }
    var dialogDay by remember { mutableStateOf("") }

    val genderOptions = listOf("Male", "Female", "Other")
    val typeOptions = listOf("OFFLINE", "ONLINE")
    val dayOptions = listOf("Today", "Tomorrow")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        com.example.appointment.ui.components.GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Book Appointment",
                    style = MaterialTheme.typography.headlineMedium
                )
                
                // Day Selection
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    dayOptions.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = targetDay == index,
                            onClick = { targetDay = index },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = dayOptions.size)
                        ) {
                            Text(label)
                        }
                    }
                }

                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("Patient Name") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    singleLine = true
                )

                Text("Gender", style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    genderOptions.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = genderIndex == index,
                            onClick = { genderIndex = index },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = genderOptions.size)
                        ) {
                            Text(label)
                        }
                    }
                }

                Text("Appointment Type", style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    typeOptions.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = typeIndex == index,
                            onClick = { typeIndex = index },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = typeOptions.size)
                        ) {
                            Text(label)
                        }
                    }
                }
                
                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = androidx.compose.animation.expandVertically(),
                    exit = androidx.compose.animation.shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Urgent Priority", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = isUrgent,
                            onCheckedChange = { isUrgent = it }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (patientName.isNotBlank()) {
                    scope.launch {
                        val appointmentType = typeOptions[typeIndex]
                        val (token, time) = viewModel.bookAppointment(
                            patientName = patientName,
                            gender = genderOptions[genderIndex],
                            type = appointmentType,
                            isUrgent = isUrgent,
                            targetDay = targetDay
                        )
                        dialogToken = token
                        dialogTime = time
                        dialogType = appointmentType
                        dialogDay = dayOptions[targetDay]
                        showDialog = true

                        // Reset form
                        patientName = ""
                        genderIndex = 0
                        typeIndex = 0
                        isUrgent = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = patientName.isNotBlank()
        ) {
            Text("Book Appointment", style = MaterialTheme.typography.titleMedium)
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Appointment Confirmed") },
            text = {
                Column {
                    Text("Token Number: $dialogToken", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Time: $dialogTime")
                    Text("Booked for $dialogDay")
                    if (dialogType == "ONLINE") {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "You will be served after every 2 offline patients.",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
