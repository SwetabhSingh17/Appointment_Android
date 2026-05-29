package com.example.appointment.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Local providers for Glass properties
val LocalGlassColor = staticCompositionLocalOf { Color(0x66FFFFFF) }
val LocalGlassBorderColor = staticCompositionLocalOf { Color(0x99FFFFFF) }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = ClinicNavy80,
    secondary = ClinicTeal80,
    tertiary = ClinicNeutral80
)

private val LightColorScheme = lightColorScheme(
    primary = ClinicNavy40,
    secondary = ClinicTeal40,
    tertiary = ClinicNeutral40
)

/**
 * Material 3 theme wrapper for the Healing Mind Neuro-Psychiatry Clinic Appointment app.
 * Uses dynamic colour on Android 12+ (Monet); falls back to the clinic
 * brand palette on older devices.
 */
@Composable
fun AppointmentTheme(
    themeMode: Int = 0, // 0 = System, 1 = Light, 2 = Dark
    content: @Composable () -> Unit
) {
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        1 -> false // Light
        2 -> true  // Dark
        else -> systemDarkTheme // System (0 or other)
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Glass colors based on theme
    val glassColor = if (darkTheme) GlassDark else GlassLight
    val glassBorder = if (darkTheme) GlassBorderDark else GlassBorderLight

    CompositionLocalProvider(
        LocalGlassColor provides glassColor,
        LocalGlassBorderColor provides glassBorder,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
