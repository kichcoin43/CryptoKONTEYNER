package com.crypto.container.files

import android.content.Context
import com.crypto.container.db.AppDatabase
import com.crypto.container.security.Crypto
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object ContainerBackup {

    fun exportAll(ctx: Context, password: String): ByteArray {
        val dbFile = ctx.getDatabasePath("secure.db")
        val vaultDir = File(ctx.filesDir, "vault")

        val zipBytes = buildZip(dbFile, vaultDir)
        val key = Crypto.sha256(password.toByteArray())
        return Crypto.encryptAesGcm(zipBytes, key)
    }

    fun importAll(ctx: Context, encBytes: ByteArray, password: String): Boolean {
        return try {
            val key = Crypto.sha256(password.toByteArray())
            val zip = Crypto.decryptAesGcm(encBytes, key)

            val tmpZip = File(ctx.cacheDir, "import_${System.currentTimeMillis()}.zip")
            tmpZip.writeBytes(zip)

            ZipInputStream(tmpZip.inputStream()).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                
                while (entry != null) {
                    val outFile = when {
                        entry.name.startsWith("db/") -> {
                            File(ctx.getDatabasePath("secure.db").parentFile, 
                                entry.name.removePrefix("db/"))
                        }
                        else -> {
                            File(File(ctx.filesDir, "vault"), 
                                entry.name.removePrefix("vault/"))
                        }
                    }
                    
                    if (!entry.isDirectory) {
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().use { out ->
                            zis.copyTo(out)
                        }
                    }
                    
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            
            tmpZip.delete()
            AppDatabase.clear()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun buildZip(dbFile: File, vaultDir: File): ByteArray {
        val baos = ByteArrayOutputStream()
        
        ZipOutputStream(baos).use { zos ->
            // Экспорт базы данных
            if (dbFile.exists()) {
                zos.putNextEntry(ZipEntry("db/${dbFile.name}"))
                dbFile.inputStream().use { it.copyTo(zos) }
                zos.closeEntry()
            }
            
            // Экспорт файлов vault
            if (vaultDir.exists()) {
                vaultDir.walkTopDown().forEach { f ->
                    if (f.isFile) {
                        val rel = f.relativeTo(vaultDir).path
                        zos.putNextEntry(ZipEntry("vault/$rel"))
                        f.inputStream().use { it.copyTo(zos) }
                        zos.closeEntry()
                    }
                }
            }
        }
        
        return baos.toByteArray()
    }
}