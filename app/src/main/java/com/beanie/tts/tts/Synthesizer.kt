package com.beanie.tts.tts

/**
 * Produces 16-bit mono PCM audio from text.
 *
 * Implementations are responsible for honouring [rate] and [pitch] and for
 * stopping promptly when [stop] is called.
 */
interface Synthesizer {
    val sampleRate: Int
    val isReady: Boolean
    val language: String

    fun load(voice: Voice): Boolean
    fun synthesize(text: String, rate: Float, pitch: Float): ShortArray
    fun stop()
    fun shutdown()
}
