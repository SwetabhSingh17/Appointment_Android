package com.example.appointment.data

import kotlinx.coroutines.flow.Flow

/**
 * Interface for the data layer.
 */
interface DataRepository {
    val data: Flow<List<String>>
}
