package com.crypto.container.util

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.widget.Toast
import com.crypto.container.security.Profile
import com.crypto.container.virtualization.VirtualAppManager
import java.io.File

/**
 * Менеджер для управления клонированными приложениями и их данными
 * Работает в паре с VirtualAppManager для полной виртуализации
 */
object AppCloneManager {
    
    /**
     * Получает изолированную директорию для данных клона приложения
     */
    fun getCloneDataDirectory(context: Context, profile: Profile): File {
        val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
        if (container != null) {
            return container.containerDataDir
        }
        
        // Fallback для старой системы
        val baseDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.getExternalFilesDir(null)?.parentFile
        } else {
            @Suppress("DEPRECATION")
            Environment.getExternalStorageDirectory()
        }
        
        val cloneDir = File(baseDir, "Android/data/clones/${profile.cloneId ?: profile.name}")
        if (!cloneDir.exists()) {
            cloneDir.mkdirs()
        }
        return cloneDir
    }
    
    /**
     * Получает изолированную директорию для базы данных клона
     */
    fun getCloneDatabaseDirectory(context: Context, profile: Profile): File {
        val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
        if (container != null) {
            return container.virtualDatabaseDir
        }
        
        val cloneDir = getCloneDataDirectory(context, profile)
        val dbDir = File(cloneDir, "databases")
        if (!dbDir.exists()) {
            dbDir.mkdirs()
        }
        return dbDir
    }
    
    /**
     * Получает изолированную директорию для SharedPreferences клона
     */
    fun getCloneSharedPrefsDirectory(context: Context, profile: Profile): File {
        val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
        if (container != null) {
            return container.virtualSharedPrefsDir
        }
        
        val cloneDir = getCloneDataDirectory(context, profile)
        val prefsDir = File(cloneDir, "shared_prefs")
        if (!prefsDir.exists()) {
            prefsDir.mkdirs()
        }
        return prefsDir
    }
    
    /**
     * Получает изолированную директорию для кэша клона
     */
    fun getCloneCacheDirectory(context: Context, profile: Profile): File {
        val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
        if (container != null) {
            return container.virtualCacheDir
        }
        
        val cloneDir = getCloneDataDirectory(context, profile)
        val cacheDir = File(cloneDir, "cache")
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        return cacheDir
    }
    
    /**
     * Копирует данные приложения в изолированную директорию клона
     */
    fun cloneAppData(
        context: Context,
        profile: Profile,
        originalPackageName: String
    ): Boolean {
        return try {
            val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
            if (container == null) {
                return false
            }

            // Виртуальный контейнер уже инициализирован при создании
            // Здесь мы просто убеждаемся, что структура создана
            getCloneDatabaseDirectory(context, profile)
            getCloneSharedPrefsDirectory(context, profile)
            getCloneCacheDirectory(context, profile)
            
            // Сохраняем информацию о клоне
            val cloneInfo = File(container.containerDataDir, "clone_info.txt")
            cloneInfo.writeText(
                """
                Clone ID: ${profile.cloneId}
                Original Package: $originalPackageName
                Virtual Package: ${container.virtualPackageName}
                Created: ${System.currentTimeMillis()}
                Profile Name: ${profile.name}
                Display Name: ${profile.displayName}
                Data Dir: ${container.containerDataDir.absolutePath}
                """.trimIndent()
            )
            
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Удаляет данные клона
     */
    fun deleteCloneData(context: Context, profile: Profile): Boolean {
        return try {
            val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
            if (container != null) {
                return container.destroy()
            }
            
            // Fallback для старой системы
            val cloneDir = getCloneDataDirectory(context, profile)
            if (cloneDir.exists()) {
                deleteRecursive(cloneDir)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Получает размер данных клона
     */
    fun getCloneDataSize(context: Context, profile: Profile): Long {
        val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
        if (container != null) {
            return container.getSize()
        }
        
        val cloneDir = getCloneDataDirectory(context, profile)
        return if (cloneDir.exists()) {
            getDirectorySize(cloneDir)
        } else {
            0L
        }
    }
    
    /**
     * Проверяет, существует ли клон приложения
     */
    fun cloneExists(context: Context, profile: Profile): Boolean {
        val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
        if (container != null) {
            return container.exists()
        }
        
        val cloneDir = getCloneDataDirectory(context, profile)
        return cloneDir.exists() && cloneDir.isDirectory
    }
    
    /**
     * Получает информацию о клоне
     */
    fun getCloneInfo(context: Context, profile: Profile): Map<String, String>? {
        return try {
            val container = VirtualAppManager.getContainer(profile.cloneId ?: profile.name)
            if (container != null) {
                mapOf(
                    "containerId" to (profile.cloneId ?: profile.name),
                    "virtualPackage" to container.virtualPackageName,
                    "originalPackage" to (profile.originalPackageName ?: "unknown"),
                    "dataDir" to container.containerDataDir.absolutePath,
                    "size" to formatSize(container.getSize()),
                    "exists" to "${container.exists()}"
                )
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun deleteRecursive(fileOrDirectory: File) {
        if (fileOrDirectory.isDirectory) {
            fileOrDirectory.listFiles()?.forEach { child ->
                deleteRecursive(child)
            }
        }
        fileOrDirectory.delete()
    }
    
    private fun getDirectorySize(directory: File): Long {
        var size = 0L
        if (directory.exists() && directory.isDirectory) {
            directory.listFiles()?.forEach { file ->
                size += if (file.isDirectory) {
                    getDirectorySize(file)
                } else {
                    file.length()
                }
            }
        }
        return size
    }
    
    /**
     * Форматирует размер в читаемый вид
     */
    fun formatSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        
        return when {
            gb >= 1 -> String.format("%.2f GB", gb)
            mb >= 1 -> String.format("%.2f MB", mb)
            kb >= 1 -> String.format("%.2f KB", kb)
            else -> "$bytes B"
        }
    }
}
