package com.zema.reader.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Settings UI will be implemented with PreferenceFragmentCompat
        title = "Zema Reader Settings"
    }
}
