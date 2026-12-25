package com.beanie.tts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VoiceOverEmail
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beanie.tts.ui.theme.BeanieColors
import com.beanie.tts.ui.theme.BeanieTheme

sealed object Screen {
    object Home : Screen()
    object Voices : Screen()
    object Settings : Screen()
    object Test : Screen()
}

@Composable
fun BeanieApp() {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val player = SpeechPlayer()
    val viewModel: BeanieViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    BeanieTheme(darkTheme = false) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Beanie", style = MaterialTheme.typography.titleLarge) },
                    colors = TopAppBarDefaults.mediumTopAppBarColors(
                        containerColor = BeanieColors.primary
                    )
                )
            },
            bottomBar = {
                BottomNavigation {
                    BottomNavigationItem(
                        selected = screen == Screen.Home,
                        onClick = { screen = Screen.Home },
                        icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    BottomNavigationItem(
                        selected = screen == Screen.Voices,
                        onClick = { screen = Screen.Voices },
                        icon = { Icon(imageVector = Icons.Default.VoiceOverEmail, contentDescription = "Voices") },
                        label = { Text("Voices") }
                    )
                    BottomNavigationItem(
                        selected = screen == Screen.Settings,
                        onClick = { screen = Screen.Settings },
                        icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") }
                    )
                    BottomNavigationItem(
                        selected = screen == Screen.Test,
                        onClick = { screen = Screen.Test },
                        icon = { Icon(imageVector = Icons.Default.Mic, contentDescription = "Test") },
                        label = { Text("Test") }
                    )
                }
            }
        ) { padding ->
            when (screen) {
                Screen.Home -> MainScreen(player, viewModel, Modifier.padding(padding))
                Screen.Voices -> VoicesScreen(viewModel, Modifier.padding(padding))
                Screen.Settings -> SettingsScreen(viewModel, Modifier.padding(padding))
                Screen.Test -> TestScreen(player, viewModel, Modifier.padding(padding))
            }
        }
    }
}
