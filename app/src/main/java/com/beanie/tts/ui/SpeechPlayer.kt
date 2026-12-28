package com.beanie.tts.ui

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import com.beanie.tts.diagnostics.TtsDiagnostics
import com.beanie.tts.tts.PiperSynthesizer
import com.beanie.tts.tts.Voice
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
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
        TtsDiagnostics.info("Speech request received: voice=${voice.id}, chars=${text.length}")
        try {
            check(!released.get()) { "Speech player has already been released" }
            check(text.isNotBlank()) { "Enter text before starting speech" }
            TtsDiagnostics.info("Voice selected: ${voice.id}")
            stop()
            val requestGeneration = generation.get()
            val appContext = context.applicationContext
            val piper = synth ?: PiperSynthesizer(appContext.assets, appContext.filesDir).also { synth = it }
            playing.set(true)

            executor.execute {
                var audioTrack: AudioTrack? = null
                try {
                    if (requestGeneration != generation.get()) return@execute
                    check(piper.load(voice)) { "Voice ${voice.id} is not available" }
                    if (requestGeneration != generation.get()) return@execute
                    val pcm = piper.synthesize(text, rate, pitch)
                    if (requestGeneration != generation.get()) return@execute
                    check(pcm.isNotEmpty()) { "Synthesis returned no audio" }
                    check(pcm.any { it != 0.toShort() }) { "Synthesis returned silent audio" }
                    TtsDiagnostics.info("Synthesis complete: ${pcm.size} PCM samples")

                    val sampleRate = piper.sampleRate
                    check(sampleRate > 0) { "Invalid model sample rate: $sampleRate" }
                    val audioManager =
                        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val streamVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                    TtsDiagnostics.info("Media stream volume: $streamVolume")
                    if (streamVolume == 0) {
                        TtsDiagnostics.warning(
                            appContext,
                            "Media volume is muted; raise the phone volume"
                        )
                    }
                    val bufferSize = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                    check(bufferSize > 0) {
                        "AudioTrack returned invalid buffer size: $bufferSize"
                    }
                    val output = AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferSize,
                        AudioTrack.MODE_STREAM
                    )
                    audioTrack = output
                    TtsDiagnostics.info(
                        "AudioTrack created, state=${output.state}, sampleRate=$sampleRate, " +
                            "channel=mono, encoding=PCM_16BIT, bufferBytes=$bufferSize"
                    )
                    check(output.state == AudioTrack.STATE_INITIALIZED) {
                        "AudioTrack initialization failed: state=${output.state}"
                    }

                    synchronized(trackLock) {
                        if (requestGeneration != generation.get()) return@execute
                        track = output
                    }
                    if (requestGeneration != generation.get()) return@execute
                    output.play()
                    TtsDiagnostics.info("Playback started")

                    val bytes = shortsToBytes(pcm)
                    val chunkSize = maxOf(bufferSize - bufferSize % 2, 1024)
                    var offset = 0
                    while (offset < bytes.size && requestGeneration == generation.get()) {
                        val length = min(chunkSize, bytes.size - offset)
                        val written = output.write(bytes, offset, length)
                        check(written > 0) {
                            "AudioTrack write failed: result=$written, offset=$offset, total=${bytes.size}"
                        }
                        offset += written
                    }
                    if (requestGeneration == generation.get()) {
                        while (output.playbackHeadPosition.toLong() < pcm.size &&
                            requestGeneration == generation.get()
                        ) {
                            Thread.sleep(20)
                        }
                        if (requestGeneration == generation.get()) {
                            TtsDiagnostics.info("Playback finished: ${pcm.size} frames played")
                        }
                    }
                } catch (e: Exception) {
                    if (requestGeneration == generation.get()) {
                        TtsDiagnostics.error(appContext, "Speech synthesis or playback failed", e)
                    }
                } catch (e: LinkageError) {
                    if (requestGeneration == generation.get()) {
                        TtsDiagnostics.error(
                            appContext,
                            "Native speech runtime failed to load or run",
                            e
                        )
                    }
                } catch (e: OutOfMemoryError) {
                    if (requestGeneration == generation.get()) {
                        TtsDiagnostics.error(
                            appContext,
                            "Not enough memory to synthesize this text; try a shorter sentence",
                            e
                        )
                    }
                } finally {
                    audioTrack?.let { output ->
                        try {
                            if (output.state == AudioTrack.STATE_INITIALIZED &&
                                output.playState != AudioTrack.PLAYSTATE_STOPPED
                            ) {
                                output.stop()
                            }
                        } catch (e: Exception) {
                            TtsDiagnostics.error(appContext, "Failed to stop AudioTrack", e)
                        }
                        try {
                            output.release()
                        } catch (e: Exception) {
                            TtsDiagnostics.error(appContext, "Failed to release AudioTrack", e)
                        } finally {
                            synchronized(trackLock) {
                                if (track === output) track = null
                            }
                        }
                    }
                    if (requestGeneration == generation.get()) playing.set(false)
                }
            }
        } catch (e: Exception) {
            playing.set(false)
            TtsDiagnostics.error(context, "Could not start speech", e)
        } catch (e: LinkageError) {
            playing.set(false)
            TtsDiagnostics.error(context, "Could not initialize the native speech runtime", e)
        }
    }

    fun stop() {
        generation.incrementAndGet()
        playing.set(false)
        synth?.stop()
        TtsDiagnostics.info("Speech stop requested")
        synchronized(trackLock) {
            track?.let { output ->
                if (output.state == AudioTrack.STATE_INITIALIZED &&
                    output.playState == AudioTrack.PLAYSTATE_PLAYING
                ) {
                    try {
                        output.stop()
                    } catch (e: Exception) {
                        TtsDiagnostics.error(null, "Failed to stop AudioTrack", e)
                    }
                }
            }
        }
    }

    fun release() {
        if (!released.compareAndSet(false, true)) return
        stop()
        try {
            executor.execute {
                try {
                    synth?.shutdown()
                    synth = null
                    TtsDiagnostics.info("Speech player released")
                } catch (e: Exception) {
                    TtsDiagnostics.error(null, "Failed to release speech model", e)
                } catch (e: LinkageError) {
                    TtsDiagnostics.error(null, "Native runtime failed during release", e)
                }
            }
        } catch (e: RejectedExecutionException) {
            TtsDiagnostics.error(null, "Speech player cleanup could not be scheduled", e)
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
}
