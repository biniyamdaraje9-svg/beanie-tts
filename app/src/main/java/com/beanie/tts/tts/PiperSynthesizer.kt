package com.beanie.tts.tts

import android.content.res.AssetManager
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.min

class PiperSynthesizer(private val assets: AssetManager) : Synthesizer {
    private data class ModelFiles(
        val model: String,
        val tokens: String
    )

    private val modelFiles = mapOf(
        "en_female" to ModelFiles(
            model = "$ASSET_DIR/en_US-amy-medium.onnx",
            tokens = "$ASSET_DIR/amy-tokens.txt"
        ),
        "en_male" to ModelFiles(
            model = "$ASSET_DIR/en_US-joe-medium.onnx",
            tokens = "$ASSET_DIR/joe-tokens.txt"
        )
    )

    private val stopRequested = AtomicBoolean(false)
    private var loadedVoiceId: String? = null
    private var tts: OfflineTts? = null

    override val language: String = "en"
    override val isReady: Boolean = true
    override var sampleRate: Int = DEFAULT_SAMPLE_RATE
        private set

    override fun load(voice: Voice): Boolean {
        val files = modelFiles[voice.id] ?: return false
        stopRequested.set(false)
        if (loadedVoiceId != voice.id) {
            val previous = tts
            tts = null
            loadedVoiceId = null
            previous?.release()
            val vits = OfflineTtsVitsModelConfig(
                model = files.model,
                tokens = files.tokens,
                dataDir = "$ASSET_DIR/espeak-ng-data"
            )
            val config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(vits = vits, numThreads = 2),
                maxNumSentences = 1
            )
            val engine = OfflineTts(assets, config)
            val engineSampleRate = engine.sampleRate()
            if (engineSampleRate <= 0 || engine.numSpeakers() <= 0) {
                engine.release()
                error("Piper voice ${voice.id} failed to load from app assets")
            }
            tts = engine
            loadedVoiceId = voice.id
            sampleRate = engineSampleRate
        }
        return true
    }

    override fun synthesize(text: String, rate: Float, pitch: Float): ShortArray {
        val engine = tts ?: return ShortArray(0)
        val audio = engine.generateWithCallback(
            text = text,
            sid = 0,
            speed = rate.coerceIn(0.5f, 2.0f)
        ) {
            if (stopRequested.get()) 0 else 1
        }
        if (stopRequested.get()) return ShortArray(0)
        check(text.isBlank() || audio.samples.isNotEmpty()) {
            "Piper returned no audio for voice $loadedVoiceId"
        }

        val samples = shiftPitch(audio.samples, pitch.coerceIn(0.5f, 2.0f))
        return ShortArray(samples.size) { index ->
            (samples[index].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    override fun stop() {
        stopRequested.set(true)
    }

    override fun shutdown() {
        stop()
        tts?.release()
        tts = null
        loadedVoiceId = null
    }

    private fun shiftPitch(samples: FloatArray, pitch: Float): FloatArray {
        if (abs(pitch - 1f) < 0.001f || samples.isEmpty()) return samples
        val outputSize = (samples.size / pitch).toInt().coerceAtLeast(1)
        return FloatArray(outputSize) { index ->
            val sourcePosition = index * pitch
            val left = sourcePosition.toInt().coerceAtMost(samples.lastIndex)
            val right = min(left + 1, samples.lastIndex)
            val fraction = sourcePosition - left
            samples[left] * (1f - fraction) + samples[right] * fraction
        }
    }

    private companion object {
        const val ASSET_DIR = "voices/piper"
        const val DEFAULT_SAMPLE_RATE = 22050
    }
}
