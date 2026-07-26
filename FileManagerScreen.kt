package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard

data class GeneratedFileAsset(
    val name: String,
    val type: String, // "Code", "Web", "App"
    val size: String,
    val path: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileManagerScreen(onBack: () -> Unit) {
    val sampleFiles = remember {
        listOf(
            GeneratedFileAsset("MahakalDatabase.kt", "Code", "2.4 KB", "/app/src/main/java/data/local/"),
            GeneratedFileAsset("LandingPage.html", "Web", "14.8 KB", "/exports/web/"),
            GeneratedFileAsset("FlutterAppTemplate.dart", "App", "32.1 KB", "/exports/flutter/"),
            GeneratedFileAsset("EmailTemplate.txt", "Code", "1.1 KB", "/notes/")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Workspace File Manager", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        containerColor = Color(0xFF0F172A)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("Generated Project Assets:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sampleFiles) { file ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (file.type) {
                                        "Web" -> Icons.Default.Web
                                        "Code" -> Icons.Default.Code
                                        else -> Icons.Default.Folder
                                    },
                                    contentDescription = file.type,
                                    tint = Color(0xFFF59E0B)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("${file.type} • ${file.size} • ${file.path}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            }
                        }
                    }
                }
            }
        }
    }
}
