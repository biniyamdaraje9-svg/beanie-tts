package com.beanie.tts.tts

import android.content.Context
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object VoiceManager {
    private const val PREFS = "beanie_tts"
    private const val KEY_DEFAULT_VOICE = "default_voice_"

    @Volatile private var context: Context? = null
    private val voices = ConcurrentHashMap<String, Voice>()

    fun init(context: Context) {
        this.context = context
        registerDefaultVoices()
    }

    private fun contextOrThrow(): Context = context ?: error("VoiceManager not initialised")

    private fun registerDefaultVoices() {
        val locales = mapOf(
            "en" to Locale("en", "US"),
            "am" to Locale("am", "ET"),
            "or" to Locale("om", "ET"),
        )
        voices["en_female"] = Voice(
            "en_female", "English (US) Female - Amy", locales["en"]!!, "en", "female",
            "voices/piper/en_US-amy-medium.onnx",
            available = true, defaultForLanguage = true)
        voices["en_male"] = Voice(
            "en_male", "English (US) Male - Joe", locales["en"]!!, "en", "male",
            "voices/piper/en_US-joe-medium.onnx",
            available = true)
        voices["am_female"] = Voice(
            "am_female", "Amharic Female (\u1260\u122b\u122d\u12ca)", locales["am"]!!, "am", "female",
            "am_female.onnx", available = false)
        voices["am_male"] = Voice(
            "am_male", "Amharic Male (\u1260\u122b\u122d\u12ca)", locales["am"]!!, "am", "male",
            "am_male.onnx", available = false)
        voices["or_female"] = Voice(
            "or_female", "Afaan Oromo Female", locales["or"]!!, "or", "female", "or_female.onnx",
            available = false)
        voices["or_male"] = Voice(
            "or_male", "Afaan Oromo Male", locales["or"]!!, "or", "male", "or_male.onnx",
            available = false)
    }

    fun allVoices(): List<Voice> = voices.values.sortedBy { it.id }
    fun availableVoices(): List<Voice> = allVoices().filter(::isAvailable)
    fun voicesForLanguage(language: String): List<Voice> =
        allVoices().filter { it.language == language }

    fun getVoice(idOrName: String): Voice? =
        voices[idOrName] ?: allVoices().firstOrNull { it.name == idOrName }

    fun languageCode(localeLanguage: String): String =
        when (localeLanguage.lowercase(Locale.ROOT)) {
            "eng" -> "en"
            "amh" -> "am"
            "orm", "om" -> "or"
            else -> localeLanguage.lowercase(Locale.ROOT)
        }

    fun defaultVoice(language: String): Voice? {
        val prefs = contextOrThrow().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val savedId = prefs.getString(KEY_DEFAULT_VOICE + language, null)
        val saved = savedId?.let { voices[it] }
        return saved?.takeIf(::isAvailable)
            ?: voicesForLanguage(language).find { it.defaultForLanguage && isAvailable(it) }
            ?: voicesForLanguage(language).firstOrNull(::isAvailable)
    }

    fun setDefaultVoice(language: String, voiceId: String) {
        val voice = requireNotNull(voices[voiceId]) { "Unknown voice: $voiceId" }
        require(voice.language == language && isAvailable(voice)) {
            "Voice $voiceId is not available for language $language"
        }
        contextOrThrow().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DEFAULT_VOICE + language, voiceId).apply()
    }

    fun isAvailable(voice: Voice): Boolean = voice.available
}
