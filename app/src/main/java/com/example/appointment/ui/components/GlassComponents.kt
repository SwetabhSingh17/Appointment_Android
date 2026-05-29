package com.example.appointment.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import com.example.appointment.theme.LocalGlassColor
import com.example.appointment.theme.LocalGlassBorderColor
import com.example.appointment.theme.LocalIsDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalIsDarkTheme.current,
    content: @Composable () -> Unit
) {
    val backgroundColor = LocalGlassColor.current
    val borderColor = LocalGlassBorderColor.current

    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(BorderStroke(1.dp, borderColor), shape),
        color = Color.Transparent,
        contentColor = if (isDark) Color.White else Color.Black
    ) {
        content()
    }
}

@Composable
fun LiquidBottomBar(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val items = listOf(
        Pair("Book", Icons.Filled.CalendarMonth),
        Pair("Schedule", Icons.Filled.List),
        Pair("Visited", Icons.Filled.CheckCircle)
    )
    
    GlassCard(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth()
            .height(72.dp),
        isDark = isDark
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, pair ->
                val selected = selectedIndex == index
                val scale by animateFloatAsState(if (selected) 1.2f else 1f)
                val bgColor by animateColorAsState(
                    if (selected) {
                        if (isDark) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.5f)
                    } else Color.Transparent
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgColor)
                        .clickable { onItemSelected(index) }
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .scale(scale),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = pair.second,
                        contentDescription = pair.first,
                        tint = if (isDark) Color.White else Color.Black
                    )
                }
            }
        }
    }
}
