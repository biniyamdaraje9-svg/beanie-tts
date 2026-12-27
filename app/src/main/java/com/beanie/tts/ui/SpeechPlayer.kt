package com.beanie.tts.ui

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import com.beanie.tts.tts.PiperSynthesizer
import com.beanie.tts.tts.Voice
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.min

class SpeechPlayer {
    private val executor = Executors.newSingleThreadExecutor()
    private val trackLock = Any()
    private val generation = AtomicInteger(0)
    private val playing = AtomicBoolean(false)
    private val released = AtomicBoolean(false)

    @Volatile private var track: AudioTrack? = null
    @Volatile private var synth: PiperSynthesizer? = null

    fun speak(context: Context, text: String, rate: Float, pitch: Float, voice: Voice) {
        if (released.get()) return
        stop()
        val requestGeneration = generation.get()
        val piper = synth ?: PiperSynthesizer(context.applicationContext.assets).also { synth = it }
        playing.set(true)

        executor.execute {
            var audioTrack: AudioTrack? = null
            try {
                if (requestGeneration != generation.get()) return@execute
                check(piper.load(voice)) { "Voice ${voice.id} is not available" }
                if (requestGeneration != generation.get()) return@execute
                val pcm = piper.synthesize(text, rate, pitch)
                if (requestGeneration != generation.get() || pcm.isEmpty()) return@execute

                val sampleRate = piper.sampleRate
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                check(bufferSize > 0) { "AudioTrack returned invalid buffer size: $bufferSize" }
                val output = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM
                )
                audioTrack = output
                check(output.state == AudioTrack.STATE_INITIALIZED) { "AudioTrack initialization failed" }

                synchronized(trackLock) {
                    if (requestGeneration != generation.get()) return@execute
                    track = output
                }
                if (requestGeneration != generation.get()) return@execute
                output.play()

                val bytes = shortsToBytes(pcm)
                val chunkSize = maxOf(bufferSize, 1024)
                var offset = 0
                while (offset < bytes.size && requestGeneration == generation.get()) {
                    val length = min(chunkSize, bytes.size - offset)
                    val written = output.write(bytes, offset, length)
                    check(written > 0) { "AudioTrack write failed: $written" }
                    offset += written
                }
            } catch (e: Exception) {
                if (requestGeneration == generation.get()) {
                    Log.e(TAG, "Offline voice playback failed", e)
                }
            } finally {
                audioTrack?.let { output ->
                    runCatching {
                        if (output.state == AudioTrack.STATE_INITIALIZED &&
                            output.playState == AudioTrack.PLAYSTATE_PLAYING
                        ) {
                            output.stop()
                        }
                        output.release()
                    }.onFailure { Log.w(TAG, "Failed to release AudioTrack", it) }
                    synchronized(trackLock) {
                        if (track === output) track = null
                    }
                }
                if (requestGeneration == generation.get()) playing.set(false)
            }
        }
    }

    fun stop() {
        generation.incrementAndGet()
        playing.set(false)
        synth?.stop()
        synchronized(trackLock) {
            track?.let { output ->
                if (output.state == AudioTrack.STATE_INITIALIZED &&
                    output.playState == AudioTrack.PLAYSTATE_PLAYING
                ) {
                    runCatching { output.stop() }
                        .onFailure { Log.w(TAG, "Failed to stop AudioTrack", it) }
                }
            }
        }
    }

    fun release() {
        if (!released.compareAndSet(false, true)) return
        stop()
        executor.execute {
            synth?.shutdown()
            synth = null
        }
        executor.shutdown()
    }

    fun isPlaying(): Boolean = playing.get()

    private fun shortsToBytes(shorts: ShortArray): ByteArray {
        val bytes = ByteArray(shorts.size * 2)
        for (i in shorts.indices) {
            val value = shorts[i].toInt()
            bytes[i * 2] = (value and 0xFF).toByte()
            bytes[i * 2 + 1] = (value shr 8 and 0xFF).toByte()
        }
        return bytes
    }

    private companion object {
        const val TAG = "BeanieSpeechPlayer"
    }
}
