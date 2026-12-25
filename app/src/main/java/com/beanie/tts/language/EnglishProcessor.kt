package com.beanie.tts.language

/**
 * English text frontend: light normalization + sentence splitting.
 * Works for any Latin-script English text.
 */
class EnglishProcessor : TextProcessor {
    override val language: String = "en"

    override fun normalize(text: String): String {
        return text
            .trim()
            .replace(Regex("\\s+"), " ")
            .replace(Regex("[ \t]+([,.!?;:])"), "$1") // space before punctuation
            .replace(Regex("([,.!?;:])(?=[^\\s])"), "$1 ") // ensure space after punctuation
    }

    override fun splitSentences(text: String): List<String> {
        val normalized = normalize(text)
        if (normalized.isEmpty()) return emptyList()
        // Split on sentence-ending punctuation followed by whitespace/end.
        val parts = normalized.split(Regex("(?<=[.!?])\\s+"))
        return parts.filter { it.trim().isNotEmpty() }.map { it.trim() }
    }

    override fun isSupported(text: String): Boolean = true
}
