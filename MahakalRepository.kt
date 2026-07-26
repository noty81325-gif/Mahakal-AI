package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.example.data.local.*
import com.example.data.remote.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class MahakalRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val noteDao = db.noteDao()
    private val reminderDao = db.reminderDao()
    private val historyDao = db.chatHistoryDao()
    private val memoryDao = db.userMemoryDao()

    // Preferences & Settings
    var customApiKey: String = ""
    var selectedLanguage: String = "English" // "English", "Hindi", "Gujarati"
    var isDarkMode: Boolean = true
    var userName: String = "User"

    // Local Data Flows
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAllReminders()
    val allChatHistory: Flow<List<ChatHistoryEntity>> = historyDao.getAllHistory()
    val userMemories: Flow<List<UserMemoryEntity>> = memoryDao.getAllMemory()

    // Notes Management
    suspend fun saveNote(title: String, content: String, language: String = selectedLanguage) {
        noteDao.insertNote(NoteEntity(title = title, content = content, language = language))
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    // Reminders Management
    suspend fun saveReminder(title: String, timeFormatted: String, priority: String = "Normal") {
        reminderDao.insertReminder(
            ReminderEntity(title = title, timeFormatted = timeFormatted, priority = priority)
        )
    }

    suspend fun toggleReminderCompletion(id: Int, isCompleted: Boolean) {
        reminderDao.updateCompletion(id, isCompleted)
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        reminderDao.deleteReminder(reminder)
    }

    // History
    suspend fun recordChatMessage(sender: String, message: String, category: String = "General") {
        historyDao.insertMessage(
            ChatHistoryEntity(sender = sender, message = message, category = category)
        )
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }

    // Memory
    suspend fun saveMemory(key: String, value: String) {
        memoryDao.setMemory(UserMemoryEntity(key = key, value = value))
    }

    suspend fun deleteMemory(key: String) {
        memoryDao.deleteMemory(key)
    }

    // Gemini AI Generation
    suspend fun generateContent(
        prompt: String,
        systemInstructionText: String? = null,
        bitmap: Bitmap? = null,
        category: String = "General"
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = GeminiClient.getApiKey(customApiKey)
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(
                Exception("Gemini API key is not configured. Please set your API key in Settings or AI Studio Secrets panel.")
            )
        }

        // Add language context instruction
        val langInstruction = when (selectedLanguage) {
            "Hindi" -> "Please detect the query language or respond naturally in Hindi (हिंदी)."
            "Gujarati" -> "Please detect the query language or respond naturally in Gujarati (ગુજરાતી)."
            else -> "Respond accurately in clear, polite English or the user's input language."
        }

        val fullSystemInstruction = (systemInstructionText ?: "") + "\n" +
                "You are Mahakal AI, a world-class intelligent voice assistant created for Android. $langInstruction"

        val parts = mutableListOf<PartRequest>()
        parts.add(PartRequest(text = prompt))

        if (bitmap != null) {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            parts.add(PartRequest(inlineData = InlineDataRequest(mimeType = "image/jpeg", data = base64Image)))
        }

        val request = GenerateContentRequest(
            contents = listOf(ContentRequest(parts = parts)),
            systemInstruction = ContentRequest(parts = listOf(PartRequest(text = fullSystemInstruction)))
        )

        try {
            val response = GeminiClient.apiService.generateContent(apiKey, request)
            if (response.error != null) {
                return@withContext Result.failure(Exception(response.error.message ?: "Unknown API Error"))
            }

            val resultText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response generated."

            // Save conversation to DB
            recordChatMessage("user", prompt, category)
            recordChatMessage("assistant", resultText, category)

            Result.success(resultText)
        } catch (e: Exception) {
            Result.failure(Exception("Network or API Error: ${e.localizedMessage}"))
        }
    }
}
