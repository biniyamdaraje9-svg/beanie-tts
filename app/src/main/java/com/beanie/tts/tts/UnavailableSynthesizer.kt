package com.beanie.tts.tts

/**
 * Synthesizer for languages whose voice model is not yet installed.
 * Reports not-ready so the engine never pretends to speak the language.
 */
class UnavailableSynthesizer(override val language: String) : Synthesizer {
    override val sampleRate: Int = 16000
    override val isReady: Boolean = false

    override fun load(voice: Voice): Boolean = false
    override fun synthesize(text: String, rate: Float, pitch: Float): ShortArray = emptyShortArray()
    override fun stop() {}
    override fun shutdown() {}
}
