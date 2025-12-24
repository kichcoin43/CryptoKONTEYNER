package com.crypto.container.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class Profile(
    val name: String, 
    val displayName: String,
    val originalPackageName: String? = null, // Для клонированных приложений
    val cloneId: String? = null // Уникальный ID клона
) {
    val isAppClone: Boolean get() = originalPackageName != null
    val uniqueId: String get() = cloneId ?: name
}

class ProfileManager(ctx: Context) {

    private val masterKey = MasterKey.Builder(ctx)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        ctx,
        "profiles",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val gson = Gson()

    fun getProfiles(): List<Profile> {
        val json = prefs.getString("profiles", "[]")
        val type = object : TypeToken<List<Profile>>() {}.type
        return gson.fromJson(json, type)
    }
    
    fun getClonesForApp(packageName: String): List<Profile> {
        return getProfiles().filter { it.originalPackageName == packageName }
    }
    
    fun getNextCloneNumber(packageName: String): Int {
        val clones = getClonesForApp(packageName)
        return clones.size + 1
    }

    fun addProfile(profile: Profile) {
        val profiles = getProfiles().toMutableList()
        profiles.add(profile)
        saveProfiles(profiles)
    }

    fun removeProfile(name: String) {
        val profiles = getProfiles().filter { it.name != name }
        saveProfiles(profiles)
    }

    private fun saveProfiles(profiles: List<Profile>) {
        val json = gson.toJson(profiles)
        prefs.edit().putString("profiles", json).apply()
    }

    fun hasProfiles(): Boolean = getProfiles().isNotEmpty()

    fun setCurrentProfile(profile: Profile) {
        val json = gson.toJson(profile)
        prefs.edit().putString("currentProfile", json).apply()
    }

    fun getCurrentProfile(): Profile? {
        val json = prefs.getString("currentProfile", null)
        return if (json != null) gson.fromJson(json, Profile::class.java) else null
    }
}