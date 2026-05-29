package com.example.appointment.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: Appointment)

    @Update
    suspend fun update(appointment: Appointment)

    @Query("SELECT * FROM appointments WHERE date = :date AND visited = 0 ORDER BY tokenNumber ASC")
    fun getPendingForDate(date: String): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE visited = 1 ORDER BY date DESC, tokenNumber ASC")
    fun getAllVisited(): Flow<List<Appointment>>

    @Query("DELETE FROM appointments")
    suspend fun deleteAll()

    @Query("SELECT * FROM appointments WHERE date = :date")
    suspend fun getAppointmentsForDateSync(date: String): List<Appointment>

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun delete(id: Int)
}
