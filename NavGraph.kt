package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ui.MahakalViewModel
import com.example.ui.screens.*

object Destinations {
    const val Splash = "splash"
    const val Login = "login"
    const val Home = "home"
    const val VoiceAssistant = "voice_assistant"
    const val AIChat = "ai_chat"
    const val AICoding = "ai_coding"
    const val WebsiteGenerator = "website_generator"
    const val AppGenerator = "app_generator"
    const val AIImageTools = "ai_image_tools"
    const val EmailAssistant = "email_assistant"
    const val ReminderManager = "reminder_manager"
    const val Notes = "notes"
    const val Calendar = "calendar"
    const val Settings = "settings"
    const val History = "history"
    const val UserProfile = "user_profile"
    const val FileManager = "file_manager"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: MahakalViewModel
) {
    val userName by viewModel.userName.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val lastRecognizedText by viewModel.lastRecognizedText.collectAsState()
    val assistantResponse by viewModel.assistantResponse.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()

    val chatMessages by viewModel.allChatHistory.collectAsState()
    val notes by viewModel.allNotes.collectAsState()
    val reminders by viewModel.allReminders.collectAsState()
    val memories by viewModel.userMemories.collectAsState()

    val generatedCode by viewModel.generatedCode.collectAsState()
    val generatedWebsiteHtml by viewModel.generatedWebsiteHtml.collectAsState()
    val generatedAppTemplate by viewModel.generatedAppTemplate.collectAsState()
    val imageAnalysisResult by viewModel.imageAnalysisResult.collectAsState()
    val draftedEmail by viewModel.draftedEmail.collectAsState()

    val customApiKey by viewModel.customApiKey.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Destinations.Splash
    ) {
        composable(Destinations.Splash) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Destinations.Home) {
                        popUpTo(Destinations.Splash) { inclusive = true }
                    }
                }
            )
        }

        composable(Destinations.Login) {
            LoginScreen(
                currentName = userName,
                currentLanguage = selectedLanguage,
                onSaveProfile = { name, lang -> viewModel.setProfile(name, lang) },
                onContinue = {
                    navController.navigate(Destinations.Home) {
                        popUpTo(Destinations.Login) { inclusive = true }
                    }
                }
            )
        }

        composable(Destinations.Home) {
            HomeScreen(
                userName = userName,
                selectedLanguage = selectedLanguage,
                onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                onNavigate = { route -> navController.navigate(route) },
                onStartVoiceMode = { navController.navigate(Destinations.VoiceAssistant) }
            )
        }

        composable(Destinations.VoiceAssistant) {
            VoiceAssistantScreen(
                selectedLanguage = selectedLanguage,
                onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                isListening = isListening,
                lastRecognizedText = lastRecognizedText,
                assistantResponse = assistantResponse,
                isProcessing = isProcessing,
                onToggleListen = {
                    if (isListening) viewModel.stopListening() else viewModel.startListening()
                },
                onSpeakResponse = { text -> viewModel.speakText(text) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.AIChat) {
            AIChatScreen(
                messages = chatMessages,
                selectedLanguage = selectedLanguage,
                onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                isGenerating = isProcessing,
                onSendMessage = { prompt -> viewModel.sendChatMessage(prompt) },
                onSpeakMessage = { text -> viewModel.speakText(text) },
                onClearHistory = { viewModel.clearHistory() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.AICoding) {
            AICodingScreen(
                onGenerateCode = { prompt, lang -> viewModel.generateCode(prompt, lang) },
                generatedCode = generatedCode,
                isGenerating = isProcessing,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.WebsiteGenerator) {
            WebsiteGeneratorScreen(
                onGenerateWebsite = { prompt, type -> viewModel.generateWebsite(prompt, type) },
                generatedHtml = generatedWebsiteHtml,
                isGenerating = isProcessing,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.AppGenerator) {
            AppGeneratorScreen(
                onGenerateApp = { prompt, framework -> viewModel.generateAppTemplate(prompt, framework) },
                generatedTemplate = generatedAppTemplate,
                isGenerating = isProcessing,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.AIImageTools) {
            AIImageToolsScreen(
                onAnalyzeImage = { prompt, bitmap -> viewModel.analyzeImage(prompt, bitmap) },
                analysisResult = imageAnalysisResult,
                isGenerating = isProcessing,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.EmailAssistant) {
            EmailAssistantScreen(
                onDraftEmail = { prompt, tone -> viewModel.draftEmail(prompt, tone) },
                draftedEmail = draftedEmail,
                isGenerating = isProcessing,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.ReminderManager) {
            ReminderManagerScreen(
                reminders = reminders,
                onAddReminder = { title, time, priority -> viewModel.saveReminder(title, time, priority) },
                onToggleReminder = { id, comp -> viewModel.toggleReminder(id, comp) },
                onDeleteReminder = { rem -> viewModel.deleteReminder(rem) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.Notes) {
            NotesScreen(
                notes = notes,
                onSaveNote = { title, content -> viewModel.saveNote(title, content) },
                onDeleteNote = { note -> viewModel.deleteNote(note) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.Calendar) {
            CalendarScreen(onBack = { navController.popBackStack() })
        }

        composable(Destinations.Settings) {
            SettingsScreen(
                currentLanguage = selectedLanguage,
                onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                customApiKey = customApiKey,
                onApiKeyChanged = { key -> viewModel.setCustomApiKey(key) },
                isDarkMode = isDarkMode,
                onToggleDarkMode = { mode -> viewModel.toggleDarkMode(mode) },
                onClearHistory = { viewModel.clearHistory() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.History) {
            HistoryScreen(
                history = chatMessages,
                onClearHistory = { viewModel.clearHistory() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.UserProfile) {
            UserProfileScreen(
                userName = userName,
                selectedLanguage = selectedLanguage,
                memories = memories,
                onSaveMemory = { k, v -> viewModel.saveMemory(k, v) },
                onDeleteMemory = { k -> viewModel.deleteMemory(k) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.FileManager) {
            FileManagerScreen(onBack = { navController.popBackStack() })
        }
    }
}
