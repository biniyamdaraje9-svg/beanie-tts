package com.beanie.tts.language

/**
 * Amharic text frontend. Normalization and sentence splitting are ready;
 * synthesis is unavailable until an Amharic voice model is installed.
 * Never pretends to speak Amharic without a model.
 */
class AmharicProcessor : TextProcessor {
    override val language: String = "am"

    override fun normalize(text: String): String {
        return text.trim().replace(Regex("\\s+"), " ")
    }

    override fun splitSentences(text: String): List<String> {
        // Amharic sentence delimiter is the U+1362 Ethiopic full stop "።".
        val normalized = normalize(text)
        if (normalized.isEmpty()) return emptyList()
        return normalized.split("።").filter { it.trim().isNotEmpty() }.map { it.trim() + "።" }
    }

    override fun isSupported(text: String): Boolean = text.any { it.codePointAt(0) in 0x1200..0x137F }
}
