package com.crypto.container.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface PasswordDao {
    
    @Insert 
    suspend fun insert(password: Password)
    
    @Update
    suspend fun update(password: Password)
    
    @Query("SELECT * FROM passwords ORDER BY ts DESC") 
    suspend fun all(): List<Password>
    
    @Query("SELECT * FROM passwords WHERE id = :passwordId")
    suspend fun getById(passwordId: Long): Password?
    
    @Query("DELETE FROM passwords WHERE id = :passwordId")
    suspend fun delete(passwordId: Long)
    
    @Query("SELECT * FROM passwords WHERE title LIKE :query OR username LIKE :query OR url LIKE :query")
    suspend fun search(query: String): List<Password>
}

