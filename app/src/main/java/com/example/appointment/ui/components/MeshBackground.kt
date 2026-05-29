package com.example.appointment.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.example.appointment.theme.LocalIsDarkTheme

@Composable
fun MeshGradientBackground(modifier: Modifier = Modifier) {
    val isDark = LocalIsDarkTheme.current
    val infiniteTransition = rememberInfiniteTransition(label = "mesh")

    val p1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "p1"
    )

    val p2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "p2"
    )

    val color1 = if (isDark) Color(0xFF1E0B3B) else Color(0xFFE0F7FA) // Light Cyan
    val color2 = if (isDark) Color(0xFF0F1E40) else Color(0xFFE1BEE7) // Soft Purple/Pink
    val color3 = if (isDark) Color(0xFF260D25) else Color(0xFFB3E5FC) // Light Blue
    val color4 = if (isDark) Color(0xFF1A1A2E) else Color(0xFFF1F8E9) // Soft Green

    Canvas(modifier = modifier.fillMaxSize().background(color1)) {
        val width = size.width
        val height = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color2, Color.Transparent),
                center = Offset(width * p1, height * 0.3f),
                radius = width * 0.8f
            ),
            radius = width * 0.8f,
            center = Offset(width * p1, height * 0.3f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color3, Color.Transparent),
                center = Offset(width * 0.8f, height * p2),
                radius = width * 0.9f
            ),
            radius = width * 0.9f,
            center = Offset(width * 0.8f, height * p2)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color4, Color.Transparent),
                center = Offset(width * 0.2f, height * (1 - p1)),
                radius = width * 0.7f
            ),
            radius = width * 0.7f,
            center = Offset(width * 0.2f, height * (1 - p1))
        )
    }
}
