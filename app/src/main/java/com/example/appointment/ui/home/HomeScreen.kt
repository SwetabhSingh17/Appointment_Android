package com.example.appointment.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appointment.data.model.Appointment
import com.example.appointment.data.model.AppointmentType
import com.example.appointment.data.model.Gender
import com.example.appointment.data.repository.BookingResult
import com.example.appointment.theme.AppointmentTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// ── Colour tokens (supplement Material 3 scheme) ──────────────────────────────
private val UrgentRed = Color(0xFFD32F2F)
private val UrgentRedLight = Color(0xFFFFEBEE)
private val OnlineBlue = Color(0xFF1565C0)
private val OnlineBlueLight = Color(0xFFE3F2FD)
private val OfflineGreen = Color(0xFF2E7D32)
private val OfflineGreenLight = Color(0xFFE8F5E9)
private val WarningAmber = Color(0xFFF57F17)
private val WarningAmberLight = Color(0xFFFFF8E1)
private val GradientStart = Color(0xFF1A237E)
private val GradientEnd = Color(0xFF283593)

// ── Root screen composable ────────────────────────────────────────────────────

/**
 * Root Home screen. Wires the [HomeViewModel] and renders the complete UI.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val todayAppointments by viewModel.todayAppointments.collectAsStateWithLifecycle()

    // Confirmation dialog
    if (uiState.showConfirmationDialog && uiState.confirmedAppointment != null) {
        ConfirmationDialog(
            appointment = uiState.confirmedAppointment!!,
            onDismiss = viewModel::onConfirmationDialogDismissed
        )
    }

    Scaffold(
        topBar = { ClinicTopBar() }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Booking form card ──────────────────────────────────────────
            item {
                BookingFormCard(
                    uiState = uiState,
                    onNameChange = viewModel::onPatientNameChange,
                    onGenderChange = viewModel::onGenderChange,
                    onTypeChange = viewModel::onTypeChange,
                    onUrgentToggle = viewModel::onUrgentToggle,
                    onBook = viewModel::bookAppointment,
                    onClearResult = viewModel::clearBookingResult
                )
            }

            // ── Today's appointments header ────────────────────────────────
            item {
                TodayAppointmentsHeader(count = todayAppointments.size)
            }

            // ── Appointment list ───────────────────────────────────────────
            if (todayAppointments.isEmpty()) {
                item { EmptyAppointmentsPlaceholder() }
            } else {
                items(
                    items = todayAppointments,
                    key = { it.id }
                ) { appointment ->
                    AppointmentCard(appointment = appointment)
                }
            }

            // Bottom padding to prevent FAB overlap on smaller screens
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// ── Top App Bar ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClinicTopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(GradientStart, GradientEnd)
                )
            )
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocalHospital,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Healing Mind Neuro-Psychiatry Clinic",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = todayDateLabel(),
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun todayDateLabel(): String {
    val today = LocalDate.now()
    val dayName = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    val formatted = today.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    return "$dayName, $formatted"
}

// ── Booking Form Card ─────────────────────────────────────────────────────────

@Composable
private fun BookingFormCard(
    uiState: HomeUiState,
    onNameChange: (String) -> Unit,
    onGenderChange: (Gender) -> Unit,
    onTypeChange: (AppointmentType) -> Unit,
    onUrgentToggle: (Boolean) -> Unit,
    onBook: () -> Unit,
    onClearResult: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Card header
            Text(
                text = "New Appointment",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // ── Patient name ──────────────────────────────────────────────
            OutlinedTextField(
                value = uiState.patientName,
                onValueChange = onNameChange,
                label = { Text("Patient Name") },
                placeholder = { Text("Enter full name") },
                leadingIcon = {
                    Icon(Icons.Outlined.PersonOutline, contentDescription = null)
                },
                isError = uiState.nameError != null,
                supportingText = uiState.nameError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // ── Gender selection ──────────────────────────────────────────
            Column {
                Text(
                    text = "Gender",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GenderSegmentedButtons(
                    selectedGender = uiState.selectedGender,
                    onGenderChange = onGenderChange
                )
            }

            // ── Appointment type ──────────────────────────────────────────
            Column {
                Text(
                    text = "Appointment Type",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                AppointmentTypeToggle(
                    selectedType = uiState.selectedType,
                    onTypeChange = onTypeChange,
                    enabled = !uiState.isUrgent
                )
            }

            // ── Urgent toggle ─────────────────────────────────────────────
            UrgentToggleRow(
                isUrgent = uiState.isUrgent,
                onUrgentToggle = onUrgentToggle
            )

            // ── Booking result banners ────────────────────────────────────
            AnimatedVisibility(
                visible = uiState.bookingResult != null &&
                        uiState.bookingResult !is BookingResult.Success,
                enter = fadeIn() + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                ),
                exit = fadeOut() + slideOutVertically()
            ) {
                when (uiState.bookingResult) {
                    is BookingResult.FullyBooked -> StatusBanner(
                        message = "Fully booked for today. No more slots available.",
                        isError = true,
                        onDismiss = onClearResult
                    )
                    is BookingResult.RatioBlocked -> StatusBanner(
                        message = "Next slot reserved for an offline patient (2:1 ratio). " +
                                "Please book an offline patient first.",
                        isError = false,
                        onDismiss = onClearResult
                    )
                    else -> {}
                }
            }

            // ── Book button ───────────────────────────────────────────────
            Button(
                onClick = onBook,
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isUrgent) UrgentRed
                    else MaterialTheme.colorScheme.primary
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isUrgent) "Book Urgent Appointment"
                        else "Book Appointment",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ── Gender segmented buttons ──────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GenderSegmentedButtons(
    selectedGender: Gender,
    onGenderChange: (Gender) -> Unit
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        Gender.entries.forEachIndexed { index, gender ->
            SegmentedButton(
                selected = selectedGender == gender,
                onClick = { onGenderChange(gender) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = Gender.entries.size
                ),
                label = { Text(gender.displayName) }
            )
        }
    }
}

// ── Appointment type filter chips ─────────────────────────────────────────────

@Composable
private fun AppointmentTypeToggle(
    selectedType: AppointmentType,
    onTypeChange: (AppointmentType) -> Unit,
    enabled: Boolean
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(AppointmentType.OFFLINE, AppointmentType.ONLINE).forEach { type ->
            val isSelected = selectedType == type
            FilterChip(
                selected = isSelected,
                onClick = { if (enabled) onTypeChange(type) },
                label = { Text(type.displayName) },
                enabled = enabled,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (type == AppointmentType.OFFLINE)
                        OfflineGreenLight else OnlineBlueLight,
                    selectedLabelColor = if (type == AppointmentType.OFFLINE)
                        OfflineGreen else OnlineBlue
                )
            )
        }
    }
}

// ── Urgent toggle row ─────────────────────────────────────────────────────────

@Composable
private fun UrgentToggleRow(isUrgent: Boolean, onUrgentToggle: (Boolean) -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = if (isUrgent) UrgentRedLight else MaterialTheme.colorScheme.surfaceVariant,
        label = "urgentBg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable { onUrgentToggle(!isUrgent) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = if (isUrgent) UrgentRed else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Urgent Patient",
                    fontWeight = FontWeight.SemiBold,
                    color = if (isUrgent) UrgentRed else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Bypasses queue ratio — highest priority",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUrgent) UrgentRed.copy(alpha = 0.8f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = isUrgent,
            onCheckedChange = onUrgentToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = UrgentRed
            )
        )
    }
}

// ── Status banners ────────────────────────────────────────────────────────────

@Composable
private fun StatusBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    val bgColor = if (isError) UrgentRedLight else WarningAmberLight
    val iconColor = if (isError) UrgentRed else WarningAmber
    val textColor = if (isError) UrgentRed else Color(0xFF4A3000)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, iconColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = message,
            color = textColor,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(20.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Dismiss",
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ── Today's appointments section ──────────────────────────────────────────────

@Composable
private fun TodayAppointmentsHeader(count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Today's Appointments",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (count > 0) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = count.toString(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun EmptyAppointmentsPlaceholder() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Badge,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No appointments yet today",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Use the form above to book one.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── Individual appointment card ───────────────────────────────────────────────

@Composable
fun AppointmentCard(appointment: Appointment) {
    val type = appointment.getAppointmentType()

    val (cardBg, badgeBg, badgeText) = when (type) {
        AppointmentType.URGENT -> Triple(UrgentRedLight, UrgentRed, "URGENT")
        AppointmentType.ONLINE -> Triple(OnlineBlueLight, OnlineBlue, "ONLINE")
        AppointmentType.OFFLINE -> Triple(OfflineGreenLight, OfflineGreen, "OFFLINE")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Token badge
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "#",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = appointment.tokenNumber.toString(),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Patient info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = appointment.patientName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Type badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = appointment.gender,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = appointment.timeSlot,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ── Confirmation dialog ───────────────────────────────────────────────────────

/**
 * Shown after a successful booking. Displays the assigned token and time slot
 * prominently so the receptionist can convey the info to the patient.
 */
@Composable
fun ConfirmationDialog(
    appointment: Appointment,
    onDismiss: () -> Unit
) {
    val type = appointment.getAppointmentType()
    val isUrgent = type == AppointmentType.URGENT

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (isUrgent) UrgentRed else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Appointment Booked!",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isUrgent) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = UrgentRedLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠️ URGENT — Highest Priority",
                            color = UrgentRed,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Token circle
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            if (isUrgent) UrgentRed
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TOKEN",
                            color = if (isUrgent) Color.White
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = appointment.tokenNumber.toString(),
                            color = if (isUrgent) Color.White
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Details
                InfoRow(label = "Patient", value = appointment.patientName)
                InfoRow(label = "Gender", value = appointment.gender)
                InfoRow(label = "Type", value = type.displayName)

                // Time slot highlighted
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = appointment.timeSlot,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Done — Next Patient")
            }
        }
    )
}

// ── Helper composable ─────────────────────────────────────────────────────────

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// ── Previews ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
private fun AppointmentCardPreview() {
    AppointmentTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppointmentCard(
                Appointment(
                    id = 1, date = "2025-01-01", tokenNumber = 1,
                    patientName = "Arjun Sharma", gender = "Male",
                    type = "URGENT", timeSlot = "10:00 AM"
                )
            )
            AppointmentCard(
                Appointment(
                    id = 2, date = "2025-01-01", tokenNumber = 2,
                    patientName = "Priya Patel", gender = "Female",
                    type = "OFFLINE", timeSlot = "10:15 AM"
                )
            )
            AppointmentCard(
                Appointment(
                    id = 3, date = "2025-01-01", tokenNumber = 3,
                    patientName = "Rohit Kumar", gender = "Male",
                    type = "ONLINE", timeSlot = "10:30 AM"
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmationDialogPreview() {
    AppointmentTheme {
        ConfirmationDialog(
            appointment = Appointment(
                id = 1, date = "2025-01-01", tokenNumber = 5,
                patientName = "Sneha Reddy", gender = "Female",
                type = "OFFLINE", timeSlot = "11:00 AM"
            ),
            onDismiss = {}
        )
    }
}
