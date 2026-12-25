package com.beanie.tts.tts

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import java.util.Locale

class BeanieTtsService : Service() {
    private val engine = BeanieEngine()

    override fun onCreate() {
        super.onCreate()
        Log.d("BeanieTtsService", "onCreate")
        engine.init(this)
    }

    override fun onBind(intent: Intent): IBinder? {
        Log.d("BeanieTtsService", "onBind")
        return null
    }

    override fun onUnbind(intent: Intent): Boolean {
        Log.d("BeanieTtsService", "onUnbind")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("BeanieTtsService", "onDestroy")
        engine.shutdown()
    }
}
