package com.crypto.container

import android.app.Application

class App : Application() {
    
    companion object {
        var blockScreenshots: Boolean = true
        var autoLock: Boolean = true
    }

    override fun onCreate() {
        super.onCreate()
        // Инициализация SQLCipher
        System.loadLibrary("sqlcipher")
    }
}