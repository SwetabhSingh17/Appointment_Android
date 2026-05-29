package com.example.appointment.data.repository

import com.example.appointment.data.db.AppointmentDao
import com.example.appointment.data.model.Appointment
import com.example.appointment.data.model.AppointmentType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sealed class representing the result of an attempt to book an appointment.
 */
sealed class BookingResult {
    /** Appointment was created successfully. */
    data class Success(val appointment: Appointment) : BookingResult()

    /** No available slots remain for today. */
    object FullyBooked : BookingResult()

    /**
     * The 2:1 offline-to-online ratio rule is blocking an online booking.
     * The receptionist must next book an offline patient.
     */
    object RatioBlocked : BookingResult()
}

/**
 * Repository that encapsulates all business logic for slot assignment,
 * token generation, and priority queue enforcement.
 *
 * Priority order: URGENT > OFFLINE > ONLINE
 * Ratio rule: for every 2 offline appointments, allow 1 online.
 */
@Singleton
class AppointmentRepository @Inject constructor(
    private val dao: AppointmentDao
) {

    companion object {
        private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        private val SLOT_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a")

        /**
         * Generates all 15-minute time slots for the two daily working windows:
         *  - Morning: 10:00 AM – 2:00 PM  (16 slots)
         *  - Evening: 5:00 PM – 8:00 PM   (12 slots)
         *
         * Total: 28 slots per day.
         */
        val ALL_SLOTS: List<LocalTime> by lazy {
            val slots = mutableListOf<LocalTime>()
            // Morning window: 10:00 – 13:45 (last slot starts at 13:45, ends 14:00)
            var t = LocalTime.of(10, 0)
            val morningEnd = LocalTime.of(14, 0)
            while (t.isBefore(morningEnd)) {
                slots.add(t)
                t = t.plusMinutes(15)
            }
            // Evening window: 17:00 – 19:45 (last slot starts at 19:45, ends 20:00)
            t = LocalTime.of(17, 0)
            val eveningEnd = LocalTime.of(20, 0)
            while (t.isBefore(eveningEnd)) {
                slots.add(t)
                t = t.plusMinutes(15)
            }
            slots
        }

        /** Formats a [LocalTime] into a human-readable 12-hour string, e.g. "10:00 AM". */
        fun LocalTime.toSlotString(): String = SLOT_FORMATTER.format(this).uppercase()

        /** Parses a slot string back to [LocalTime]. */
        fun String.toLocalTime(): LocalTime =
            LocalTime.parse(this.uppercase(), DateTimeFormatter.ofPattern("hh:mm a"))
    }

    /**
     * Reactive stream of all today's appointments, sorted by token ascending.
     */
    fun getTodayAppointments(): Flow<List<Appointment>> {
        val today = LocalDate.now().format(DATE_FORMATTER)
        return dao.getAppointmentsForDate(today)
    }

    /**
     * Attempts to book a new appointment for today.
     *
     * Logic:
     * 1. If [isUrgent] is true → skip ratio check, find very next open slot from now.
     * 2. If [type] is ONLINE and ratio rule is violated → return [BookingResult.RatioBlocked].
     * 3. Find the next available slot (first unbooked slot; for urgent, first from now).
     * 4. If no slots remain → return [BookingResult.FullyBooked].
     * 5. Otherwise assign token, persist, return [BookingResult.Success].
     *
     * @param patientName  Full name of the patient.
     * @param gender       Gender display name.
     * @param type         Appointment type (ONLINE / OFFLINE / URGENT via [isUrgent]).
     * @param isUrgent     Whether this is an urgent appointment.
     */
    suspend fun bookAppointment(
        patientName: String,
        gender: String,
        type: AppointmentType,
        isUrgent: Boolean
    ): BookingResult {
        val today = LocalDate.now().format(DATE_FORMATTER)
        val now = LocalTime.now()

        // Determine effective type
        val effectiveType = if (isUrgent) AppointmentType.URGENT else type

        // ── Ratio check (only for non-urgent ONLINE bookings) ──────────────
        if (!isUrgent && effectiveType == AppointmentType.ONLINE) {
            val offlineCount = dao.getOfflineCountForDate(today)
            val onlineCount = dao.getOnlineCountForDate(today)
            // Rule: offline_count must be >= 2 × online_count before admitting another online
            // i.e., at least 2 offline per 1 online. Ratio blocked when offlineCount < 2 * (onlineCount + 1)
            if (offlineCount < 2 * (onlineCount + 1)) {
                return BookingResult.RatioBlocked
            }
        }

        // ── Slot assignment ────────────────────────────────────────────────
        val bookedSlotStrings = dao.getBookedSlotsForDate(today).map { it.toLocalTime() }.toSet()

        val assignedSlot: LocalTime? = if (isUrgent) {
            // Urgent: find first slot from NOW onwards (may even be in the past of working hours if
            // the receptionist is entering an urgent mid-session; we use current time as lower bound)
            ALL_SLOTS.firstOrNull { slot ->
                slot !in bookedSlotStrings && !slot.isBefore(now)
            } ?: run {
                // If no future slot is free today, pick the earliest free slot at all
                ALL_SLOTS.firstOrNull { it !in bookedSlotStrings }
            }
        } else {
            // Normal: first unbooked slot in order (morning first, then evening)
            ALL_SLOTS.firstOrNull { it !in bookedSlotStrings }
        }

        if (assignedSlot == null) {
            return BookingResult.FullyBooked
        }

        // ── Token assignment ───────────────────────────────────────────────
        val maxToken = dao.getMaxTokenForDate(today) ?: 0
        val nextToken = maxToken + 1

        val appointment = Appointment(
            date = today,
            tokenNumber = nextToken,
            patientName = patientName.trim(),
            gender = gender,
            type = effectiveType.name,
            timeSlot = assignedSlot.toSlotString()
        )

        dao.insertAppointment(appointment)
        return BookingResult.Success(appointment)
    }
}
