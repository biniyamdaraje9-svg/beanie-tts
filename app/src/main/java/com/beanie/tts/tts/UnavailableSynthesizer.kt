package com.beanie.tts.tts

class UnavailableSynthesizer(override val language: String) : Synthesizer {
    override val sampleRate: Int = 16000
    override val isReady: Boolean = false

    override fun load(voice: Voice): Boolean = false
    override fun synthesize(text: String, rate: Float, pitch: Float): ShortArray = ShortArray(0)
    override fun stop() {}
    override fun shutdown() {}
}
