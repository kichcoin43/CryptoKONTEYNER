package com.crypto.container.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import com.crypto.container.security.Profile

/**
 * Утилита для запуска клонированных приложений с изоляцией данных
 */
object AppLauncher {
    
    /**
     * Запускает клонированное приложение с попыткой изоляции данных
     */
    fun launchClonedApp(context: Context, profile: Profile): Boolean {
        val packageName = profile.originalPackageName ?: return false
        
        return try {
            val pm = context.packageManager
            val launchIntent = pm.getLaunchIntentForPackage(packageName)
            
            if (launchIntent == null) {
                Toast.makeText(context, "Не удалось найти приложение", Toast.LENGTH_SHORT).show()
                return false
            }
            
            // Добавляем флаги для нового процесса
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            
            // Устанавливаем переменные окружения для идентификации клона
            val cloneDataDir = AppCloneManager.getCloneDataDirectory(context, profile)
            
            // Сохраняем информацию о текущем клоне в SharedPreferences
            saveCloneContext(context, profile, cloneDataDir)
            
            // Запускаем приложение
            context.startActivity(launchIntent)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Ошибка запуска: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }
    
    /**
     * Сохраняет контекст клона для последующего использования
     */
    private fun saveCloneContext(context: Context, profile: Profile, cloneDataDir: java.io.File) {
        val prefs = context.getSharedPreferences("clone_contexts", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("current_clone_id", profile.cloneId)
            putString("current_clone_package", profile.originalPackageName)
            putString("current_clone_data_dir", cloneDataDir.absolutePath)
            putLong("current_clone_timestamp", System.currentTimeMillis())
            apply()
        }
    }
    
    /**
     * Получает информацию о текущем активном клоне
     */
    fun getCurrentCloneContext(context: Context): CloneContext? {
        val prefs = context.getSharedPreferences("clone_contexts", Context.MODE_PRIVATE)
        val cloneId = prefs.getString("current_clone_id", null) ?: return null
        val packageName = prefs.getString("current_clone_package", null) ?: return null
        val dataDir = prefs.getString("current_clone_data_dir", null) ?: return null
        
        return CloneContext(cloneId, packageName, dataDir)
    }
    
    data class CloneContext(
        val cloneId: String,
        val packageName: String,
        val dataDir: String
    )
}

