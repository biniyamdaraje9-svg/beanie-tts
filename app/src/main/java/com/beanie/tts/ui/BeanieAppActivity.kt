package com.beanie.tts.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.beanie.tts.ui.theme.BeanieTheme

class BeanieAppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewModel = BeanieViewModel(application)
        val initialScreen = if (intent.getStringExtra(EXTRA_INITIAL_SCREEN) == "voices") {
            Screen.Voices
        } else {
            Screen.Home
        }
        setContent {
            BeanieTheme(darkTheme = false) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BeanieApp(viewModel, initialScreen)
                }
            }
        }
    }

    companion object {
        const val EXTRA_INITIAL_SCREEN = "com.beanie.tts.initial_screen"
    }
}
