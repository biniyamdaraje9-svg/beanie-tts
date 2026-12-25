package com.beanie.tts.tts

import java.util.Locale

/**
 * A single voice: language + gender + model file.
 */
data class Voice(
    val id: String,
    val name: String,
    val locale: Locale,
    val language: String, // "en" | "am" | "or"
    val gender: String,   // "male" | "female"
    val modelFile: String, // filename inside files/voices/
    val downloadUrl: String? = null,
    val license: String? = null,
    var available: Boolean = false,
    var defaultForLanguage: Boolean = false
) {
    fun languageTag(): String = locale.toLanguageTag()
}
