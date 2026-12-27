package com.beanie.tts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beanie.tts.ui.theme.BeanieColors
import com.beanie.tts.ui.theme.BeanieTheme

enum class Screen { Home, Voices, Settings, Test }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeanieApp(viewModel: BeanieViewModel, initialScreen: Screen = Screen.Home) {
    var screen by remember { mutableStateOf(initialScreen) }
    val player = remember { SpeechPlayer() }
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    BeanieTheme(darkTheme = false) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Beanie", style = MaterialTheme.typography.titleLarge) },
                    colors = TopAppBarDefaults.mediumTopAppBarColors(
                        containerColor = BeanieColors.primary
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Navigation row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    NavButton(
                        selected = screen == Screen.Home,
                        onClick = { screen = Screen.Home },
                        icon = Icons.Default.Home,
                        label = "Home"
                    )
                    NavButton(
                        selected = screen == Screen.Voices,
                        onClick = { screen = Screen.Voices },
                        icon = Icons.Default.Settings,
                        label = "Voices"
                    )
                    NavButton(
                        selected = screen == Screen.Settings,
                        onClick = { screen = Screen.Settings },
                        icon = Icons.Default.Settings,
                        label = "Settings"
                    )
                    NavButton(
                        selected = screen == Screen.Test,
                        onClick = { screen = Screen.Test },
                        icon = Icons.Default.Mic,
                        label = "Test"
                    )
                }

                // Content
                when (screen) {
                    Screen.Home -> MainScreen(player, viewModel, Modifier)
                    Screen.Voices -> VoicesScreen(viewModel, Modifier)
                    Screen.Settings -> SettingsScreen(viewModel, Modifier)
                    Screen.Test -> TestScreen(player, viewModel, Modifier)
                }
            }
        }
    }
}

@Composable
private fun NavButton(
    selected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Column(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) BeanieColors.primary else androidx.compose.ui.graphics.Color.Unspecified
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) BeanieColors.primary else BeanieColors.onSurfaceVariant
        )
    }
}
