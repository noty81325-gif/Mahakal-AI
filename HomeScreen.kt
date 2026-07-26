package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.LanguageSelector
import com.example.ui.components.PulsingMicButton

data class QuickFeature(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val route: String
)

@Composable
fun HomeScreen(
    userName: String,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onStartVoiceMode: () -> Unit
) {
    val features = remember {
        listOf(
            QuickFeature("AI Chat", "Q&A, Email, Resumes", Icons.Default.Chat, Color(0xFF38BDF8), "ai_chat"),
            QuickFeature("Voice Assistant", "Hands-free Speech", Icons.Default.Mic, Color(0xFFF59E0B), "voice_assistant"),
            QuickFeature("AI Coding", "12+ Programming Languages", Icons.Default.Code, Color(0xFF10B981), "ai_coding"),
            QuickFeature("Website Builder", "Generate Responsive Web", Icons.Default.Web, Color(0xFF8B5CF6), "website_generator"),
            QuickFeature("App Generator", "Flutter & Kotlin Templates", Icons.Default.PhoneAndroid, Color(0xFFEC4899), "app_generator"),
            QuickFeature("AI Image Tools", "Prompt & Visual Analysis", Icons.Default.Image, Color(0xFFF97316), "ai_image_tools"),
            QuickFeature("Email Assistant", "Draft & Summarize Mail", Icons.Default.Email, Color(0xFF06B6D4), "email_assistant"),
            QuickFeature("Reminders", "Tasks & Alarms", Icons.Default.Alarm, Color(0xFFEF4444), "reminder_manager"),
            QuickFeature("Notes", "AI Summary Notes", Icons.Default.NoteAlt, Color(0xFFEAB308), "notes"),
            QuickFeature("Calendar", "Schedule Events", Icons.Default.CalendarMonth, Color(0xFF6366F1), "calendar"),
            QuickFeature("File Manager", "Generated Source Assets", Icons.Default.Folder, Color(0xFF64748B), "file_manager"),
            QuickFeature("Settings", "Voice, Keys & Mode", Icons.Default.Settings, Color(0xFF94A3B8), "settings")
        )
    }

    Scaffold(
        containerColor = Color(0xFF0F172A),
        floatingActionButton = {
            PulsingMicButton(
                isListening = false,
                onClick = onStartVoiceMode,
                size = 64.dp
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Namaste, $userName!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "How can Mahakal AI assist you?",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onNavigate("user_profile") }) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = Color(0xFFF59E0B)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Language Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Assistant Language:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF38BDF8)
                )
                LanguageSelector(
                    selectedLanguage = selectedLanguage,
                    onLanguageSelected = onLanguageSelected
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Banner
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onStartVoiceMode
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFF59E0B), Color(0xFF06B6D4))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Voice Assistant",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tap to Speak with Mahakal AI",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Ask questions, create reminders, write code & calls",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open",
                        tint = Color(0xFFF59E0B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "AI Tools & Capabilities",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Features Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(features) { feature ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(feature.route) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(feature.color.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = feature.icon,
                                contentDescription = feature.title,
                                tint = feature.color,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = feature.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = feature.subtitle,
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
