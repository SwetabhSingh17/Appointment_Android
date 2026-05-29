package com.example.appointment.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "daily_counters")

data class DailyCountersState(
    val todayDate: String = "",
    val tomorrowDate: String = "",
    val todayOfflineBooked: Int = 0,
    val todayOnlineBooked: Int = 0,
    val todayUrgentBooked: Int = 0,
    val tomorrowOfflineBooked: Int = 0,
    val tomorrowOnlineBooked: Int = 0,
    val tomorrowUrgentBooked: Int = 0,
    val themeMode: Int = 0 // 0: System, 1: Light, 2: Dark
)

@Singleton
class DailyCountersDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val TODAY_DATE = stringPreferencesKey("today_date")
    private val TOMORROW_DATE = stringPreferencesKey("tomorrow_date")
    private val THEME_MODE = intPreferencesKey("theme_mode")

    private val TODAY_OFFLINE = intPreferencesKey("today_offline")
    private val TODAY_ONLINE = intPreferencesKey("today_online")
    private val TODAY_URGENT = intPreferencesKey("today_urgent")

    private val TOMORROW_OFFLINE = intPreferencesKey("tomorrow_offline")
    private val TOMORROW_ONLINE = intPreferencesKey("tomorrow_online")
    private val TOMORROW_URGENT = intPreferencesKey("tomorrow_urgent")

    val stateFlow: Flow<DailyCountersState> = dataStore.data.map { preferences ->
        DailyCountersState(
            todayDate = preferences[TODAY_DATE] ?: "",
            tomorrowDate = preferences[TOMORROW_DATE] ?: "",
            todayOfflineBooked = preferences[TODAY_OFFLINE] ?: 0,
            todayOnlineBooked = preferences[TODAY_ONLINE] ?: 0,
            todayUrgentBooked = preferences[TODAY_URGENT] ?: 0,
            tomorrowOfflineBooked = preferences[TOMORROW_OFFLINE] ?: 0,
            tomorrowOnlineBooked = preferences[TOMORROW_ONLINE] ?: 0,
            tomorrowUrgentBooked = preferences[TOMORROW_URGENT] ?: 0,
            themeMode = preferences[THEME_MODE] ?: 0
        )
    }

    suspend fun updateState(state: DailyCountersState) {
        dataStore.edit { preferences ->
            preferences[TODAY_DATE] = state.todayDate
            preferences[TOMORROW_DATE] = state.tomorrowDate
            preferences[TODAY_OFFLINE] = state.todayOfflineBooked
            preferences[TODAY_ONLINE] = state.todayOnlineBooked
            preferences[TODAY_URGENT] = state.todayUrgentBooked
            preferences[TOMORROW_OFFLINE] = state.tomorrowOfflineBooked
            preferences[TOMORROW_ONLINE] = state.tomorrowOnlineBooked
            preferences[TOMORROW_URGENT] = state.tomorrowUrgentBooked
            preferences[THEME_MODE] = state.themeMode
        }
    }
}
