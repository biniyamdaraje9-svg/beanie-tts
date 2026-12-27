package com.beanie.tts.tts

import android.speech.tts.SynthesisRequest
import android.speech.tts.SynthesisCallback
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeechService
import android.speech.tts.Voice as AndroidVoice
import android.util.Log
import com.beanie.tts.language.EnglishProcessor
import java.util.Locale

class BeanieTtsService : TextToSpeechService() {
    private val engine by lazy { BeanieEngine(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        VoiceManager.init(this)
    }

    override fun onIsLanguageAvailable(lang: String?, country: String?, variant: String?): Int =
        engine.isLanguageAvailable(Locale(lang.orEmpty(), country.orEmpty(), variant.orEmpty()))

    override fun onLoadLanguage(lang: String?, country: String?, variant: String?): Int =
        engine.loadLanguage(Locale(lang.orEmpty(), country.orEmpty(), variant.orEmpty()))

    override fun onGetLanguage(): Array<String> =
        engine.currentLocale().let { arrayOf(it.language, it.country, it.variant) }

    override fun onLoadVoice(voiceName: String): Int {
        val voice = VoiceManager.getVoice(voiceName) ?: return TextToSpeech.LANG_NOT_SUPPORTED
        if (!VoiceManager.isAvailable(voice)) return TextToSpeech.LANG_MISSING_DATA
        return engine.loadLanguage(voice.locale)
    }

    override fun onGetVoices(): List<AndroidVoice> =
        VoiceManager.allVoices()
            .filter(VoiceManager::isAvailable)
            .map { voice ->
                AndroidVoice(
                    voice.name,
                    voice.locale,
                    AndroidVoice.QUALITY_NORMAL,
                    AndroidVoice.LATENCY_NORMAL,
                    false,
                    emptySet()
                )
            }

    override fun onSynthesizeText(request: SynthesisRequest, callback: SynthesisCallback) {
        val locale = Locale(
            request.language.orEmpty(),
            request.country.orEmpty(),
            request.variant.orEmpty()
        )
        val language = VoiceManager.languageCode(locale.language)
        val voice = request.voiceName
            ?.let(VoiceManager::getVoice)
            ?.takeIf { it.language == language && VoiceManager.isAvailable(it) }
            ?: VoiceManager.defaultVoice(language)

        if (voice == null || !VoiceManager.isAvailable(voice)) {
            callback.error()
            return
        }

        try {
            engine.beginUtterance()
            if (callback.start(engine.sampleRate(voice), android.media.AudioFormat.ENCODING_PCM_16BIT, 1)
                != TextToSpeech.SUCCESS
            ) {
                callback.error()
                return
            }

            val chunkBytes = audioBuffer(callback) ?: return
            val sentences = EnglishProcessor().splitSentences(
                request.charSequenceText?.toString().orEmpty()
            )
            for (sentence in sentences) {
                if (engine.isStopped()) break
                val pcm = engine.synthesize(
                    sentence,
                    voice,
                    request.speechRate / 100f,
                    request.pitch / 100f
                )
                if (pcm == null) {
                    if (!engine.isStopped()) callback.error()
                    return
                }
                if (!writeAudio(pcm, chunkBytes, callback)) return
            }
            if (!engine.isStopped()) callback.done()
        } catch (e: Exception) {
            Log.e(TAG, "Speech synthesis failed", e)
            callback.error()
        }
    }

    override fun onStop() {
        engine.stop()
    }

    override fun onDestroy() {
        engine.shutdown()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "BeanieTtsService"
    }

    private fun audioBuffer(callback: SynthesisCallback): ByteArray? {
        val maxBufferBytes = callback.maxBufferSize
        if (maxBufferBytes < 2) {
            callback.error()
            return null
        }
        return ByteArray(maxBufferBytes - maxBufferBytes % 2)
    }

    private fun writeAudio(
        pcm: ShortArray,
        buffer: ByteArray,
        callback: SynthesisCallback
    ): Boolean {
        var sampleOffset = 0
        while (sampleOffset < pcm.size && !engine.isStopped()) {
            val sampleCount = minOf(buffer.size / 2, pcm.size - sampleOffset)
            for (i in 0 until sampleCount) {
                val sample = pcm[sampleOffset + i].toInt()
                buffer[i * 2] = sample.toByte()
                buffer[i * 2 + 1] = (sample shr 8).toByte()
            }
            if (callback.audioAvailable(buffer, 0, sampleCount * 2) != TextToSpeech.SUCCESS) {
                callback.error()
                return false
            }
            sampleOffset += sampleCount
        }
        return true
    }
}
