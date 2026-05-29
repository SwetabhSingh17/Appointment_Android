package com.example.appointment.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch
import com.example.appointment.ui.screens.BookScreen
import com.example.appointment.ui.screens.ScheduleScreen
import com.example.appointment.ui.screens.VisitedScreen
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AppNavigation(viewModel: AppointmentViewModel) {
    val countersState by viewModel.countersState.collectAsState()
    val themeMode = countersState.themeMode
    val isDark = com.example.appointment.theme.LocalIsDarkTheme.current

    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("Healing Mind Neuro-Psychiatry Clinic", color = if (isDark) Color.White else Color.Black) },
                actions = {
                    IconButton(onClick = {
                        val nextMode = (themeMode + 1) % 3
                        viewModel.setThemeMode(nextMode)
                    }) {
                        val icon = when(themeMode) {
                            1 -> Icons.Filled.LightMode
                            2 -> Icons.Filled.DarkMode
                            else -> Icons.Filled.SettingsBrightness
                        }
                        Icon(icon, contentDescription = "Toggle Theme", tint = if (isDark) Color.White else Color.Black)
                    }
                }
            )
        },
        bottomBar = {
            com.example.appointment.ui.components.LiquidBottomBar(
                selectedIndex = pagerState.currentPage,
                onItemSelected = { index ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.padding(innerPadding)
        ) { page ->
            when (page) {
                0 -> BookScreen(viewModel = viewModel)
                1 -> ScheduleScreen(viewModel = viewModel)
                2 -> VisitedScreen(
                    viewModel = viewModel,
                    onClearData = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    }
                )
            }
        }
    }
}
