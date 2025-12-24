package com.crypto.container.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class PinVault(ctx: Context, private val profileName: String = "default") {
    
    private val masterKey = MasterKey.Builder(ctx)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        ctx, 
        "pin_store_$profileName", 
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun isInitialized(): Boolean = 
        prefs.contains("pin_hash") && prefs.contains("salt")

    fun setPin(hash: String, saltB64: String) {
        prefs.edit()
            .putString("pin_hash", hash)
            .putString("salt", saltB64)
            .apply()
    }

    fun pinHash(): String? = prefs.getString("pin_hash", null)
    
    fun salt(): String? = prefs.getString("salt", null)

    fun setDbKey(b64: String) {
        prefs.edit().putString("db_key", b64).apply()
    }

    fun dbKey(): String? = prefs.getString("db_key", null)

    fun setFlagSecure(enabled: Boolean) {
        prefs.edit().putBoolean("flag_secure", enabled).apply()
    }

    fun flagSecure(): Boolean = prefs.getBoolean("flag_secure", true)

    fun setAutoLock(enabled: Boolean) {
        prefs.edit().putBoolean("auto_lock", enabled).apply()
    }

    fun autoLock(): Boolean = prefs.getBoolean("auto_lock", true)

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    fun biometricEnabled(): Boolean = prefs.getBoolean("biometric_enabled", false)
}