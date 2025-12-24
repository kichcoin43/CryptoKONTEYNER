package com.crypto.container

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.crypto.container.db.AppDatabase
import com.crypto.container.security.PinVault

class App : Application() {
    companion object {
        var blockScreenshots: Boolean = true
        var autoLock: Boolean = true
    }

    private var activityCount = 0

    override fun onCreate() {
        super.onCreate()
        // Инициализация SQLCipher - загрузка нативной библиотеки
        System.loadLibrary("sqlcipher")
        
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
