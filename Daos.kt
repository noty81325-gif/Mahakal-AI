package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY timestamp DESC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET isCompleted = :completed WHERE id = :id")
    suspend fun updateCompletion(id: Int, completed: Boolean)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)
}

@Dao
interface ChatHistoryDao {
    @Query("SELECT * FROM chat_history ORDER BY timestamp ASC")
    fun getAllHistory(): Flow<List<ChatHistoryEntity>>

    @Query("SELECT * FROM chat_history WHERE category = :category ORDER BY timestamp ASC")
    fun getHistoryByCategory(category: String): Flow<List<ChatHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatHistoryEntity)

    @Query("DELETE FROM chat_history")
    suspend fun clearHistory()
}

@Dao
interface UserMemoryDao {
    @Query("SELECT * FROM user_memory")
    fun getAllMemory(): Flow<List<UserMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setMemory(memory: UserMemoryEntity)

    @Query("DELETE FROM user_memory WHERE key = :key")
    suspend fun deleteMemory(key: String)

    @Query("DELETE FROM user_memory")
    suspend fun clearAll()
}
