package com.example.appointment.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointment.data.Appointment
import com.example.appointment.data.AppointmentRepository
import com.example.appointment.data.DailyCountersState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.floor

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val repository: AppointmentRepository
) : ViewModel() {

    private val _activeTab = MutableStateFlow(0) // 0: Today, 1: Tomorrow
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    val countersState: StateFlow<DailyCountersState> = repository.countersState
        .stateIn(viewModelScope, SharingStarted.Eagerly, DailyCountersState())

    val pendingAppointments: StateFlow<List<Appointment>> = _activeTab
        .flatMapLatest { tab ->
            val date = if (tab == 0) getTodayDateString() else getTomorrowDateString()
            repository.getPendingForDate(date)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visitedAppointments: StateFlow<List<Appointment>> = repository.getAllVisited()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            checkAndRolloverDates()
        }
    }

    private suspend fun checkAndRolloverDates() {
        val currentState = repository.countersState.first()
        val actualToday = getTodayDateString()
        val actualTomorrow = getTomorrowDateString()

        if (currentState.todayDate != actualToday) {
            // Need to rollover
            if (currentState.tomorrowDate == actualToday) {
                // It's the next day, tomorrow becomes today
                val newState = DailyCountersState(
                    todayDate = actualToday,
                    tomorrowDate = actualTomorrow,
                    todayOfflineBooked = currentState.tomorrowOfflineBooked,
                    todayOnlineBooked = currentState.tomorrowOnlineBooked,
                    todayUrgentBooked = currentState.tomorrowUrgentBooked,
                    tomorrowOfflineBooked = 0,
                    tomorrowOnlineBooked = 0,
                    tomorrowUrgentBooked = 0,
                    themeMode = currentState.themeMode
                )
                repository.updateCountersState(newState)
            } else {
                // Gap of more than 1 day or first launch
                val newState = DailyCountersState(
                    todayDate = actualToday,
                    tomorrowDate = actualTomorrow,
                    todayOfflineBooked = 0,
                    todayOnlineBooked = 0,
                    todayUrgentBooked = 0,
                    tomorrowOfflineBooked = 0,
                    tomorrowOnlineBooked = 0,
                    tomorrowUrgentBooked = 0,
                    themeMode = currentState.themeMode
                )
                // Let's also recount from DB just in case?
                // The instructions say "On app launch, load appointments from Room for both today and
                // tomorrow and recompute all counters from existing records."
                recomputeCountersFromDb()
            }
        }
    }

    private suspend fun recomputeCountersFromDb() {
        val today = getTodayDateString()
        val tomorrow = getTomorrowDateString()

        val todayAppointments = repository.getAppointmentsForDateSync(today)
        val tomorrowAppointments = repository.getAppointmentsForDateSync(tomorrow)

        val newState = DailyCountersState(
            todayDate = today,
            tomorrowDate = tomorrow,
            todayOfflineBooked = todayAppointments.count { it.type == "OFFLINE" },
            todayOnlineBooked = todayAppointments.count { it.type == "ONLINE" },
            todayUrgentBooked = todayAppointments.count { it.type == "URGENT" },
            tomorrowOfflineBooked = tomorrowAppointments.count { it.type == "OFFLINE" },
            tomorrowOnlineBooked = tomorrowAppointments.count { it.type == "ONLINE" },
            tomorrowUrgentBooked = tomorrowAppointments.count { it.type == "URGENT" },
            themeMode = repository.countersState.first().themeMode
        )
        repository.updateCountersState(newState)
    }

    fun setActiveTab(tabIndex: Int) {
        _activeTab.value = tabIndex
    }

    fun setThemeMode(mode: Int) {
        viewModelScope.launch {
            val currentState = repository.countersState.first()
            repository.updateCountersState(currentState.copy(themeMode = mode))
        }
    }

    fun toggleVisited(appointment: Appointment) {
        viewModelScope.launch {
            repository.update(appointment.copy(visited = !appointment.visited))
        }
    }

    fun markAsVisited(appointment: Appointment) {
        viewModelScope.launch {
            repository.update(appointment.copy(visited = true))
        }
    }

    fun markAsPending(appointment: Appointment) {
        viewModelScope.launch {
            repository.update(appointment.copy(visited = false))
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.delete(appointment)
        }
    }

    suspend fun clearData() {
        repository.deleteAll()
        val newState = DailyCountersState(
            todayDate = getTodayDateString(),
            tomorrowDate = getTomorrowDateString(),
            todayOfflineBooked = 0,
            todayOnlineBooked = 0,
            todayUrgentBooked = 0,
            tomorrowOfflineBooked = 0,
            tomorrowOnlineBooked = 0,
            tomorrowUrgentBooked = 0,
            themeMode = repository.countersState.first().themeMode
        )
        repository.updateCountersState(newState)
    }

    suspend fun bookAppointment(
        patientName: String,
        gender: String,
        type: String, // "ONLINE" or "OFFLINE"
        isUrgent: Boolean,
        targetDay: Int // 0: Today, 1: Tomorrow
    ): Pair<Int, String> { // Returns Token and Date
        val currentState = repository.countersState.first()
        
        val isToday = targetDay == 0
        val targetDate = if (isToday) currentState.todayDate else currentState.tomorrowDate
        
        // Calculate max token across all for the day to handle urgent
        val offlineCount = if (isToday) currentState.todayOfflineBooked else currentState.tomorrowOfflineBooked
        val onlineCount = if (isToday) currentState.todayOnlineBooked else currentState.tomorrowOnlineBooked
        
        // Let's re-read max token by simulating normal counts
        val maxRegularToken = maxOf(
            calculateToken("OFFLINE", offlineCount),
            calculateToken("ONLINE", onlineCount)
        )
        val maxTokenForDay = maxOf(maxRegularToken, calculateMaxUrgentToken(isToday, currentState))

        val assignedToken: Int
        var newOffline = offlineCount
        var newOnline = onlineCount
        var newUrgent = if (isToday) currentState.todayUrgentBooked else currentState.tomorrowUrgentBooked

        val finalType = if (isUrgent) "URGENT" else type

        if (isUrgent) {
            assignedToken = maxTokenForDay + 1
            newUrgent += 1
        } else {
            if (type == "OFFLINE") {
                newOffline += 1
                assignedToken = calculateToken("OFFLINE", newOffline)
            } else {
                newOnline += 1
                assignedToken = calculateToken("ONLINE", newOnline)
            }
        }

        // Update state
        val updatedState = if (isToday) {
            currentState.copy(
                todayOfflineBooked = newOffline,
                todayOnlineBooked = newOnline,
                todayUrgentBooked = newUrgent
            )
        } else {
            currentState.copy(
                tomorrowOfflineBooked = newOffline,
                tomorrowOnlineBooked = newOnline,
                tomorrowUrgentBooked = newUrgent
            )
        }
        repository.updateCountersState(updatedState)

        val currentTime = timeFormat.format(Date())
        val appointment = Appointment(
            date = targetDate,
            tokenNumber = assignedToken,
            patientName = patientName,
            gender = gender,
            type = finalType,
            createdAt = currentTime
        )
        repository.insert(appointment)
        
        return Pair(assignedToken, currentTime)
    }
    
    // Find highest token among all appointments for the day, which can include previously assigned urgent tokens
    private suspend fun calculateMaxUrgentToken(isToday: Boolean, state: DailyCountersState): Int {
        val targetDate = if (isToday) state.todayDate else state.tomorrowDate
        val appointments = repository.getAppointmentsForDateSync(targetDate)
        return appointments.maxOfOrNull { it.tokenNumber } ?: 0
    }

    private fun calculateToken(type: String, countAfterIncrement: Int): Int {
        if (countAfterIncrement == 0) return 0
        return if (type == "OFFLINE") {
            countAfterIncrement + floor((countAfterIncrement - 1) / 2.0).toInt()
        } else {
            countAfterIncrement * 3
        }
    }

    private fun getTodayDateString(): String {
        return dateFormat.format(Date())
    }

    private fun getTomorrowDateString(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        return dateFormat.format(calendar.time)
    }
}
