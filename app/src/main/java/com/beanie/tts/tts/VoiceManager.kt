package com.beanie.tts.tts

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object VoiceManager {
    private const val TAG = "VoiceManager"
    private const val VOICES_DIR = "voices"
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
            "or" to Locale("or", "ET"),
        )
        // English: built-in offline formant synthesizer, always available.
        voices["en_female"] = Voice(
            "en_female", "English Female", locales["en"]!!, "en", "female", "en_female.formant",
            available = true, defaultForLanguage = true)
        voices["en_male"] = Voice(
            "en_male", "English Male", locales["en"]!!, "en", "male", "en_male.formant",
            available = true)
        // Amharic / Afaan Oromo: text frontends ready, voice model pending.
        // Never pretends to speak these without an installed .onnx model.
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

    fun allVoices(): List<Voice> = voices.values.toList()
    fun voicesForLanguage(language: String): List<Voice> = allVoices().filter { it.language == language }

    fun getVoice(id: String): Voice? = voices[id]

    fun defaultVoice(language: String): Voice? {
        val prefs = contextOrThrow().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val savedId = prefs.getString(KEY_DEFAULT_VOICE + language, null)
        val saved = savedId?.let { voices[it] }
        return saved ?: voicesForLanguage(language).find { it.defaultForLanguage } ?: voicesForLanguage(language).firstOrNull()
    }

    fun setDefaultVoice(language: String, voiceId: String) {
        contextOrThrow().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DEFAULT_VOICE + language, voiceId).apply()
    }

    fun voiceDir(): File = File(contextOrThrow().filesDir, VOICES_DIR).apply { mkdirs() }

    fun modelFile(voice: Voice): File = File(voiceDir(), voice.modelFile)

    /** True if the voice can speak. English formant voices are always available. */
    fun isAvailable(voice: Voice): Boolean =
        if (voice.available) true else modelFile(voice).exists()

    /**
     * Downloads a voice model from a URL (optional; used when the user adds a
     * Piper ONNX model). English formant voices do not need this.
     */
    suspend fun downloadModel(voice: Voice, url: String): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                downloadBytes(url, modelFile(voice))
            }
        } catch (e: Exception) {
            Log.e(TAG, "download failed for ${voice.id}", e)
            false
        }
    }

    private suspend fun downloadBytes(urlStr: String, dest: File): Boolean = withContext(Dispatchers.IO) {
        dest.parentFile.mkdirs()
        val conn = URL(urlStr).openConnection() as HttpURLConnection
        conn.connectTimeout = 20000
        conn.readTimeout = 60000
        try {
            conn.inputStream.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            true
        } finally {
            conn.disconnect()
        }
    }
}
