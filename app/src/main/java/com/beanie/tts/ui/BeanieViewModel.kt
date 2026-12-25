package com.beanie.tts.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.beanie.tts.tts.VoiceManager

class BeanieViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs: SharedPreferences =
        application.getSharedPreferences("beanie_ui", Context.MODE_PRIVATE)

    private companion object {
        const val KEY_RATE = "rate"
        const val KEY_PITCH = "pitch"
    }

    private val _rate = MutableLiveData(prefs.getFloat(KEY_RATE, 1.0f))
    private val _pitch = MutableLiveData(prefs.getFloat(KEY_PITCH, 1.0f))

    val rate: MutableLiveData<Float> get() = _rate
    val pitch: MutableLiveData<Float> get() = _pitch
    val status: MutableLiveData<String> = MutableLiveData("Ready — English voices loaded (offline)")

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
        VoiceManager.voicesForLanguage(language).all { !it.available }
}
