package com.example.appointment.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppointmentRepository @Inject constructor(
    private val dao: AppointmentDao,
    private val dataStore: DailyCountersDataStore
) {
    fun getPendingForDate(date: String): Flow<List<Appointment>> {
        return dao.getPendingForDate(date)
    }

    fun getAllVisited(): Flow<List<Appointment>> {
        return dao.getAllVisited()
    }

    suspend fun insert(appointment: Appointment) {
        dao.insert(appointment)
    }

    suspend fun update(appointment: Appointment) {
        dao.update(appointment)
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }

    suspend fun delete(appointment: Appointment) {
        dao.delete(appointment.id)
    }
    
    suspend fun getAppointmentsForDateSync(date: String): List<Appointment> {
        return dao.getAppointmentsForDateSync(date)
    }

    val countersState: Flow<DailyCountersState> = dataStore.stateFlow

    suspend fun updateCountersState(state: DailyCountersState) {
        dataStore.updateState(state)
    }
}
