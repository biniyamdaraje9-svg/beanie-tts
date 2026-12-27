package com.beanie.tts.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.beanie.tts.tts.VoiceManager

class BeanieViewModel(application: Application) : AndroidViewModel(application) {
    init {
        VoiceManager.init(application)
    }

    private val prefs: SharedPreferences =
        application.getSharedPreferences("beanie_ui", Context.MODE_PRIVATE)

    private companion object {
        const val KEY_RATE = "rate"
        const val KEY_PITCH = "pitch"
    }

    private val _rate = mutableStateOf(prefs.getFloat(KEY_RATE, 1.0f))
    private val _pitch = mutableStateOf(prefs.getFloat(KEY_PITCH, 1.0f))

    val rate: MutableState<Float> get() = _rate
    val pitch: MutableState<Float> get() = _pitch
    val status: MutableState<String> = mutableStateOf("Ready — English voices loaded (offline)")

    val voices: List<com.beanie.tts.tts.Voice> = VoiceManager.allVoices()

    fun setRate(value: Float) {
        _rate.value = value
        prefs.edit().putFloat(KEY_RATE, value).apply()
    }

    fun setPitch(value: Float) {
        _pitch.value = value
        prefs.edit().putFloat(KEY_PITCH, value).apply()
    }

    fun defaultVoice(language: String): com.beanie.tts.tts.Voice? =
        VoiceManager.defaultVoice(language)

    fun setDefaultVoice(language: String, voiceId: String) {
        VoiceManager.setDefaultVoice(language, voiceId)
    }

    fun modelPending(language: String): Boolean =
        VoiceManager.voicesForLanguage(language).none(VoiceManager::isAvailable)
}
