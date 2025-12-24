package com.crypto.container.virtualization

import android.content.Context
import android.content.pm.ApplicationInfo
import com.crypto.container.security.Profile
import com.crypto.container.security.ProfileManager
import com.crypto.container.util.AppCloneManager

/**
 * Главная интеграция VirtualApp для приложения
 * Координирует всё между виртуализацией, контейнерами и управлением профилями
 */
class VirtualAppIntegration(private val context: Context) {

    private val profileManager = ProfileManager(context)
    private var packageManagerHook: PackageManagerHook? = null

    /**
     * Инициализирует VirtualApp интеграцию
     */
    fun initialize(): Boolean {
        return try {
            // Устанавливаем перехватчик PackageManager
            packageManagerHook = PackageManagerHook(
                context,
                context.packageManager,
                profileManager
            )
            packageManagerHook?.install()

            android.util.Log.d("VirtualAppIntegration", "VirtualApp integration initialized")
            true
        } catch (e: Exception) {
            android.util.Log.e("VirtualAppIntegration", "Initialization failed", e)
            false
        }
    }

    /**
     * Клонирует приложение в виртуальный контейнер
     */
    fun cloneApplication(originalPackageName: String, displayName: String): Profile? {
        return try {
            // Проверяем, установлено ли приложение
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(originalPackageName, 0)
            if (appInfo == null) {
                android.util.Log.e("VirtualAppIntegration", "Application not found: $originalPackageName")
                return null
            }

            // Создаем профиль для клона
            val cloneId = "clone_${originalPackageName}_${System.currentTimeMillis()}"
            val profile = Profile(
                name = cloneId,
                displayName = displayName,
                originalPackageName = originalPackageName,
                cloneId = cloneId
            )

            // Инициализируем виртуальный контейнер
            val container = VirtualAppManager.initializeClone(context, profile, originalPackageName)
            if (container == null) {
                android.util.Log.e("VirtualAppIntegration", "Failed to initialize virtual container")
                return null
            }

            // Добавляем профиль в менеджер
            profileManager.addProfile(profile)

            // Сохраняем информацию о клоне
            AppCloneManager.cloneAppData(context, profile, originalPackageName)

            android.util.Log.d("VirtualAppIntegration", "Application cloned: $displayName")
            profile
        } catch (e: Exception) {
            android.util.Log.e("VirtualAppIntegration", "Error cloning application", e)
            null
        }
    }

    /**
     * Запускает клонированное приложение
     */
    fun launchClone(cloneId: String): Boolean {
        return try {
            VirtualAppManager.launchVirtualApp(context, cloneId)
        } catch (e: Exception) {
            android.util.Log.e("VirtualAppIntegration", "Error launching clone", e)
            false
        }
    }

    /**
     * Удаляет клон приложения
     */
    fun deleteClone(profile: Profile): Boolean {
        return try {
            val cloneId = profile.cloneId ?: profile.name
            
            // Удаляем виртуальный контейнер
            VirtualAppManager.destroyContainer(cloneId)
            
            // Удаляем директорию клона
            AppCloneManager.deleteCloneData(context, profile)
            
            // Удаляем профиль из менеджера
            profileManager.removeProfile(profile.name)

            android.util.Log.d("VirtualAppIntegration", "Clone deleted: ${profile.displayName}")
            true
        } catch (e: Exception) {
            android.util.Log.e("VirtualAppIntegration", "Error deleting clone", e)
            false
        }
    }

    /**
     * Получает все клоны приложения
     */
    fun getClones(originalPackageName: String): List<Profile> {
        return profileManager.getClonesForApp(originalPackageName)
    }

    /**
     * Получает информацию о виртуальном контейнере
     */
    fun getContainerInfo(cloneId: String): Map<String, String>? {
        return try {
            val container = VirtualAppManager.getContainer(cloneId) ?: return null
            
            mapOf(
                "containerId" to (cloneId),
                "virtualPackage" to container.virtualPackageName,
                "dataDir" to container.virtualDataDir.absolutePath,
                "size" to "${container.getSize() / 1024 / 1024} MB",
                "exists" to "${container.exists()}"
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Получает все активные клоны
     */
    fun getAllClones(): List<Profile> {
        return profileManager.getProfiles().filter { it.isAppClone }
    }
}
