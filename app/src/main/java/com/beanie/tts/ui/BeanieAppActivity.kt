package com.beanie.tts.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.beanie.tts.ui.theme.BeanieTheme

class BeanieAppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BeanieTheme(darkTheme = false) {
                Surface(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
                    BeanieApp()
                }
            }
        }
    }
}
