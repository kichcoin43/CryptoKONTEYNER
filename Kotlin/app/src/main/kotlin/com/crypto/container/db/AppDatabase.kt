package com.crypto.container.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.io.File

@Database(entities = [Note::class, Password::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun noteDao(): NoteDao
    abstract fun passwordDao(): PasswordDao

    companion object {
        @Volatile 
        private var INSTANCE: AppDatabase? = null
        
        @Volatile
        private var lastPassphrase: ByteArray? = null

        @Volatile
        private var currentProfile: String? = null

        @Volatile
        private var currentProfileName: String = "default"

        fun get(ctx: Context, passphrase: ByteArray, profileName: String = "default"): AppDatabase {
            val current = INSTANCE
            if (current != null && lastPassphrase != null && lastPassphrase.contentEquals(passphrase) && currentProfile == profileName) {
                return current
            }
            
            synchronized(this) {
                // Проверяем еще раз после синхронизации
                val currentAfterSync = INSTANCE
                if (currentAfterSync != null && lastPassphrase != null && lastPassphrase.contentEquals(passphrase) && currentProfile == profileName) {
                    return currentAfterSync
                }
                
                // Закрываем старый экземпляр, если он существует
                INSTANCE?.close()
                INSTANCE = null
                
                lastPassphrase = passphrase.copyOf()
                currentProfile = profileName
                val factory = SupportOpenHelperFactory(passphrase)
                
                try {
                    val db = Room.databaseBuilder(
                        ctx.applicationContext,
                        AppDatabase::class.java,
                        "secure_$profileName.db"
                    )
                        .openHelperFactory(factory)
                        .fallbackToDestructiveMigration()
                        .build()
                    
                    INSTANCE = db
                    return db
                } catch (e: Exception) {
                    // Если ошибка "file is not a database" (код 26), значит старая база не зашифрована
                    // Удаляем её и создаем новую
                    if (e.message?.contains("file is not a database") == true || 
                        e.message?.contains("code 26") == true ||
                        e.cause?.message?.contains("file is not a database") == true ||
                        e.cause?.message?.contains("code 26") == true) {
                        
                        val dbFile = ctx.applicationContext.getDatabasePath("secure.db")
                        val dbWalFile = File(dbFile.parent, "secure.db-wal")
                        val dbShmFile = File(dbFile.parent, "secure.db-shm")
                        
                        try {
                            dbFile.delete()
                            dbWalFile.delete()
                            dbShmFile.delete()
                        } catch (ex: Exception) {
                            ex.printStackTrace()
                        }
                        
                        // Создаем новую зашифрованную базу
                        val db = Room.databaseBuilder(
                            ctx.applicationContext,
                            AppDatabase::class.java,
                            "secure_$profileName.db"
                        )
                            .openHelperFactory(factory)
                            .fallbackToDestructiveMigration()
                            .build()
                        
                        INSTANCE = db
                        return db
                    } else {
                        throw e
                    }
                }
            }
        }

        fun setCurrentProfile(profileName: String) {
            currentProfileName = profileName
        }

        fun getCurrentProfile(): String = currentProfileName

        fun currentPassphrase(): ByteArray? = lastPassphrase?.copyOf()

        fun clear() {
            INSTANCE?.close()
            INSTANCE = null
            lastPassphrase = null
            currentProfile = null
        }

        fun deleteDatabase(ctx: Context, profileName: String = "default") {
            synchronized(this) {
                clear()
                val dbFile = ctx.applicationContext.getDatabasePath("secure_$profileName.db")
                val dbWalFile = File(dbFile.parent, "secure_$profileName.db-wal")
                val dbShmFile = File(dbFile.parent, "secure_$profileName.db-shm")
                
                try {
                    dbFile.delete()
                    dbWalFile.delete()
                    dbShmFile.delete()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        fun isDatabaseError(e: Throwable): Boolean {
            val message = e.message ?: ""
            val causeMessage = e.cause?.message ?: ""
            return message.contains("file is not a database") || 
                   message.contains("code 26") ||
                   causeMessage.contains("file is not a database") ||
                   causeMessage.contains("code 26")
        }
    }
}