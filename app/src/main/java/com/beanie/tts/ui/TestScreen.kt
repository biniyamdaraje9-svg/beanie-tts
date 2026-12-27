package com.beanie.tts.ui

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.beanie.tts.ui.theme.BeanieColors
import kotlinx.coroutines.delay

@Composable
fun TestScreen(player: SpeechPlayer, viewModel: BeanieViewModel, modifier: Modifier) {
    val context: Context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var speaking by remember { mutableStateOf(false) }

    LaunchedEffect(speaking) {
        while (speaking && player.isPlaying()) delay(100)
        if (speaking) speaking = false
    }

    Column(modifier = modifier) {
        Text(
            text = "Test",
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Type text and press Speak to hear the selected English voice.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(text = "Text to speak") },
            placeholder = { Text(text = "Type something to speak…") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            singleLine = false,
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (text.isBlank()) return@Button
                    speaking = true
                    viewModel.defaultVoice("en")?.let { voice ->
                        player.speak(
                            context,
                            text,
                            viewModel.rate.value ?: 1.0f,
                            viewModel.pitch.value ?: 1.0f,
                            voice
                        )
                    }
                },
                enabled = !speaking && text.isNotBlank(),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
            ) {
                Text(text = if (speaking) "Speaking…" else "Speak")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    player.stop()
                    speaking = false
                },
                enabled = speaking,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
            ) {
                Text(text = "Stop")
            }
        }
    }
}
