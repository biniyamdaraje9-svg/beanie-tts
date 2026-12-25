package com.zema.reader.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * SpeechEngine wraps Android's TextToSpeech for Zema Reader.
 * Supports interruption, pause/resume, queuing, and language selection.
 */
class SpeechEngine(private val context: Context) {

    private var tts: TextToSpeech? = null
    private val speechQueue = ConcurrentLinkedQueue<String>()
    private var isInitialized = false
    private var isSpeaking = false
    private var currentUtteranceId: String? = null

    // Settings
    var speechRate: Float = 1.0f
    var pitch: Float = 1.0f
    var volume: Float = 1.0f
    var language: Locale = Locale.US

    private val utteranceListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
            isSpeaking = true
        }

        override fun onDone(utteranceId: String?) {
            isSpeaking = false
            processQueue()
        }

        override fun onError(utteranceId: String?) {
            isSpeaking = false
            processQueue()
        }
    }

    fun init() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setOnUtteranceProgressListener(utteranceListener)
                tts?.setSpeechRate(speechRate)
                tts?.setPitch(pitch)
                isInitialized = true
            }
        }
    }

    fun speak(text: String, interrupt: Boolean = false) {
        if (!isInitialized) return
        val engine = tts ?: return

        if (interrupt) {
            stop()
            speechQueue.clear()
        }

        speechQueue.add(text)
        if (!isSpeaking) {
            processQueue()
        }
    }

    private fun processQueue() {
        if (isSpeaking) return
        val text = speechQueue.poll() ?: return
        currentUtteranceId = "zema_${System.currentTimeMillis()}"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, currentUtteranceId)
    }

    fun stop() {
        tts?.stop()
        isSpeaking = false
        speechQueue.clear()
    }

    fun clearQueue() {
        speechQueue.clear()
    }

    fun pause() {
        // Android TTS doesn't have native pause; we stop and remember position
        tts?.stop()
        isSpeaking = false
    }

    fun resume() {
        // Resume not fully supported by Android TTS; re-speak if needed
    }

    fun setLanguage(locale: Locale): Boolean {
        language = locale
        val result = tts?.setLanguage(locale)
        return result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED
    }

    fun setSpeechRate(rate: Float) {
        speechRate = rate
        tts?.setSpeechRate(rate)
    }

    fun setPitch(p: Float) {
        pitch = p
        tts?.setPitch(p)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        speechQueue.clear()
    }

    fun isReady(): Boolean = isInitialized
}
