package com.zema.reader.screenoff

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter

/**
 * ScreenStateReceiver handles screen on/off events.
 * CRITICAL: When screen turns off, all speech must stop immediately.
 */
class ScreenStateReceiver(
    private val context: Context,
    private val onScreenStateChange: (Boolean) -> Unit
) {
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> onScreenStateChange(false)
                Intent.ACTION_SCREEN_ON -> { /* wait for USER_PRESENT */ }
                Intent.ACTION_USER_PRESENT -> onScreenStateChange(true)
            }
        }
    }

    fun register() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        context.registerReceiver(receiver, filter)
    }

    fun unregister() {
        try {
            context.unregisterReceiver(receiver)
        } catch (e: Exception) {
            // Already unregistered
        }
    }
}
