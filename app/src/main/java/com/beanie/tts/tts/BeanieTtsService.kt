package com.beanie.tts.tts

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.Engine
import android.speech.tts.TextToSpeechService
import android.speech.tts.TextToSpeechService.Callback
import android.util.Log
import java.util.Locale

class BeanieTtsService : TextToSpeechService() {
    private val engine = BeanieEngine()

    override fun onCreate() {
        super.onCreate()
        Log.d("BeanieTtsService", "onCreate")
        engine.init(this)
    }

    override fun onLoadLanguage(language: String?): Int {
        val locale = language?.let { Locale.forLanguageTag(it) } ?: Locale.getDefault()
        Log.d("BeanieTtsService", "onLoadLanguage $locale")
        return engine.loadLanguage(locale)
    }

    override fun onIsLanguageAvailable(language: String?): Int {
        val locale = language?.let { Locale.forLanguageTag(it) } ?: Locale.getDefault()
        Log.d("BeanieTtsService", "onIsLanguageAvailable $locale")
        return engine.isLanguageAvailable(locale)
    }

    override fun onSpeak(text: String?, params: Bundle?, callback: Callback?) {
        Log.d("BeanieTtsService", "onSpeak len=${text?.length}")
        engine.speak(text ?: "", params ?: Bundle(), callback ?: throw IllegalStateException("callback is null"))
    }

    override fun onStop(utteranceId: String?) {
        Log.d("BeanieTtsService", "onStop $utteranceId")
        engine.stop(utteranceId)
    }

    override fun onShutdown() {
        Log.d("BeanieTtsService", "onShutdown")
        engine.shutdown()
    }
}
