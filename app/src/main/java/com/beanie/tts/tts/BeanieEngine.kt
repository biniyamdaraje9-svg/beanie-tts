package com.beanie.tts.tts

import android.content.Context
import android.media.AudioFormat
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.Engine
import android.speech.tts.TextToSpeechService
import android.util.Log
import com.beanie.tts.language.EnglishG2P
import com.beanie.tts.language.EnglishProcessor
import com.beanie.tts.language.AmharicProcessor
import com.beanie.tts.language.OromoProcessor
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min

class BeanieEngine {
    private val TAG = "BeanieEngine"
    private val CHUNK_SHORTS = 2048

    private val synths = mutableMapOf<String, Synthesizer>()
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val stopFlag = AtomicBoolean(false)
    private var speaking = false

    @Volatile private var currentLocale: Locale? = null
    @Volatile private var currentCallback: android.speech.tts.TextToSpeechService.Callback? = null
    @Volatile private var currentUtteranceId: String? = null

    private val processors = mapOf(
        "en" to EnglishProcessor(),
        "am" to AmharicProcessor(),
        "or" to OromoProcessor(),
    )

    fun init(context: Context) {
        VoiceManager.init(context)
        synths["en"] = FormantSynthesizer()
        synths["am"] = UnavailableSynthesizer("am")
        synths["or"] = UnavailableSynthesizer("or")
    }

    fun loadLanguage(locale: Locale): Int {
        currentLocale = locale
        val language = locale.language.lowercase()
        val synth = synths[language] ?: return TextToSpeech.LANG_NOT_SUPPORTED
        if (!synth.isReady) return TextToSpeech.LANG_MISSING_DATA
        val voice = VoiceManager.defaultVoice(language) ?: return TextToSpeech.LANG_MISSING_DATA
        if (!VoiceManager.isAvailable(voice)) return TextToSpeech.LANG_MISSING_DATA
        return TextToSpeech.LANG_SUCCESS
    }

    fun isLanguageAvailable(locale: Locale): Int {
        val language = locale.language.lowercase()
        val synth = synths[language] ?: return TextToSpeech.LANG_NOT_SUPPORTED
        return if (synth.isReady) TextToSpeech.LANG_AVAILABLE else TextToSpeech.LANG_MISSING_DATA
    }

    fun speak(text: String, params: Bundle, callback: android.speech.tts.TextToSpeechService.Callback) {
        val utteranceId = params.getString(Engine.Key_PARAM_UTTERANCE_ID)
        val rate = params.getFloat(Engine.Key_PARAM_RATE, 1.0f)
        val pitch = params.getFloat(Engine.Key_PARAM_PITCH, 1.0f)
        val language = currentLocale?.language?.lowercase() ?: "en"

        val synth = synths[language]
        if (synth == null || !synth.isReady) {
            mainHandler.post { callback.onError(utteranceId) }
            return
        }

        stopFlag.set(false)
        speaking = true
        currentCallback = callback
        currentUtteranceId = utteranceId

        executor.execute {
            try {
                val processor = processors[language] ?: EnglishProcessor()
                val sentences = processor.splitSentences(text)
                Log.d(TAG, "Speaking $language: ${sentences.size} sentences, rate=$rate pitch=$pitch")

                for (sentence in sentences) {
                    if (stopFlag.get()) break
                    val pcm = synth.synthesize(sentence, rate, pitch)
                    if (pcm.isEmpty() || stopFlag.get()) break
                    feedAudio(callback, pcm, synth.sampleRate, utteranceId)
                }

                mainHandler.post {
                    if (stopFlag.get()) {
                        callback.onStop(utteranceId)
                    } else {
                        callback.onDone(utteranceId)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "speak failed", e)
                mainHandler.post { callback.onError(utteranceId) }
            } finally {
                speaking = false
                currentCallback = null
                currentUtteranceId = null
            }
        }
    }

    fun stop(utteranceId: String?) {
        stopFlag.set(true)
        synths.values.forEach { it.stop() }
        val cb = currentCallback
        val id = currentUtteranceId
        if (cb != null && id != null && id == utteranceId) {
            mainHandler.post { cb.onStop(id) }
        }
    }

    fun shutdown() {
        stopFlag.set(true)
        synths.values.forEach { it.shutdown() }
        executor.shutdown()
        currentCallback = null
        currentUtteranceId = null
    }

    fun isSpeaking(): Boolean = speaking

    private fun feedAudio(
        callback: android.speech.tts.TextToSpeechService.Callback,
        pcm: ShortArray,
        sampleRate: Int,
        utteranceId: String?
    ) {
        val bytes = shortsToBytes(pcm)
        var offset = 0
        while (offset < bytes.size && !stopFlag.get()) {
            val chunkSize = min(CHUNK_SHORTS * 2, bytes.size - offset)
            val chunk = ByteArray(chunkSize)
            System.arraycopy(bytes, offset, chunk, 0, chunkSize)
            val chunkShorts = chunkSize / 2
            val chunkMs = (chunkShorts.toDouble() / sampleRate * 1000).toLong()
            mainHandler.post {
                if (!stopFlag.get()) {
                    callback.onAudioAvailable(sampleRate, AudioFormat.ENCODING_PCM_16BIT, 1, chunk,
                        SystemClock.elapsedRealtime())
                }
            }
            offset += chunkSize
            if (chunkMs > 0) Thread.sleep(chunkMs)
        }
    }

    private fun shortsToBytes(shorts: ShortArray): ByteArray {
        val bytes = ByteArray(shorts.size * 2)
        for (i in shorts.indices) {
            val v = shorts[i].toInt()
            bytes[i * 2] = (v shr 8 and 0xFF).toByte()
            bytes[i * 2 + 1] = (v and 0xFF).toByte()
        }
        return bytes
    }
}
