package com.hideandspeak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hideandspeak.ui.viewmodels.SettingsViewModel
import android.speech.tts.TextToSpeech
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// Helper function to format voice names
private fun formatVoiceName(voice: android.speech.tts.Voice): String {
    val features = voice.features?.map { it.lowercase(Locale.ROOT) } ?: emptySet()
    val nameLowerCase = voice.name.lowercase(Locale.ROOT)
    
    val gender = when {
        features.contains("male") || nameLowerCase.contains("-male") -> "Male"
        features.contains("female") || nameLowerCase.contains("-female") -> "Female"
        else -> "Default"
    }
    
    val country = voice.locale.displayCountry.takeIf { it.isNotEmpty() } ?: "English"
    
    // Extract network vs local to avoid duplicates if needed, or simply label it
    val type = if (voice.isNetworkConnectionRequired) "(Online)" else "(Local)"
    
    return "$country $gender $type"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val currentTheme by viewModel.currentTheme.collectAsState()
    val currentVoice by viewModel.currentTtsVoice.collectAsState()
    val currentRate by viewModel.currentTtsRate.collectAsState()
    val currentHour by viewModel.notificationHour.collectAsState()
    val currentMinute by viewModel.notificationMinute.collectAsState()
    val context = LocalContext.current
    
    var ttsVoices by remember { mutableStateOf<List<android.speech.tts.Voice>>(emptyList()) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    
    DisposableEffect(context) {
        val tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // We initialized successfully, now fetch voices
            }
        }
        ttsInstance = tts
        onDispose { tts.shutdown() }
    }
    
    LaunchedEffect(ttsInstance) {
        ttsInstance?.let { tts ->
            try {
                // Filter to English and Afrikaans voices
                val rawVoices = tts.voices?.filter { 
                    it.locale.language == Locale.ENGLISH.language || 
                    it.locale.language == "af" 
                } ?: emptyList()
                
                // Group by the displayed name and just pick the first one for each group to deduplicate
                val uniqueVoices = rawVoices.groupBy { formatVoiceName(it) }
                                            .map { it.value.first() }
                                            .sortedBy { formatVoiceName(it) }
                                            
                ttsVoices = uniqueVoices
            } catch (e: Exception) {
                // Ignore if not ready
            }
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surfaceVariant, // Neutral theme-adaptive gradient start
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Theme Selector
            val themes = listOf(
                Triple("Spotify Dark", Color(0xFF1ED760), Color(0xFF121212)),
                Triple("Midnight Blue", Color(0xFF38BDF8), Color(0xFF0F172A)),
                Triple("Sunset Orange", Color(0xFFFB923C), Color(0xFF1C1917)),
                Triple("Deep Purple", Color(0xFFA78BFA), Color(0xFF171026)),
                Triple("Light Monochrome", Color(0xFF0F172A), Color(0xFFFAFAFA))
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(themes) { (themeName, primaryColor, bgColor) ->
                    val isSelected = currentTheme == themeName
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(bgColor)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable { viewModel.setTheme(themeName) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(primaryColor)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = bgColor,
                                    modifier = Modifier.align(Alignment.Center).size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Preferences",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            ListItem(
                headlineContent = { Text("Display Mode") },
                supportingContent = { Text("Follow system settings") },
                trailingContent = { Switch(checked = true, onCheckedChange = { /* TODO Build Out */ }) }
            )

            ListItem(
                headlineContent = { Text("Daily Notification Time") },
                supportingContent = { Text("Choose when to receive your verse reminder") },
                trailingContent = {
                    val amPm = if (currentHour >= 12) "PM" else "AM"
                    val displayHour = if (currentHour % 12 == 0) 12 else currentHour % 12
                    val timeString = String.format(Locale.getDefault(), "%d:%02d %s", displayHour, currentMinute, amPm)
                    Text(timeString, style = MaterialTheme.typography.labelLarge)
                },
                modifier = Modifier.clickable {
                    android.app.TimePickerDialog(
                        context,
                        { _, selectedHour, selectedMinute ->
                            viewModel.setNotificationTime(context, selectedHour, selectedMinute)
                        },
                        currentHour,
                        currentMinute,
                        false // 12-hour format
                    ).show()
                }
            )

            ListItem(
                headlineContent = { Text("Speech Rate") },
                supportingContent = { 
                    Column {
                        Text("Adjust the speed of the TTS reader")
                        Slider(
                            value = currentRate,
                            onValueChange = { viewModel.setTtsRate((kotlin.math.round(it * 10f)) / 10f) },
                            valueRange = 0.5f..2.0f,
                            steps = 14
                        )
                    }
                },
                trailingContent = { 
                    Text("${currentRate}x", style = MaterialTheme.typography.labelLarge)
                }
            )
            
            HorizontalDivider()

            Text(
                text = "Text-To-Speech",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // TTS Voice Dropdown
            var expanded by remember { mutableStateOf(false) }
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = currentVoice?.let { name -> 
                        ttsVoices.find { it.name == name }?.let { formatVoiceName(it) }
                    } ?: "System Default",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Voice & Accent") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("System Default") },
                        onClick = {
                            viewModel.setTtsVoice(null)
                            expanded = false
                        }
                    )
                    
                    // Group or just list them
                    ttsVoices.forEach { voice ->
                        DropdownMenuItem(
                            text = { Text(formatVoiceName(voice)) },
                            onClick = {
                                viewModel.setTtsVoice(voice.name)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Text(
                text = "About",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            ListItem(
                headlineContent = { Text("Version") },
                supportingContent = { Text("1.0.0") }
            )
        }
    }
}
