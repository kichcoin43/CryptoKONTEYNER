package com.crypto.container.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile 
        private var INSTANCE: AppDatabase? = null
        
        @Volatile
        private var lastPassphrase: ByteArray? = null

        fun get(ctx: Context, passphrase: ByteArray): AppDatabase {
            val current = INSTANCE
            if (current != null && lastPassphrase.contentEquals(passphrase)) {
                return current
            }
            
            synchronized(this) {
                lastPassphrase = passphrase.copyOf()
                val factory = SupportOpenHelperFactory(passphrase)
                
                val db = Room.databaseBuilder(
                    ctx.applicationContext,
                    AppDatabase::class.java,
                    "secure.db"
                )
                    .openHelperFactory(factory)
                    .fallbackToDestructiveMigration()
                    .build()
                
                INSTANCE = db
                return db
            }
        }

        fun currentPassphrase(): ByteArray? = lastPassphrase?.copyOf()

        fun clear() {
            INSTANCE?.close()
            INSTANCE = null
            lastPassphrase = null
        }
    }
}