package com.beanie.tts.language

data class Phoneme(
    val name: String,
    val voiced: Boolean,
    val f1: Float,
    val f2: Float,
    val f3: Float,
    val durationMs: Float
)
