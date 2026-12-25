package com.beanie.tts.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.beanie.tts.tts.Voice
import com.beanie.tts.ui.theme.BeanieColors

@Composable
fun SettingsScreen(viewModel: BeanieViewModel, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val languages = listOf(
            "en" to "English",
            "am" to "Amharic (\u1260\u122b\u122d\u12ca)",
            "or" to "Afaan Oromo"
        )

        Slider(
            value = viewModel.rate.value,
            onValueChange = { viewModel.setRate(it) },
            valueRange = 0.5f..2.0f,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Speech rate, currently ${"%.1f".format(viewModel.rate.value)} times normal" }
        )
        Text(
            text = "Speech rate: ${"%.1f".format(viewModel.rate.value)}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        Slider(
            value = viewModel.pitch.value,
            onValueChange = { viewModel.setPitch(it) },
            valueRange = 0.5f..2.0f,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Pitch, currently ${"%.1f".format(viewModel.pitch.value)}" }
        )
        Text(
            text = "Pitch: ${"%.1f".format(viewModel.pitch.value)}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        Text(
            text = "Default voice per language",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        for ((code, name) in languages) {
            val voice = viewModel.defaultVoice(code)
            val pending = viewModel.modelPending(code)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 52.dp)
                    .padding(vertical = 4.dp)
                    .semantics { contentDescription = "Default voice for $name: ${voice?.name ?: "none"}" }
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f).padding(start = 12.dp)
                )
                Text(
                    text = voice?.name ?: "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BeanieColors.onSurfaceVariant
                )
                if (pending) {
                    Text(
                        text = "model pending",
                        style = MaterialTheme.typography.bodySmall,
                        color = BeanieColors.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Changes apply to the app's sample/test speech and are stored for the engine.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = "To use Beanie with TalkBack, open Settings → Accessibility → Text-to-speech output and select Beanie.",
            style = MaterialTheme.typography.bodySmall,
            color = BeanieColors.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}
