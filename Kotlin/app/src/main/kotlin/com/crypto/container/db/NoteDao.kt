package com.crypto.container.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NoteDao {
    
    @Insert 
    suspend fun insert(note: Note)
    
    @androidx.room.Update
    suspend fun update(note: Note)
    
    @Query("SELECT * FROM notes ORDER BY ts DESC") 
    suspend fun all(): List<Note>
    
    @Query("SELECT * FROM notes WHERE id = :noteId")
    suspend fun getById(noteId: Long): Note?
    
    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun delete(noteId: Long)
}