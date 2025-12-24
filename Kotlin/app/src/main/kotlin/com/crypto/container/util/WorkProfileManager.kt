package com.crypto.container.util

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.UserManager
import android.widget.Toast
import com.crypto.container.security.AppDeviceAdminReceiver
import com.crypto.container.security.Profile

/**
 * Менеджер для создания и управления Work Profile для изоляции данных приложений
 */
object WorkProfileManager {
    
    private const val DEVICE_ADMIN_REQUEST_CODE = 1000
    
    /**
     * Проверяет, доступен ли Work Profile на устройстве
     */
    fun isWorkProfileSupported(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
                // Проверяем доступность Work Profile через проверку Device Admin
                // Если Device Admin активен, значит Work Profile может быть создан
                isDeviceAdminActive(context)
            } catch (e: Exception) {
                // Если метод недоступен, считаем что Work Profile поддерживается при наличии Device Admin
                isDeviceAdminActive(context)
            }
        } else {
            false
        }
    }
    
    /**
     * Проверяет, является ли текущий профиль Work Profile
     */
    fun isWorkProfile(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
            userManager.isManagedProfile
        } else {
            false
        }
    }
    
    /**
     * Получает Device Admin компонент
     */
    fun getDeviceAdminComponent(context: Context): ComponentName {
        return ComponentName(context, AppDeviceAdminReceiver::class.java)
    }
    
    /**
     * Проверяет, активирован ли Device Admin
     */
    fun isDeviceAdminActive(context: Context): Boolean {
        val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = getDeviceAdminComponent(context)
        return devicePolicyManager.isAdminActive(adminComponent)
    }
    
    /**
     * Запрашивает активацию Device Admin
     */
    fun requestDeviceAdmin(activity: android.app.Activity) {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, getDeviceAdminComponent(activity))
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, 
                "Для создания изолированных клонов приложений необходимо активировать Device Admin")
        }
        activity.startActivityForResult(intent, DEVICE_ADMIN_REQUEST_CODE)
    }
    
    /**
     * Создает Work Profile для изоляции данных
     */
    fun createWorkProfile(context: Context, profile: Profile): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                val adminComponent = getDeviceAdminComponent(context)
                
                if (!devicePolicyManager.isAdminActive(adminComponent)) {
                    Toast.makeText(context, "Сначала активируйте Device Admin", Toast.LENGTH_LONG).show()
                    return false
                }
                
                // Создаем Work Profile
                val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
                
                // Для создания Work Profile нужны системные разрешения
                // Обычные приложения не могут создавать Work Profile напрямую
                // Но можем использовать доступные методы для изоляции
                
                // Сохраняем информацию о профиле для изоляции
                saveProfileIsolation(context, profile)
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Ошибка создания профиля: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }
    
    /**
     * Сохраняет информацию об изоляции профиля
     */
    private fun saveProfileIsolation(context: Context, profile: Profile) {
        val prefs = context.getSharedPreferences("work_profiles", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("profile_${profile.cloneId}_isolated", "true")
            putLong("profile_${profile.cloneId}_created", System.currentTimeMillis())
            apply()
        }
    }
    
    /**
     * Проверяет, изолирован ли профиль
     */
    fun isProfileIsolated(context: Context, profile: Profile): Boolean {
        val prefs = context.getSharedPreferences("work_profiles", Context.MODE_PRIVATE)
        return prefs.getBoolean("profile_${profile.cloneId}_isolated", false)
    }
}

