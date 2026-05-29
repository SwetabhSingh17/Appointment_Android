package com.example.appointment.di

import android.content.Context
import androidx.room.Room
import com.example.appointment.data.AppDatabase
import com.example.appointment.data.AppointmentDao
import com.example.appointment.data.DailyCountersDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import com.example.appointment.data.dataStore

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "appointment_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideAppointmentDao(database: AppDatabase): AppointmentDao {
        return database.appointmentDao()
    }

    @Provides
    @Singleton
    fun provideDailyCountersDataStore(@ApplicationContext context: Context): DailyCountersDataStore {
        return DailyCountersDataStore(context.dataStore)
    }
}
