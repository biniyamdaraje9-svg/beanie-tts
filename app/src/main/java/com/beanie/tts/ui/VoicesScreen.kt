package com.beanie.tts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beanie.tts.tts.Voice
import com.beanie.tts.tts.VoiceManager
import com.beanie.tts.ui.theme.BeanieColors

@Composable
fun VoicesScreen(viewModel: BeanieViewModel, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "Voices",
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Choose a default voice independently for each language. All ready voices stay available to the system engine.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val languages = listOf(
            "en" to "English",
            "am" to "Amharic (\u1260\u122b\u122d\u12ca)",
            "or" to "Afaan Oromo"
        )

        LazyColumn {
            items(languages, key = { it.first }) { (code, name) ->
                SectionHeader(text = name)
                var selectedVoiceId by remember(code) {
                    mutableStateOf(viewModel.defaultVoice(code)?.id)
                }
                val voices = viewModel.voices.filter { it.language == code }
                Column(Modifier.fillMaxWidth()) {
                    voices.forEach { voice ->
                        VoiceRow(
                            voice = voice,
                            isSelected = selectedVoiceId == voice.id,
                            onSelect = {
                                viewModel.setDefaultVoice(code, voice.id)
                                selectedVoiceId = voice.id
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun VoiceRow(
    voice: Voice,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val available = VoiceManager.isAvailable(voice)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = available, onClick = onSelect)
    ) {
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = voice.name,
                style = MaterialTheme.typography.bodyLarge,
                color = BeanieColors.onSurface
            )
            Text(
                text = if (available) "Ready for offline speech" else "Voice package not installed",
                style = MaterialTheme.typography.bodySmall,
                color = if (available) BeanieColors.primary else BeanieColors.error
            )
        }
        RadioButton(
            selected = isSelected,
            onClick = { if (available) onSelect() },
            enabled = available,
            modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp)
        )
    }
}
