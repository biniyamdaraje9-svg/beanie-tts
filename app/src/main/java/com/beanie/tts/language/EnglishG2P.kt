package com.beanie.tts.language

/**
 * Tiny rule-based English grapheme-to-phoneme front end.
 * Produces a stream of [Phoneme] with formants for the offline synthesizer.
 * Not perfect, but sufficient for intelligible, fully offline synthesis.
 */
object EnglishG2P {
    private val VOWELS = mapOf(
        'a' to Phoneme("AH", true, 570f, 1180f, 2490f, 110f),
        'e' to Phoneme("EH", true, 530f, 1850f, 2490f, 90f),
        'i' to Phoneme("IH", true, 340f, 2090f, 2650f, 90f),
        'o' to Phoneme("AO", true, 570f, 840f, 2390f, 110f),
        'u' to Phoneme("UH", true, 440f, 1020f, 2290f, 90f),
    )

    private val CONSONANTS = mapOf(
        'b' to Phoneme("B", true, 700f, 1200f, 2500f, 70f),
        'c' to Phoneme("K", false, 2000f, 3000f, 4000f, 60f),
        'd' to Phoneme("D", true, 700f, 1200f, 2500f, 70f),
        'f' to Phoneme("F", false, 2500f, 3500f, 4500f, 80f),
        'g' to Phoneme("G", true, 700f, 1200f, 2500f, 70f),
        'h' to Phoneme("HH", false, 1500f, 2500f, 3500f, 70f),
        'j' to Phoneme("JH", true, 1000f, 2000f, 3000f, 80f),
        'k' to Phoneme("K", false, 2000f, 3000f, 4000f, 60f),
        'l' to Phoneme("L", true, 400f, 1200f, 2500f, 90f),
        'm' to Phoneme("M", true, 300f, 900f, 2500f, 90f),
        'n' to Phoneme("N", true, 300f, 900f, 2500f, 90f),
        'p' to Phoneme("P", false, 700f, 1200f, 2500f, 60f),
        'q' to Phoneme("K", false, 2000f, 3000f, 4000f, 60f),
        'r' to Phoneme("R", true, 400f, 1300f, 2500f, 100f),
        's' to Phoneme("S", false, 5000f, 6500f, 7500f, 70f),
        't' to Phoneme("T", false, 700f, 1200f, 2500f, 60f),
        'v' to Phoneme("V", true, 2500f, 3500f, 4500f, 80f),
        'w' to Phoneme("W", true, 400f, 900f, 2500f, 90f),
        'x' to Phoneme("K", false, 2000f, 3000f, 4000f, 60f),
        'y' to Phoneme("Y", true, 300f, 900f, 2500f, 80f),
        'z' to Phoneme("Z", true, 5000f, 6500f, 7500f, 70f),
    )

    fun toPhonemes(text: String): List<Phoneme> {
        val result = mutableListOf<Phoneme>()
        val lower = text.lowercase()
        for (ch in lower) {
            when {
                ch.isDigit() -> result.add(Phoneme("NUM", true, 300f, 900f, 2500f, 120f))
                ch == ' ' -> result.add(Phoneme("SP", false, 0f, 0f, 0f, 70f))
                ',', '.', '!', '?', ';', ':' -> result.add(Phoneme("PAUSE", false, 0f, 0f, 0f, 220f))
                else -> {
                    val p = VOWELS[ch] ?: CONSONANTS[ch] ?: Phoneme("XX", true, 500f, 1000f, 2500f, 80f)
                    result.add(p)
                }
            }
        }
        return result
    }
}
