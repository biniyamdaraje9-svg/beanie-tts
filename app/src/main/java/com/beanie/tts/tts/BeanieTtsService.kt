package com.beanie.tts.tts

import android.speech.tts.SynthesisRequest
import android.speech.tts.SynthesisCallback
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeechService
import android.speech.tts.Voice as AndroidVoice
import com.beanie.tts.diagnostics.TtsDiagnostics
import com.beanie.tts.language.EnglishProcessor
import java.util.Locale

class BeanieTtsService : TextToSpeechService() {
    private val engine by lazy { BeanieEngine(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        VoiceManager.init(this)
        TtsDiagnostics.info(
            "System TTS service created; supported ABIs=${android.os.Build.SUPPORTED_ABIS.joinToString()}"
        )
    }

    override fun onIsLanguageAvailable(lang: String?, country: String?, variant: String?): Int {
        val result = engine.isLanguageAvailable(Locale(lang.orEmpty(), country.orEmpty(), variant.orEmpty()))
        TtsDiagnostics.info("Language availability: ${lang.orEmpty()}-${country.orEmpty()} => $result")
        return result
    }

    override fun onLoadLanguage(lang: String?, country: String?, variant: String?): Int {
        val result = engine.loadLanguage(Locale(lang.orEmpty(), country.orEmpty(), variant.orEmpty()))
        TtsDiagnostics.info("Language load: ${lang.orEmpty()}-${country.orEmpty()} => $result")
        return result
    }

    override fun onGetLanguage(): Array<String> =
        engine.currentLocale().let { arrayOf(it.language, it.country, it.variant) }

    override fun onLoadVoice(voiceName: String): Int {
        val voice = VoiceManager.getVoice(voiceName)
        if (voice == null) {
            TtsDiagnostics.error(this, "Android requested unknown voice: $voiceName")
            return TextToSpeech.LANG_NOT_SUPPORTED
        }
        if (!VoiceManager.isAvailable(voice)) {
            TtsDiagnostics.error(this, "Android requested unavailable voice: ${voice.id}")
            return TextToSpeech.LANG_MISSING_DATA
        }
        TtsDiagnostics.info("Android loaded voice: ${voice.id}")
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
        TtsDiagnostics.info(
            "System TTS request: language=${locale.toLanguageTag()}, chars=${request.charSequenceText?.length ?: 0}"
        )
        val voice = request.voiceName
            ?.let(VoiceManager::getVoice)
            ?.takeIf { it.language == language && VoiceManager.isAvailable(it) }
            ?: VoiceManager.defaultVoice(language)

        if (voice == null || !VoiceManager.isAvailable(voice)) {
            TtsDiagnostics.error(this, "No available voice for requested language: $language")
            callback.error()
            return
        }
        TtsDiagnostics.info("System voice selected: ${voice.id}")

        try {
            engine.beginUtterance()
            val sampleRate = engine.sampleRate(voice)
            check(sampleRate > 0) { "Invalid model sample rate: $sampleRate" }
            val startResult = callback.start(
                sampleRate,
                android.media.AudioFormat.ENCODING_PCM_16BIT,
                1
            )
            if (startResult != TextToSpeech.SUCCESS) {
                TtsDiagnostics.error(this, "Android rejected synthesis start: result=$startResult")
                callback.error()
                return
            }
            TtsDiagnostics.info(
                "Synthesis callback started: sampleRate=$sampleRate, encoding=PCM_16BIT, channels=mono"
            )

            val chunkBytes = audioBuffer(callback) ?: return
            val sentences = EnglishProcessor().splitSentences(
                request.charSequenceText?.toString().orEmpty()
            )
            TtsDiagnostics.info("System request split into ${sentences.size} sentence(s)")
            for (sentence in sentences) {
                if (engine.isStopped()) break
                val pcm = engine.synthesize(
                    sentence,
                    voice,
                    request.speechRate / 100f,
                    request.pitch / 100f
                )
                if (pcm == null || pcm.isEmpty()) {
                    if (!engine.isStopped()) callback.error()
                    if (!engine.isStopped()) {
                        TtsDiagnostics.error(this, "System synthesis returned no audio")
                    }
                    return
                }
                if (!writeAudio(pcm, chunkBytes, callback)) return
            }
            if (!engine.isStopped()) {
                callback.done()
                TtsDiagnostics.info("System TTS callback completed")
            }
        } catch (e: Exception) {
            TtsDiagnostics.error(this, "System TTS synthesis failed", e)
            callback.error()
        } catch (e: LinkageError) {
            TtsDiagnostics.error(this, "System TTS native runtime failed", e)
            callback.error()
        }
    }

    override fun onStop() {
        TtsDiagnostics.info("System TTS stop requested")
        engine.stop()
    }

    override fun onDestroy() {
        engine.shutdown()
        super.onDestroy()
    }

    private fun audioBuffer(callback: SynthesisCallback): ByteArray? {
        val maxBufferBytes = callback.maxBufferSize
        if (maxBufferBytes < 2) {
            TtsDiagnostics.error(this, "Android supplied an invalid TTS audio buffer: $maxBufferBytes bytes")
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
                TtsDiagnostics.error(this, "Android rejected synthesized PCM audio")
                callback.error()
                return false
            }
            sampleOffset += sampleCount
        }
        return true
    }
}
