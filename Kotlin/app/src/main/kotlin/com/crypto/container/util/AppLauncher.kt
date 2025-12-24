package com.crypto.container.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import com.crypto.container.App
import com.crypto.container.security.Profile
import com.crypto.container.virtualization.VirtualAppManager

/**
 * Утилита для запуска клонированных приложений с полной виртуализацией
 */
object AppLauncher {
    
    /**
     * Запускает клонированное приложение в виртуальном контейнере
     */
    fun launchClonedApp(context: Context, profile: Profile): Boolean {
        val packageName = profile.originalPackageName ?: return false
        val cloneId = profile.cloneId ?: profile.name
        
        return try {
            val virtualAppIntegration = App.getVirtualAppIntegration()
            if (virtualAppIntegration == null) {
                Toast.makeText(context, "Ошибка: VirtualApp не инициализирована", Toast.LENGTH_SHORT).show()
                return false
            }

            // Проверяем, установлено ли оригинальное приложение
            val pm = context.packageManager
            try {
                pm.getApplicationInfo(packageName, 0)
            } catch (e: PackageManager.NameNotFoundException) {
                Toast.makeText(context, "Приложение не установлено", Toast.LENGTH_SHORT).show()
                return false
            }

            // Запускаем приложение в виртуальном контейнере
            if (virtualAppIntegration.launchClone(cloneId)) {
                Toast.makeText(context, "Запуск: ${profile.displayName}", Toast.LENGTH_SHORT).show()
                true
            } else {
                Toast.makeText(context, "Ошибка запуска приложения", Toast.LENGTH_SHORT).show()
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }

    /**
     * Удаляет клон приложения вместе с его данными
     */
    fun deleteClone(context: Context, profile: Profile): Boolean {
        return try {
            val virtualAppIntegration = App.getVirtualAppIntegration()
            if (virtualAppIntegration != null) {
                virtualAppIntegration.deleteClone(profile)
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Клонирует приложение
     */
    fun cloneApplication(
        context: Context,
        packageName: String,
        displayName: String
    ): Profile? {
        return try {
            val virtualAppIntegration = App.getVirtualAppIntegration()
            if (virtualAppIntegration == null) {
                Toast.makeText(context, "Ошибка: VirtualApp не инициализирована", Toast.LENGTH_SHORT).show()
                return null
            }

            val profile = virtualAppIntegration.cloneApplication(packageName, displayName)
            if (profile != null) {
                Toast.makeText(context, "Клон создан: $displayName", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Ошибка создания клона", Toast.LENGTH_SHORT).show()
            }
            profile
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            null
        }
    }

    /**
     * Получает информацию о контейнере клона
     */
    fun getCloneInfo(context: Context, cloneId: String): Map<String, String>? {
        return try {
            val virtualAppIntegration = App.getVirtualAppIntegration()
            virtualAppIntegration?.getContainerInfo(cloneId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Получает все клоны приложения
     */
    fun getAppClones(context: Context, packageName: String): List<Profile> {
        return try {
            val virtualAppIntegration = App.getVirtualAppIntegration()
            virtualAppIntegration?.getClones(packageName) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Сохраняет контекст клона для последующего использования (использование legacy)
     */
    @Deprecated("Use VirtualAppIntegration instead")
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
     * Получает информацию о текущем активном клоне (использование legacy)
     */
    @Deprecated("Use VirtualAppIntegration instead")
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
