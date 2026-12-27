package com.beanie.tts.tts

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.beanie.tts.ui.BeanieAppActivity

class TtsSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(
            Intent(this, BeanieAppActivity::class.java)
                .putExtra(BeanieAppActivity.EXTRA_INITIAL_SCREEN, "voices")
        )
        finish()
    }
}
