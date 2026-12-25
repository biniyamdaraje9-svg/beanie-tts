package com.beanie.tts.language

/**
 * Afaan Oromo text frontend. Normalization and sentence splitting are ready;
 * synthesis is unavailable until an Oromo voice model is installed.
 * Never pretends to speak Afaan Oromo without a model.
 */
class OromoProcessor : TextProcessor {
    override val language: String = "or"

    override fun normalize(text: String): String {
        return text.trim().replace(Regex("\\s+"), " ")
    }

    override fun splitSentences(text: String): List<String> {
        val normalized = normalize(text)
        if (normalized.isEmpty()) return emptyList()
        return normalized.split(Regex("(?<=[.!?])\\s+"))
            .filter { it.trim().isNotEmpty() }
            .map { it.trim() }
    }

    override fun isSupported(text: String): Boolean = true
}
