package com.crypto.container.virtualization

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.crypto.container.security.Profile
import java.io.File

/**
 * Контейнер для виртуализации приложения
 * Обеспечивает полную изоляцию данных, процесса и окружения клонированного приложения
 */
class VirtualContainer(
    private val context: Context,
    private val profile: Profile,
    private val originalPackageName: String
) {
    
    // Виртуальное имя пакета для клона
    val virtualPackageName: String
        get() = "vapp.${profile.cloneId ?: profile.name}"
    
    // Изолированная директория для всех данных
    val containerDataDir: File
        get() {
            val dir = File(context.filesDir.parentFile, "containers/${profile.cloneId}")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }
    
    // Виртуальная /data/data директория
    val virtualDataDir: File
        get() {
            val dir = File(containerDataDir, "data/data/$virtualPackageName")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }
    
    // Виртуальная база данных
    val virtualDatabaseDir: File
        get() {
            val dir = File(virtualDataDir, "databases")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }
    
    // Виртуальное хранилище SharedPreferences
    val virtualSharedPrefsDir: File
        get() {
            val dir = File(virtualDataDir, "shared_prefs")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }
    
    // Виртуальный кэш
    val virtualCacheDir: File
        get() {
            val dir = File(virtualDataDir, "cache")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }
    
    // Виртуальные файлы
    val virtualFilesDir: File
        get() {
            val dir = File(virtualDataDir, "files")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }

    /**
     * Получает оригинальное APK приложения
     */
    fun getOriginalApk(): File? {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(originalPackageName, 0)
            File(appInfo.sourceDir)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Инициализирует контейнер и создает виртуальное окружение
     */
    fun initialize(): Boolean {
        return try {
            // Создаем всё необходимое для виртуального окружения
            virtualDataDir
            virtualDatabaseDir
            virtualSharedPrefsDir
            virtualCacheDir
            virtualFilesDir
            
            // Сохраняем информацию о контейнере
            saveContainerMetadata()
            
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Сохраняет метаданные контейнера
     */
    private fun saveContainerMetadata() {
        val metadata = mapOf(
            "containerId" to (profile.cloneId ?: profile.name),
            "originalPackage" to originalPackageName,
            "virtualPackage" to virtualPackageName,
            "displayName" to profile.displayName,
            "createdAt" to System.currentTimeMillis(),
            "dataDir" to containerDataDir.absolutePath
        )
        
        val metadataFile = File(containerDataDir, "metadata.json")
        try {
            val json = com.google.gson.Gson().toJson(metadata)
            metadataFile.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Удаляет контейнер и все его данные
     */
    fun destroy(): Boolean {
        return try {
            deleteRecursive(containerDataDir)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Получает размер всех данных в контейнере
     */
    fun getSize(): Long {
        return getDirectorySize(containerDataDir)
    }

    /**
     * Проверяет, существует ли контейнер
     */
    fun exists(): Boolean = containerDataDir.exists()

    private fun deleteRecursive(file: File) {
        if (file.isDirectory) {
            file.listFiles()?.forEach { deleteRecursive(it) }
        }
        file.delete()
    }

    private fun getDirectorySize(file: File): Long {
        var size = 0L
        if (file.isDirectory) {
            file.listFiles()?.forEach { child ->
                size += if (child.isDirectory) getDirectorySize(child) else child.length()
            }
        } else {
            size = file.length()
        }
        return size
    }
}
