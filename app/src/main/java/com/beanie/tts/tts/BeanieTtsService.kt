package com.beanie.tts.tts

import android.content.Intent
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

    override fun onLoadLanguage(locale: Locale): Int {
        Log.d("BeanieTtsService", "onLoadLanguage $locale")
        return engine.loadLanguage(locale)
    }

    override fun onIsLanguageAvailable(locale: Locale): Int {
        Log.d("BeanieTtsService", "onIsLanguageAvailable $locale")
        return engine.isLanguageAvailable(locale)
    }

    override fun onSpeak(text: String, params: Bundle, callback: Callback) {
        Log.d("BeanieTtsService", "onSpeak len=${text.length}")
        engine.speak(text, params, callback)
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
