package com.beanie.tts.tts

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Thin activity wrapper so the engine can expose a settings screen if the system
 * launches it. The main settings UI lives in the Compose app (SettingsScreen).
 */
class TtsSettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Delegate to the main app's settings screen is handled by the launcher
        // activity; this activity exists for manifest completeness.
        finish()
    }
}
