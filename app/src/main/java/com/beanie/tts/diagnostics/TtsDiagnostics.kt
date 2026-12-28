package com.beanie.tts.diagnostics

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TtsDiagnostics {
    private const val TAG = "BeanieTTS"
    private const val MAX_ENTRIES = 150
    private val mainHandler = Handler(Looper.getMainLooper())
    private val mutableEntries = MutableStateFlow<List<String>>(emptyList())

    val entries = mutableEntries.asStateFlow()

    fun info(message: String) {
        Log.d(TAG, message)
        append(message)
    }

    fun warning(context: Context?, message: String) {
        Log.w(TAG, message)
        append("WARNING: $message")
        if (context != null) {
            mainHandler.post {
                Toast.makeText(context.applicationContext, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    fun error(context: Context?, message: String, cause: Throwable? = null) {
        val detail = cause?.let { "${it.javaClass.simpleName}: ${it.message}" }
        val entry = if (detail.isNullOrBlank()) "ERROR: $message" else "ERROR: $message — $detail"
        if (cause == null) {
            Log.e(TAG, message)
        } else {
            Log.e(TAG, message, cause)
        }
        append(entry)
        if (context != null) {
            mainHandler.post {
                Toast.makeText(context.applicationContext, entry, Toast.LENGTH_LONG).show()
            }
        }
    }

    fun clear() {
        mutableEntries.value = emptyList()
        info("Debug log cleared")
    }

    private fun append(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        mutableEntries.update { previous ->
            (previous + "$timestamp  $message").takeLast(MAX_ENTRIES)
        }
    }
}
