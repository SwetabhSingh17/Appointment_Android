package com.example.appointment.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.appointment.data.model.Appointment
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the [Appointment] entity.
 * All queries are backed by Kotlin Flow for reactive UI updates.
 */
@Dao
interface AppointmentDao {

    /**
     * Inserts a new appointment. Returns the row ID of the inserted record.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment): Long

    /**
     * Returns all appointments for a specific date, ordered by token number ascending.
     *
     * @param date Date in "YYYY-MM-DD" format.
     */
    @Query("SELECT * FROM appointments WHERE date = :date ORDER BY tokenNumber ASC")
    fun getAppointmentsForDate(date: String): Flow<List<Appointment>>

    /**
     * Returns the highest token number used for a given date, or null if none exist yet.
     * Used to compute the next token number for the day.
     *
     * @param date Date in "YYYY-MM-DD" format.
     */
    @Query("SELECT MAX(tokenNumber) FROM appointments WHERE date = :date")
    suspend fun getMaxTokenForDate(date: String): Int?

    /**
     * Returns all time slots already booked for a given date.
     * Used to find the next free slot.
     *
     * @param date Date in "YYYY-MM-DD" format.
     */
    @Query("SELECT timeSlot FROM appointments WHERE date = :date")
    suspend fun getBookedSlotsForDate(date: String): List<String>

    /**
     * Returns the count of OFFLINE appointments for the given date.
     */
    @Query("SELECT COUNT(*) FROM appointments WHERE date = :date AND type = 'OFFLINE'")
    suspend fun getOfflineCountForDate(date: String): Int

    /**
     * Returns the count of ONLINE appointments for the given date.
     * Note: URGENT appointments are NOT counted in this ratio.
     */
    @Query("SELECT COUNT(*) FROM appointments WHERE date = :date AND type = 'ONLINE'")
    suspend fun getOnlineCountForDate(date: String): Int
}
