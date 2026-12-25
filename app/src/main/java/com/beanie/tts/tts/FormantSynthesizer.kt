package com.beanie.tts.tts

import com.beanie.tts.language.Phoneme
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.PI
import kotlin.math.sin
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Dependency-free offline formant synthesizer.
 *
 * Generates real 16-bit mono PCM from a phoneme stream using a harmonic source
 * shaped by vowel formants, plus noise for unvoiced consonants. It needs no
 * voice model, works immediately, and is lightweight enough for 2 GB RAM phones.
 *
 * Quality: intelligible but clearly synthetic. For natural neural voices, swap
 * in a Piper ONNX model via [PiperOnnxSynthesizer] (see README).
 */
class FormantSynthesizer : Synthesizer {
    override val sampleRate: Int = 16000
    override val language: String = "en"
    override val isReady: Boolean = true

    private val stopRequested = AtomicBoolean(false)
    private var currentVoice: Voice? = null
    private var phase = 0.0

    override fun load(voice: Voice): Boolean {
        stopRequested.set(false)
        phase = 0.0
        currentVoice = voice
        return true
    }

    override fun synthesize(text: String, rate: Float, pitch: Float): ShortArray {
        stopRequested.set(false)
        val voice = currentVoice
        val baseF0 = when (voice?.gender) {
            "female" -> 210f
            else -> 120f // male default
        }
        val f0 = baseF0 * pitch.coerceIn(0.5f, 2.0f)
        val speed = rate.coerceIn(0.5f, 2.0f)

        val phonemes = com.beanie.tts.language.EnglishG2P.toPhonemes(text)
        val out = mutableListOf<Short>()

        for (p in phonemes) {
            if (stopRequested.get()) break
            val samples = renderPhoneme(p, f0, speed)
            out.addAll(samples)
        }

        return out.toShortArray()
    }

    override fun stop() {
        stopRequested.set(true)
    }

    override fun shutdown() {
        stopRequested.set(true)
        phase = 0.0
    }

    private fun renderPhoneme(p: Phoneme, f0: Float, speed: Float): List<Short> {
        val durationMs = (p.durationMs / speed).coerceIn(30f, 400f)
        val numSamples = maxOf(1, (durationMs / 1000.0 * sampleRate).toInt())
        val attack = maxOf(1, (numSamples * 0.10).toInt())
        val release = maxOf(1, (numSamples * 0.25).toInt())
        val voiced = p.voiced && p.f1 > 0
        val samples = mutableListOf<Short>()

        var env = 0f
        for (i in 0 until numSamples) {
            if (stopRequested.get()) break

            // ADSR-ish envelope.
            env = when {
                i < attack -> i.toFloat() / attack
                i > numSamples - release -> (numSamples - i).toFloat() / release
                else -> 1f
            }

            val t = i.toFloat() / sampleRate
            var sample = 0f

            if (voiced) {
                // Harmonic source shaped by three formant resonances.
                var sum = 0f
                val harmonics = min(16, sampleRate / (2 * f0.toInt().coerceAtLeast(1)))
                for (h in 1..harmonics) {
                    val f = h * f0
                    phase += 2.0 * PI * f / sampleRate
                    sum += sin(phase) * harmonicWeight(h) * resonance(f, p.f1, p.f2, p.f3)
                }
                sample = sum / harmonics.coerceAtLeast(1)
            } else {
                // Unvoiced: filtered noise burst.
                val noise = (Math.random() - 0.5) * 2.0f
                sample = noise * resonance(3000f, p.f1, p.f2, p.f3) * 0.35f
            }

            sample *= env * 0.5f
            samples.add((sample * Short.MAX_VALUE.toFloat()).coerceIn(-1f, 1f).toShort())
        }
        return samples
    }

    /** Sum of three resonant peaks (formants). */
    private fun resonance(f: Float, f1: Float, f2: Float, f3: Float): Float {
        var r = 0f
        for (fn in listOf(f1, f2, f3)) {
            if (fn > 0) {
                val bw = fn * 0.12f // bandwidth ~12% of centre
                r += 1.0f / (1.0f + ((f - fn) / bw).pow(2))
            }
        }
        return r.coerceIn(0f, 3f)
    }

    /** Spectral tilt: higher harmonics quieter. */
    private fun harmonicWeight(h: Int): Float = 1.0f / h

    private fun Int.coerceAtLeast(min: Int): Int = if (this < min) min else this
    private fun Float.coerceAtLeast(min: Float): Float = if (this < min) min else this
    private fun Float.pow(exp: Float): Float = kotlin.math.pow(this.toDouble(), exp.toDouble()).toFloat()
}
