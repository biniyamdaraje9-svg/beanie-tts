package com.beanie.tts.ui

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import com.beanie.tts.tts.FormantSynthesizer
import com.beanie.tts.tts.Voice
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min

/**
 * Plays PCM audio for the app's own screens (Home sample, Test screen).
 * Independent of the system TTS service used by TalkBack and other clients.
 */
class SpeechPlayer {
    private val synth = FormantSynthesizer().apply {
        load(Voice("en_default", "English", Locale.getDefault(), "en", "female",
            "default.formant", available = true))
    }

    private val trackLock = Any()
    @Volatile private var track: AudioTrack? = null
    private val playing = AtomicBoolean(false)

    fun speak(context: Context, text: String, rate: Float, pitch: Float) {
        stop()
        playing.set(true)
        val pcm = synth.synthesize(text, rate, pitch)
        Thread {
            try {
                val sampleRate = synth.sampleRate
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
                val t = AudioTrack(
                    AudioManager.STREAM_MUSIC, sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize, AudioTrack.MODE_STREAM)
                synchronized(trackLock) { track = t }
                t.play()
                val bytes = shortsToBytes(pcm)
                val chunk = bufferSize.coerceAtLeast(1024)
                var offset = 0
                while (offset < bytes.size && playing.get()) {
                    val len = min(chunk, bytes.size - offset)
                    t.write(bytes, offset, len)
                    offset += len
                }
                t.stop()
                t.release()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                playing.set(false)
                synchronized(trackLock) { track = null }
            }
        }.start()
    }

    fun stop() {
        playing.set(false)
        synchronized(trackLock) {
            track?.let { it.stop(); it.release(); track = null }
        }
    }

    fun isPlaying(): Boolean = playing.get()

    private fun shortsToBytes(shorts: ShortArray): ByteArray {
        val bytes = ByteArray(shorts.size * 2)
        for (i in shorts.indices) {
            val v = shorts[i].toInt()
            bytes[i * 2] = (v shr 8 and 0xFF).toByte()
            bytes[i * 2 + 1] = (v and 0xFF).toByte()
        }
        return bytes
    }

    private fun Int.coerceAtLeast(min: Int): Int = if (this < min) min else this
}
