package com.example.appointment.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents the appointment types.
 */
enum class AppointmentType(val displayName: String) {
    ONLINE("Online"),
    OFFLINE("Offline"),
    URGENT("Urgent")
}

/**
 * Represents the gender options for a patient.
 */
enum class Gender(val displayName: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

/**
 * Room entity for storing appointment data locally.
 *
 * @param id           Auto-generated primary key.
 * @param date         Date of the appointment in "YYYY-MM-DD" format.
 * @param tokenNumber  Daily token counter (resets each day).
 * @param patientName  Full name of the patient.
 * @param gender       Gender string ("Male", "Female", "Other").
 * @param type         Appointment type string ("ONLINE", "OFFLINE", "URGENT").
 * @param timeSlot     Human-readable assigned time, e.g. "10:00 AM".
 */
@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val tokenNumber: Int,
    val patientName: String,
    val gender: String,
    val type: String,
    val timeSlot: String
) {
    /** Converts the stored type string back to the [AppointmentType] enum. */
    fun getAppointmentType(): AppointmentType =
        AppointmentType.entries.firstOrNull { it.name == type } ?: AppointmentType.OFFLINE

    /** Converts the stored gender string back to the [Gender] enum. */
    fun getGender(): Gender =
        Gender.entries.firstOrNull { it.displayName == gender } ?: Gender.OTHER
}
