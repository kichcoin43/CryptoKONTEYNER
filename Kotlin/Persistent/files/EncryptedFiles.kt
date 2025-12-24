package com.crypto.container.files

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import java.io.File

class EncryptedFiles(private val ctx: Context) {
    
    private val dir = File(ctx.filesDir, "vault").apply { mkdirs() }
    
    private val masterKey = MasterKey.Builder(ctx)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    fun save(path: String, bytes: ByteArray) {
        val file = File(dir, sanitizePath(path))
        file.parentFile?.mkdirs()
        
        val ef = EncryptedFile.Builder(
            ctx,
            file,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()
        
        ef.openFileOutput().use { it.write(bytes) }
    }

    fun read(path: String): ByteArray {
        val file = File(dir, sanitizePath(path))
        if (!file.exists()) return ByteArray(0)
        
        val ef = EncryptedFile.Builder(
            ctx,
            file,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()
        
        return ef.openFileInput().use { it.readBytes() }
    }

    fun list(folder: String = ""): List<String> {
        val base = if (folder.isEmpty()) dir else File(dir, sanitizePath(folder))
        if (!base.exists()) return emptyList()
        
        return (base.listFiles() ?: emptyArray()).map {
            if (it.isDirectory) "${it.name}/" else it.name
        }.sorted()
    }

    fun delete(path: String): Boolean {
        val file = File(dir, sanitizePath(path))
        return file.deleteRecursively()
    }

    fun createFolder(name: String): Boolean {
        val f = File(dir, sanitizePath(name))
        return if (!f.exists()) f.mkdirs() else true
    }

    private fun sanitizePath(path: String): String =
        path.split('/').joinToString("/") { 
            it.replace(Regex("[^A-Za-z0-9._-]"), "_") 
        }
}