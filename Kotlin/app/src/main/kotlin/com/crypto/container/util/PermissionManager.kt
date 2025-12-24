package com.crypto.container.util

import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object PermissionManager {
    
    // Список всех необходимых разрешений
    val REQUIRED_PERMISSIONS = arrayOf(
        android.Manifest.permission.QUERY_ALL_PACKAGES,
        android.Manifest.permission.REQUEST_INSTALL_PACKAGES,
        android.Manifest.permission.SYSTEM_ALERT_WINDOW,
        android.Manifest.permission.WRITE_SETTINGS,
        android.Manifest.permission.READ_EXTERNAL_STORAGE
    )
    
    /**
     * Проверяет, есть ли все необходимые разрешения включая Device Admin
     * Accessibility Service - опциональное, не требуется для базового функционала
     */
    fun hasAllPermissions(context: Context): Boolean {
        val hasDeviceAdmin = com.crypto.container.util.WorkProfileManager.isDeviceAdminActive(context)
        return hasDeviceAdmin && REQUIRED_PERMISSIONS.all { permission ->
            when (permission) {
                android.Manifest.permission.SYSTEM_ALERT_WINDOW -> {
                    Settings.canDrawOverlays(context)
                }
                android.Manifest.permission.WRITE_SETTINGS -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        Settings.System.canWrite(context)
                    } else {
                        true
                    }
                }
                android.Manifest.permission.REQUEST_INSTALL_PACKAGES -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.packageManager.canRequestPackageInstalls()
                    } else {
                        true
                    }
                }
                android.Manifest.permission.READ_EXTERNAL_STORAGE -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        // Android 11+ использует scoped storage
                        true
                    } else {
                        ContextCompat.checkSelfPermission(context, permission) == 
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                    }
                }
                else -> {
                    ContextCompat.checkSelfPermission(context, permission) == 
                        android.content.pm.PackageManager.PERMISSION_GRANTED
                }
            }
        } && hasUsageStatsPermission(context)
        // hasAccessibilityPermission - опциональное, убрано из обязательных
    }
    
    /**
     * Проверяет разрешение на статистику использования
     */
    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }
    
    /**
     * Проверяет разрешение на Accessibility Service
     */
    fun hasAccessibilityPermission(context: Context): Boolean {
        val accessibilityEnabled = Settings.Secure.getInt(
            context.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED, 0
        ) == 1
        
        if (!accessibilityEnabled) return false
        
        val services = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        
        return services.contains(context.packageName)
    }
    
    /**
     * Запрашивает все необходимые разрешения
     */
    fun requestAllPermissions(activity: Activity, requestCode: Int) {
        val permissionsToRequest = mutableListOf<String>()
        
        REQUIRED_PERMISSIONS.forEach { permission ->
            when (permission) {
                android.Manifest.permission.SYSTEM_ALERT_WINDOW -> {
                    if (!Settings.canDrawOverlays(activity)) {
                        requestOverlayPermission(activity)
                    }
                }
                android.Manifest.permission.WRITE_SETTINGS -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && 
                        !Settings.System.canWrite(activity)) {
                        requestWriteSettingsPermission(activity)
                    }
                }
                android.Manifest.permission.REQUEST_INSTALL_PACKAGES -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && 
                        !activity.packageManager.canRequestPackageInstalls()) {
                        requestInstallPackagesPermission(activity)
                    }
                }
                else -> {
                    if (ContextCompat.checkSelfPermission(activity, permission) != 
                        android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        permissionsToRequest.add(permission)
                    }
                }
            }
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(activity, permissionsToRequest.toTypedArray(), requestCode)
        }
        
        if (!hasUsageStatsPermission(activity)) {
            requestUsageStatsPermission(activity)
        }
        
        // Запрашиваем Device Admin для Work Profile
        if (!com.crypto.container.util.WorkProfileManager.isDeviceAdminActive(activity)) {
            requestDeviceAdmin(activity)
        }
        
        // Accessibility Service - опциональное, не запрашиваем автоматически
        // if (!hasAccessibilityPermission(activity)) {
        //     requestAccessibilityPermission(activity)
        // }
    }
    
    private fun requestDeviceAdmin(activity: Activity) {
        com.crypto.container.util.WorkProfileManager.requestDeviceAdmin(activity)
    }
    
    private fun requestOverlayPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${activity.packageName}")
            )
            activity.startActivity(intent)
        }
    }
    
    private fun requestWriteSettingsPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${activity.packageName}")
            }
            activity.startActivity(intent)
        }
    }
    
    private fun requestInstallPackagesPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${activity.packageName}")
            }
            activity.startActivity(intent)
        }
    }
    
    private fun requestUsageStatsPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        activity.startActivity(intent)
    }
    
    private fun requestAccessibilityPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        activity.startActivity(intent)
    }
    
    /**
     * Получает список отсутствующих разрешений
     */
    fun getMissingPermissions(context: Context): List<String> {
        val missing = mutableListOf<String>()
        
        if (!Settings.canDrawOverlays(context)) {
            missing.add("SYSTEM_ALERT_WINDOW")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(context)) {
            missing.add("WRITE_SETTINGS")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && 
            !context.packageManager.canRequestPackageInstalls()) {
            missing.add("REQUEST_INSTALL_PACKAGES")
        }
        if (!hasUsageStatsPermission(context)) {
            missing.add("PACKAGE_USAGE_STATS")
        }
        if (!com.crypto.container.util.WorkProfileManager.isDeviceAdminActive(context)) {
            missing.add("DEVICE_ADMIN")
        }
        // Accessibility Service - опциональное, не добавляем в список обязательных
        // if (!hasAccessibilityPermission(context)) {
        //     missing.add("ACCESSIBILITY_SERVICE")
        // }
        
        REQUIRED_PERMISSIONS.forEach { permission ->
            if (ContextCompat.checkSelfPermission(context, permission) != 
                android.content.pm.PackageManager.PERMISSION_GRANTED) {
                missing.add(permission)
            }
        }
        
        return missing
    }
}

