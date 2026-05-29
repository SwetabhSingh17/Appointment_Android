package com.example.appointment.ui.main

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun MainScreen(
    data: List<String>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Text(text = "No data", modifier = modifier)
    } else {
        data.forEach { item ->
            Text(text = "Hello $item!", modifier = modifier)
        }
    }
}
