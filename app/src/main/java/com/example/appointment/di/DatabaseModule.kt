package com.example.appointment.di

import android.content.Context
import androidx.room.Room
import com.example.appointment.data.db.AppointmentDao
import com.example.appointment.data.db.AppointmentDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that provides app-wide singleton dependencies:
 * - [AppointmentDatabase] — the Room database instance
 * - [AppointmentDao]      — the DAO for database operations
 *
 * Installed in [SingletonComponent] so both live for the app's lifetime.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppointmentDatabase =
        Room.databaseBuilder(
            context,
            AppointmentDatabase::class.java,
            "appointment_database"
        ).build()

    @Provides
    @Singleton
    fun provideAppointmentDao(database: AppointmentDatabase): AppointmentDao =
        database.appointmentDao()
}
