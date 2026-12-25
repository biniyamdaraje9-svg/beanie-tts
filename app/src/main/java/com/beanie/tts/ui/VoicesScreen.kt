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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.beanie.tts.tts.Voice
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
            text = "Separate voice for each language. English works immediately; Amharic and Afaan Oromo need a model file.",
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
                val voices = viewModel.voices.filter { it.language == code }
                Column(Modifier.fillMaxWidth()) {
                    voices.forEach { voice ->
                        VoiceRow(
                            voice = voice,
                            isSelected = viewModel.defaultVoice(code)?.id == voice.id,
                            onSelect = { viewModel.setDefaultVoice(code, voice.id) }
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
            .semantics { contentDescription = "Language: $text" }
    )
}

@Composable
private fun VoiceRow(
    voice: Voice,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val available = voice.available
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onSelect() }
            .semantics {
                contentDescription = "${voice.name}, ${voice.gender}, " +
                    (if (available) "ready" else "model pending, not available yet") +
                    ". Tap to set as default ${voice.language} voice."
            }
    ) {
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = "${voice.name} (${voice.gender})",
                style = MaterialTheme.typography.bodyLarge,
                color = BeanieColors.onSurface
            )
            Text(
                text = if (available) "Ready" else "Model pending — not available yet",
                style = MaterialTheme.typography.bodySmall,
                color = if (available) BeanieColors.primary else BeanieColors.error
            )
        }
        RadioButton(
            selected = isSelected,
            onClick = { onSelect() },
            modifier = Modifier
                .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                .semantics { contentDescription = "Select ${voice.name} voice" }
        )
    }
}
