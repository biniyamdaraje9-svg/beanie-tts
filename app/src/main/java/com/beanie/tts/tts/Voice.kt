package com.beanie.tts.tts

import java.util.Locale

/**
 * A single voice: language, gender, and its bundled or future model package.
 */
data class Voice(
    val id: String,
    val name: String,
    val locale: Locale,
    val language: String, // "en" | "am" | "or"
    val gender: String,   // "male" | "female"
    val modelFile: String, // asset-relative model path or package filename
    val downloadUrl: String? = null,
    val license: String? = null,
    var available: Boolean = false,
    var defaultForLanguage: Boolean = false
) {
    fun languageTag(): String = locale.toLanguageTag()
}
