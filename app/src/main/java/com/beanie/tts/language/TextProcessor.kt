package com.beanie.tts.language

/**
 * Language frontend: normalizes text and splits it into speakable sentences
 * so the engine can stream audio sentence-by-sentence.
 */
interface TextProcessor {
    val language: String
    fun normalize(text: String): String
    fun splitSentences(text: String): List<String>
    fun isSupported(text: String): Boolean
}
