package com.beanie.tts.tts

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeechService
import android.util.Log
import java.util.Locale

class BeanieTtsService : TextToSpeechService() {
    private const val TAG = "BeanieTtsService"
    private val engine = BeanieEngine()

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
        engine.init(this)
    }

    override fun onLoadLanguage(locale: Locale): Int {
        Log.d(TAG, "onLoadLanguage $locale")
        return engine.loadLanguage(locale)
    }

    override fun onIsLanguageAvailable(locale: Locale): Int {
        Log.d(TAG, "onIsLanguageAvailable $locale")
        return engine.isLanguageAvailable(locale)
    }

    override fun onSpeak(text: String, params: Bundle, callback: TextToSpeechService.Callback) {
        Log.d(TAG, "onSpeak len=${text.length}")
        engine.speak(text, params, callback)
    }

    override fun onStop(utteranceId: String?) {
        Log.d(TAG, "onStop $utteranceId")
        engine.stop(utteranceId)
    }

    override fun onShutdown() {
        Log.d(TAG, "onShutdown")
        engine.shutdown()
    }
}
