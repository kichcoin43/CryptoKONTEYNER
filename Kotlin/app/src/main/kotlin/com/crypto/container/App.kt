package com.crypto.container

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.crypto.container.db.AppDatabase
import com.crypto.container.security.PinVault
import com.crypto.container.virtualization.VirtualAppIntegration

class App : Application() {
    companion object {
        var blockScreenshots: Boolean = true
        var autoLock: Boolean = true
        
        // VirtualApp интеграция
        private var virtualAppIntegration: VirtualAppIntegration? = null
        
        fun getVirtualAppIntegration(): VirtualAppIntegration? = virtualAppIntegration
    }

    private var activityCount = 0

    override fun onCreate() {
        super.onCreate()
        
        // Инициализация SQLCipher - загрузка нативной библиотеки
        try {
            System.loadLibrary("sqlcipher")
        } catch (e: Exception) {
            android.util.Log.w("App", "SQLCipher library not found, database encryption may be unavailable")
        }
        
        // Инициализируем VirtualApp интеграцию для поддержки клонирования приложений
        virtualAppIntegration = VirtualAppIntegration(this)
        if (!virtualAppIntegration!!.initialize()) {
            android.util.Log.e("App", "Failed to initialize VirtualApp integration")
        }
        
        // Отслеживание жизненного цикла активностей
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {
                activityCount++
            }
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {
                activityCount--
                // Если все активности остановлены и автоблокировка включена, очищаем БД
                if (activityCount == 0 && PinVault(activity).autoLock()) {
                    AppDatabase.clear()
                }
            }
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
