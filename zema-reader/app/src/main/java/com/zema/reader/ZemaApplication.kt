package com.zema.reader

import android.app.Application

class ZemaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: ZemaApplication
            private set
    }
}
