package com.beanie.tts.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VoiceOverEmail
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomNavigation
import androidx.compose.material3.BottomNavigationItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beanie.tts.ui.theme.BeanieColors
import com.beanie.tts.ui.theme.BeanieTheme

object Screen {
    object Home : Screen()
    object Voices : Screen()
    object Settings : Screen()
    object Test : Screen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeanieApp() {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val player = SpeechPlayer()
    val viewModel: BeanieViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    BeanieTheme(darkTheme = false) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Beanie", style = androidx.compose.material3.MaterialTheme.typography.titleLarge) },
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
                        icon = { Icon(imageVector = Icons.AutoMirrored.VoiceOverEmail, contentDescription = "Voices") },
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
