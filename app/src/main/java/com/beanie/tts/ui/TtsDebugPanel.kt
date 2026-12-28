package com.beanie.tts.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beanie.tts.diagnostics.TtsDiagnostics

@Composable
fun TtsDebugPanel(modifier: Modifier = Modifier) {
    val entries by TtsDiagnostics.entries.collectAsState()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Speech debug log",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).padding(top = 12.dp)
            )
            TextButton(onClick = TtsDiagnostics::clear) {
                Text("Clear")
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.small
        ) {
            Column(
                modifier = Modifier
                    .heightIn(min = 88.dp, max = 200.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                if (entries.isEmpty()) {
                    Text(
                        text = "Speech steps and errors will appear here.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    entries.forEach { entry ->
                        Text(
                            text = entry,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
