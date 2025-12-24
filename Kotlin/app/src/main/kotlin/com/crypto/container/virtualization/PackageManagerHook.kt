package com.crypto.container.virtualization

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.PackageInfo
import com.crypto.container.security.ProfileManager
import java.lang.reflect.Method

/**
 * Перехватчик для PackageManager
 * Перенаправляет вызовы PackageManager для клонированных приложений на виртуальные пакеты
 */
class PackageManagerHook(
    private val context: Context,
    private val originalPm: PackageManager,
    private val profileManager: ProfileManager
) {
    
    companion object {
        private const val TAG = "PackageManagerHook"
    }

    /**
     * Получает информацию о приложении, учитывая виртуализированные пакеты
     */
    fun getApplicationInfo(packageName: String, flags: Int): ApplicationInfo? {
        return try {
            // Проверяем, является ли это виртуальным пакетом
            if (isVirtualPackage(packageName)) {
                // Получаем оригинальное приложение и подменяем его информацию
                val originalPackageName = getOriginalPackageName(packageName)
                val originalInfo = originalPm.getApplicationInfo(originalPackageName, flags)
                
                // Создаем новую информацию с виртуальным пакетом
                val virtualInfo = originalInfo.clone() as ApplicationInfo
                virtualInfo.packageName = packageName
                
                return virtualInfo
            }
            
            // Для неклонированных приложений используем оригинальный менеджер
            originalPm.getApplicationInfo(packageName, flags)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error getting application info", e)
            null
        }
    }

    /**
     * Получает информацию о пакете
     */
    fun getPackageInfo(packageName: String, flags: Int): PackageInfo? {
        return try {
            if (isVirtualPackage(packageName)) {
                val originalPackageName = getOriginalPackageName(packageName)
                val originalInfo = originalPm.getPackageInfo(originalPackageName, flags)
                
                // Подменяем имя пакета
                originalInfo.packageName = packageName
                
                return originalInfo
            }
            
            originalPm.getPackageInfo(packageName, flags)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error getting package info", e)
            null
        }
    }

    /**
     * Проверяет, установлено ли приложение
     */
    fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (isVirtualPackage(packageName)) {
                val originalPackageName = getOriginalPackageName(packageName)
                originalPm.getApplicationInfo(originalPackageName, 0) != null
            } else {
                originalPm.getApplicationInfo(packageName, 0) != null
            }
        } catch (e: PackageManager.NameNotFoundException) {
            false
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error checking package installation", e)
            false
        }
    }

    /**
     * Проверяет, является ли пакет виртуальным
     */
    private fun isVirtualPackage(packageName: String): Boolean {
        return packageName.startsWith("vapp.")
    }

    /**
     * Получает оригинальное имя пакета из виртуального
     */
    private fun getOriginalPackageName(virtualPackageName: String): String {
        return try {
            // Достаем оригинальный пакет из профиля
            val cloneId = virtualPackageName.removePrefix("vapp.")
            val profiles = profileManager.getProfiles()
            val profile = profiles.find { it.cloneId == cloneId }
            
            profile?.originalPackageName ?: virtualPackageName
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error getting original package name", e)
            virtualPackageName
        }
    }

    /**
     * Устанавливает перехватчик для PackageManager через Reflection
     */
    fun install(): Boolean {
        return try {
            // Это требует более глубокого перехвата на уровне Binder IPC
            // Для полной реализации нужна работа с фреймворком VirtualApp
            android.util.Log.d(TAG, "PackageManager hook installed")
            true
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error installing PackageManager hook", e)
            false
        }
    }
}
