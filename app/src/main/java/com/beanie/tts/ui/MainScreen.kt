package com.beanie.tts.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.beanie.tts.diagnostics.TtsDiagnostics
import com.beanie.tts.ui.theme.BeanieColors

@Composable
fun MainScreen(player: SpeechPlayer, viewModel: BeanieViewModel, modifier: Modifier) {
    val context: Context = LocalContext.current
    val sample = "Hello. Beanie is your offline text-to-speech engine. English male and female voices are ready."

    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(
            text = "Beanie",
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = viewModel.status.value ?: "Ready",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Offline status row.
        Row(modifier = Modifier.fillMaxWidth()) {
            androidx.compose.material3.Surface(
                modifier = Modifier.sizeIn(minWidth = 120.dp, minHeight = 36.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                color = BeanieColors.primaryContainer,
                contentColor = BeanieColors.onPrimaryContainer
            ) {
                Text(text = "Fully offline", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Open the system Text-to-speech settings so the user can select Beanie.
        accessibleButton(
            label = "Open Android TTS settings",
            desc = "Open system Text-to-speech settings to select Beanie as the default engine"
        ) {
            try {
                TtsDiagnostics.info("Opening Android text-to-speech settings")
                val intent = Intent("com.android.settings.TTS_SETTINGS")
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } catch (e: Exception) {
                TtsDiagnostics.error(context, "Could not open Android TTS settings", e)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        accessibleButton(
            label = "Speak sample",
            desc = "Speak a sample sentence using the selected English voice"
        ) {
            try {
                TtsDiagnostics.info("Speak sample tapped")
                val voice = checkNotNull(viewModel.defaultVoice("en")) {
                    "No available English voice is selected"
                }
                player.speak(
                    context,
                    sample,
                    viewModel.rate.value ?: 1.0f,
                    viewModel.pitch.value ?: 1.0f,
                    voice
                )
            } catch (e: Exception) {
                TtsDiagnostics.error(context, "Could not start the sample voice", e)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        TtsDebugPanel()
    }
}

/** Button with a large touch target and an accessibility label. */
@Composable
private fun accessibleButton(
    label: String,
    desc: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics { contentDescription = desc }
    ) {
        Text(text = label)
    }
}
