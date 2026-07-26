package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatHistoryEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.UserMemoryEntity
import com.example.data.repository.MahakalRepository
import com.example.voice.VoiceAssistantManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MahakalViewModel(application: Application) : AndroidViewModel(application) {
    val repository = MahakalRepository(application)

    // User preferences state
    private val _selectedLanguage = MutableStateFlow(repository.selectedLanguage)
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _userName = MutableStateFlow(repository.userName)
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _isDarkMode = MutableStateFlow(repository.isDarkMode)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _customApiKey = MutableStateFlow(repository.customApiKey)
    val customApiKey: StateFlow<String> = _customApiKey.asStateFlow()

    // Room DB StateFlows
    val allNotes: StateFlow<List<NoteEntity>> = repository.allNotes.stateInViewModel(emptyList())
    val allReminders: StateFlow<List<ReminderEntity>> = repository.allReminders.stateInViewModel(emptyList())
    val allChatHistory: StateFlow<List<ChatHistoryEntity>> = repository.allChatHistory.stateInViewModel(emptyList())
    val userMemories: StateFlow<List<UserMemoryEntity>> = repository.userMemories.stateInViewModel(emptyList())

    // Voice Assistant State
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _lastRecognizedText = MutableStateFlow("")
    val lastRecognizedText: StateFlow<String> = _lastRecognizedText.asStateFlow()

    private val _assistantResponse = MutableStateFlow("")
    val assistantResponse: StateFlow<String> = _assistantResponse.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    // AI Generation States
    private val _generatedCode = MutableStateFlow("")
    val generatedCode: StateFlow<String> = _generatedCode.asStateFlow()

    private val _generatedWebsiteHtml = MutableStateFlow("")
    val generatedWebsiteHtml: StateFlow<String> = _generatedWebsiteHtml.asStateFlow()

    private val _generatedAppTemplate = MutableStateFlow("")
    val generatedAppTemplate: StateFlow<String> = _generatedAppTemplate.asStateFlow()

    private val _imageAnalysisResult = MutableStateFlow("")
    val imageAnalysisResult: StateFlow<String> = _imageAnalysisResult.asStateFlow()

    private val _draftedEmail = MutableStateFlow("")
    val draftedEmail: StateFlow<String> = _draftedEmail.asStateFlow()

    private var voiceManager: VoiceAssistantManager? = null

    fun initVoiceManager(
        onSystemActionExecuted: (Boolean) -> Unit
    ) {
        voiceManager = VoiceAssistantManager(
            context = getApplication(),
            onSpeechResult = { text ->
                _lastRecognizedText.value = text
                // Check if voice command is a system action (call, alarm, camera, maps)
                val isAction = voiceManager?.parseSystemAction(text) ?: false
                onSystemActionExecuted(isAction)
                if (!isAction) {
                    processVoicePromptWithAI(text)
                }
            },
            onError = { err ->
                _assistantResponse.value = err
            },
            onListeningStateChanged = { listening ->
                _isListening.value = listening
            }
        )
    }

    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
        repository.selectedLanguage = lang
        voiceManager?.currentLanguageCode = when (lang) {
            "Hindi" -> "hi-IN"
            "Gujarati" -> "gu-IN"
            else -> "en-US"
        }
    }

    fun setProfile(name: String, lang: String) {
        _userName.value = name
        repository.userName = name
        setLanguage(lang)
    }

    fun setCustomApiKey(key: String) {
        _customApiKey.value = key
        repository.customApiKey = key
    }

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        repository.isDarkMode = enabled
    }

    fun startListening() {
        voiceManager?.startListening()
    }

    fun stopListening() {
        voiceManager?.stopListening()
    }

    fun speakText(text: String) {
        voiceManager?.speak(text)
    }

    fun processVoicePromptWithAI(prompt: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            val result = repository.generateContent(prompt, category = "Voice")
            _isProcessing.value = false

            result.onSuccess { response ->
                _assistantResponse.value = response
                voiceManager?.speak(response)
            }.onFailure { err ->
                _assistantResponse.value = err.localizedMessage ?: "Failed to generate response"
            }
        }
    }

    // AI Chat
    fun sendChatMessage(prompt: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            repository.generateContent(prompt, category = "Chat")
            _isProcessing.value = false
        }
    }

    // AI Coding
    fun generateCode(prompt: String, lang: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            val sysInstruction = "You are an expert AI software engineer. Generate complete production-grade $lang code with comments."
            val res = repository.generateContent(prompt, systemInstructionText = sysInstruction, category = "Code")
            _isProcessing.value = false
            res.onSuccess { _generatedCode.value = it }
                .onFailure { _generatedCode.value = "Error: ${it.localizedMessage}" }
        }
    }

    // Website Generator
    fun generateWebsite(prompt: String, type: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            val sysInstruction = "Generate complete responsive raw HTML/CSS/JS in a single file starting with <!DOCTYPE html>. Do not wrap in markdown quotes if possible or cleanly formatted."
            val res = repository.generateContent(prompt, systemInstructionText = sysInstruction, category = "Web")
            _isProcessing.value = false
            res.onSuccess {
                var html = it
                if (html.startsWith("```html")) html = html.removePrefix("```html").removeSuffix("```").trim()
                if (html.startsWith("```")) html = html.removePrefix("```").removeSuffix("```").trim()
                _generatedWebsiteHtml.value = html
            }.onFailure { _generatedWebsiteHtml.value = "<h2>Error generating website</h2><p>${it.localizedMessage}</p>" }
        }
    }

    // App Generator
    fun generateAppTemplate(prompt: String, framework: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            val sysInstruction = "Generate a complete $framework project template with folder hierarchy, source code, dependencies, and build instructions."
            val res = repository.generateContent(prompt, systemInstructionText = sysInstruction, category = "App")
            _isProcessing.value = false
            res.onSuccess { _generatedAppTemplate.value = it }
                .onFailure { _generatedAppTemplate.value = "Error: ${it.localizedMessage}" }
        }
    }

    // AI Image Analysis
    fun analyzeImage(prompt: String, bitmap: Bitmap?) {
        viewModelScope.launch {
            _isProcessing.value = true
            val res = repository.generateContent(prompt, bitmap = bitmap, category = "Image")
            _isProcessing.value = false
            res.onSuccess { _imageAnalysisResult.value = it }
                .onFailure { _imageAnalysisResult.value = "Error: ${it.localizedMessage}" }
        }
    }

    // Email Assistant
    fun draftEmail(prompt: String, tone: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            val res = repository.generateContent(prompt, category = "Email")
            _isProcessing.value = false
            res.onSuccess { _draftedEmail.value = it }
                .onFailure { _draftedEmail.value = "Error: ${it.localizedMessage}" }
        }
    }

    // Database Actions
    fun saveNote(title: String, content: String) = viewModelScope.launch {
        repository.saveNote(title, content)
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch {
        repository.deleteNote(note)
    }

    fun saveReminder(title: String, timeFormatted: String, priority: String) = viewModelScope.launch {
        repository.saveReminder(title, timeFormatted, priority)
    }

    fun toggleReminder(id: Int, isCompleted: Boolean) = viewModelScope.launch {
        repository.toggleReminderCompletion(id, isCompleted)
    }

    fun deleteReminder(reminder: ReminderEntity) = viewModelScope.launch {
        repository.deleteReminder(reminder)
    }

    fun clearHistory() = viewModelScope.launch {
        repository.clearHistory()
    }

    fun saveMemory(key: String, value: String) = viewModelScope.launch {
        repository.saveMemory(key, value)
    }

    fun deleteMemory(key: String) = viewModelScope.launch {
        repository.deleteMemory(key)
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager?.destroy()
    }

    private fun <T> Flow<T>.stateInViewModel(initialValue: T): StateFlow<T> {
        return this.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = initialValue
        )
    }
}
