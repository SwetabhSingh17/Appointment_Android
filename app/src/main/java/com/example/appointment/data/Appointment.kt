package com.example.appointment.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,           // "YYYY-MM-DD" for daily grouping
    val tokenNumber: Int,
    val patientName: String,
    val gender: String,
    val type: String,           // "ONLINE", "OFFLINE", "URGENT"
    val createdAt: String,      // actual time of booking e.g. "11:42 AM"
    val visited: Boolean = false
)
