package com.example.appointment.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointment.data.model.Appointment
import com.example.appointment.data.model.AppointmentType
import com.example.appointment.data.model.Gender
import com.example.appointment.data.repository.AppointmentRepository
import com.example.appointment.data.repository.BookingResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── UI State ──────────────────────────────────────────────────────────────────

/**
 * Immutable UI state for the Home screen.
 */
data class HomeUiState(
    // ── Form fields ──────────────────────────────────────────────
    val patientName: String = "",
    val selectedGender: Gender = Gender.MALE,
    val selectedType: AppointmentType = AppointmentType.OFFLINE,
    val isUrgent: Boolean = false,

    // ── Form validation ───────────────────────────────────────────
    val nameError: String? = null,

    // ── Booking state ─────────────────────────────────────────────
    val isLoading: Boolean = false,
    val bookingResult: BookingResult? = null,

    // ── Confirmation dialog ───────────────────────────────────────
    val showConfirmationDialog: Boolean = false,
    val confirmedAppointment: Appointment? = null
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

/**
 * ViewModel for the Home screen. Owns all form state and drives booking
 * business logic through [AppointmentRepository].
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: AppointmentRepository
) : ViewModel() {

    // ── Form state ────────────────────────────────────────────────────────────

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // ── Today's appointments list (reactive) ──────────────────────────────────

    /**
     * Reactive list of today's appointments, kept alive while the UI is subscribed.
     */
    val todayAppointments: StateFlow<List<Appointment>> = repository
        .getTodayAppointments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ── Form field handlers ───────────────────────────────────────────────────

    fun onPatientNameChange(name: String) {
        _uiState.update { it.copy(patientName = name, nameError = null) }
    }

    fun onGenderChange(gender: Gender) {
        _uiState.update { it.copy(selectedGender = gender) }
    }

    fun onTypeChange(type: AppointmentType) {
        // Toggling type resets booking result (clears any ratio-blocked banner)
        _uiState.update { it.copy(selectedType = type, bookingResult = null) }
    }

    fun onUrgentToggle(isUrgent: Boolean) {
        _uiState.update { it.copy(isUrgent = isUrgent, bookingResult = null) }
    }

    // ── Booking ───────────────────────────────────────────────────────────────

    /**
     * Validates the form and, if valid, delegates to [AppointmentRepository.bookAppointment].
     * Updates [HomeUiState.bookingResult] with the outcome.
     */
    fun bookAppointment() {
        val state = _uiState.value

        // Basic validation
        if (state.patientName.isBlank()) {
            _uiState.update { it.copy(nameError = "Patient name is required") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, bookingResult = null) }

            val result = repository.bookAppointment(
                patientName = state.patientName,
                gender = state.selectedGender.displayName,
                type = state.selectedType,
                isUrgent = state.isUrgent
            )

            _uiState.update {
                when (result) {
                    is BookingResult.Success -> it.copy(
                        isLoading = false,
                        bookingResult = result,
                        showConfirmationDialog = true,
                        confirmedAppointment = result.appointment
                    )
                    else -> it.copy(
                        isLoading = false,
                        bookingResult = result
                    )
                }
            }
        }
    }

    // ── Dialog control ────────────────────────────────────────────────────────

    /** Called when the confirmation dialog is dismissed. Resets the form for the next booking. */
    fun onConfirmationDialogDismissed() {
        _uiState.update {
            HomeUiState() // Reset to a fresh form
        }
    }

    /** Clears the current booking result banner (ratio-blocked / fully-booked messages). */
    fun clearBookingResult() {
        _uiState.update { it.copy(bookingResult = null) }
    }
}
