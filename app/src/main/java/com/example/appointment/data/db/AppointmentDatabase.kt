package com.example.appointment.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.appointment.data.model.Appointment

/**
 * Room database for the Appointment app.
 * Single source of truth for all local appointment data.
 *
 * Increment [version] and provide a [androidx.room.migration.Migration]
 * whenever the schema changes.
 */
@Database(
    entities = [Appointment::class],
    version = 1,
    exportSchema = false
)
abstract class AppointmentDatabase : RoomDatabase() {
    abstract fun appointmentDao(): AppointmentDao
}
