package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.LanguageSelector
import com.example.ui.components.PulsingMicButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceAssistantScreen(
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    isListening: Boolean,
    lastRecognizedText: String,
    assistantResponse: String,
    isProcessing: Boolean,
    onToggleListen: () -> Unit,
    onSpeakResponse: (String) -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Voice Assistant Mode",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A)
                )
            )
        },
        containerColor = Color(0xFF0F172A)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LanguageSelector(
                selectedLanguage = selectedLanguage,
                onLanguageSelected = onLanguageSelected
            )

            Spacer(modifier = Modifier.height(32.dp))

            PulsingMicButton(
                isListening = isListening,
                onClick = onToggleListen,
                size = 96.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = when {
                    isListening -> "Listening... Speak now"
                    isProcessing -> "Processing with Gemini AI..."
                    else -> "Tap the mic to start conversation"
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isListening) Color(0xFFF59E0B) else Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (lastRecognizedText.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "You Said:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                    Text(
                        text = lastRecognizedText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (assistantResponse.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mahakal AI Response:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF59E0B)
                        )

                        IconButton(onClick = { onSpeakResponse(assistantResponse) }) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Read Aloud",
                                tint = Color(0xFF38BDF8)
                            )
                        }
                    }

                    Text(
                        text = assistantResponse,
                        fontSize = 15.sp,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Quick Voice Commands Tip Box
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Supported Voice Commands:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "• 'Call phone'\n• 'Set alarm for 7 AM'\n• 'Draft SMS to friend'\n• 'Open camera' or 'Open maps'\n• 'Create reminder for meeting'\n• 'General Q&A in Gujarati, Hindi or English'",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    lineHeight = 18.sp
                )
            }
        }
    }
}
