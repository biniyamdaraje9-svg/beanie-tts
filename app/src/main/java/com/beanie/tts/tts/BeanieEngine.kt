package com.beanie.tts.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class BeanieEngine(context: Context) {
    private val appContext = context.applicationContext
    private val synths = mapOf(
        "en" to PiperSynthesizer(appContext.assets, appContext.filesDir),
        "am" to UnavailableSynthesizer("am"),
        "or" to UnavailableSynthesizer("or")
    )
    private val stopFlag = AtomicBoolean(false)

    @Volatile
    private var loadedLocale = Locale.US

    fun currentLocale(): Locale = loadedLocale

    fun isLanguageAvailable(locale: Locale): Int {
        return when (VoiceManager.languageCode(locale.language)) {
            "en" -> if (locale.country.isEmpty()) {
                TextToSpeech.LANG_AVAILABLE
            } else if (locale.country.equals("US", ignoreCase = true)) {
                TextToSpeech.LANG_COUNTRY_AVAILABLE
            } else {
                TextToSpeech.LANG_AVAILABLE
            }
            "am", "or" -> TextToSpeech.LANG_MISSING_DATA
            else -> TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    fun loadLanguage(locale: Locale): Int {
        val availability = isLanguageAvailable(locale)
        if (availability < TextToSpeech.LANG_AVAILABLE) return availability
        loadedLocale = if (locale.language.equals("en", ignoreCase = true) && locale.country.isEmpty()) {
            Locale.US
        } else {
            locale
        }
        return availability
    }

    fun beginUtterance() {
        stopFlag.set(false)
    }

    fun synthesize(text: String, voice: Voice, rate: Float, pitch: Float): ShortArray? {
        val synth = synths[voice.language] ?: return null
        if (!synth.isReady || !VoiceManager.isAvailable(voice)) return null

        return synchronized(synth) {
            if (!synth.load(voice) || stopFlag.get()) return@synchronized null
            synth.synthesize(text, rate, pitch)
        }
    }

    fun sampleRate(voice: Voice): Int = synths[voice.language]?.sampleRate ?: DEFAULT_SAMPLE_RATE

    fun stop() {
        stopFlag.set(true)
        synths.values.forEach(Synthesizer::stop)
    }

    fun isStopped(): Boolean = stopFlag.get()

    fun shutdown() {
        stop()
        synths.values.forEach(Synthesizer::shutdown)
    }

    private companion object {
        const val DEFAULT_SAMPLE_RATE = 22050
    }
}
