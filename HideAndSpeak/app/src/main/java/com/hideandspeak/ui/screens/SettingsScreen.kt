package com.hideandspeak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
    val userName by viewModel.userName.collectAsState()
    val elevenlabsApiKey by viewModel.elevenlabsApiKey.collectAsState()
    val elevenlabsVoiceId by viewModel.elevenlabsVoiceId.collectAsState()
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
                .verticalScroll(rememberScrollState())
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
                Triple("Ocean Blue", Color(0xFF3B82F6), Color(0xFF0F172A)),
                Triple("Midnight Blue", Color(0xFF38BDF8), Color(0xFF0F172A)),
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

            var isEditingName by remember { mutableStateOf(false) }
            var localUserName by remember { mutableStateOf(userName) }
            
            if (isEditingName) {
                OutlinedTextField(
                    value = localUserName,
                    onValueChange = { localUserName = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { 
                            viewModel.setUserName(localUserName)
                            isEditingName = false 
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Save Name")
                        }
                    }
                )
            } else {
                ListItem(
                    headlineContent = { Text("Your Name") },
                    supportingContent = { Text(userName.ifEmpty { "Not set" }) },
                    modifier = Modifier.clickable { 
                        localUserName = userName
                        isEditingName = true 
                    }
                )
            }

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

            // Add the Notification Sound button
            ListItem(
                headlineContent = { Text("Notification Sound") },
                supportingContent = { Text("Choose a custom sound in Android Settings") },
                modifier = Modifier.clickable {
                    val intent = android.content.Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                        putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                        putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, "daily_verse_channel_v2")
                    }
                    context.startActivity(intent)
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
            
            // --- ElevenLabs Integration ---
            var isEditingApiKey by remember { mutableStateOf(false) }
            var localApiKey by remember { mutableStateOf(elevenlabsApiKey) }
            
            if (isEditingApiKey) {
                OutlinedTextField(
                    value = localApiKey,
                    onValueChange = { localApiKey = it },
                    label = { Text("ElevenLabs API Key (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { 
                            viewModel.setElevenlabsApiKey(localApiKey)
                            isEditingApiKey = false 
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Save API Key")
                        }
                    }
                )
            } else {
                ListItem(
                    headlineContent = { Text("ElevenLabs API Key") },
                    supportingContent = { Text(if (elevenlabsApiKey.isEmpty()) "Not set" else "••••••••••••••••") },
                    modifier = Modifier.clickable { 
                        localApiKey = elevenlabsApiKey
                        isEditingApiKey = true 
                    }
                )
            }

            if (elevenlabsApiKey.isNotEmpty()) {
                val elevenLabsVoices = listOf(
                    "JBFqnCBsd6RMkjVDRZzb" to "George",
                    "EXAVITQu4vr4xnSDxMaL" to "Bella",
                    "ErXwobaYiN019PkySvjV" to "Antoni",
                    "VR6AewLTigWG4xSOukaG" to "Rachel",
                    "pNInz6obpgDQGcFmaJgB" to "Adam",
                    "yoZ06aMxZJJ28mfd3POQ" to "Sam"
                )
                var expandedElevenLabs by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandedElevenLabs,
                    onExpandedChange = { expandedElevenLabs = !expandedElevenLabs }
                ) {
                    OutlinedTextField(
                        value = elevenLabsVoices.find { it.first == elevenlabsVoiceId }?.second ?: "George",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("ElevenLabs Premium Voice") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedElevenLabs) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedElevenLabs,
                        onDismissRequest = { expandedElevenLabs = false }
                    ) {
                        elevenLabsVoices.forEach { (id, name) ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    viewModel.setElevenlabsVoiceId(id)
                                    expandedElevenLabs = false
                                }
                            )
                        }
                    }
                }
            } else {
                // Native TTS fallback dropdown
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
            } // <--- Close the else { Native TTS fallback block }

            ListItem(
                headlineContent = { Text("Change System Voice Engine") },
                supportingContent = { Text("Install and select third-party high quality voices (like Speechify or Vocalizer) in Android Settings") },
                modifier = Modifier.clickable {
                    val intent = android.content.Intent("com.android.settings.TTS_SETTINGS")
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        val fallback = android.content.Intent(android.provider.Settings.ACTION_SETTINGS)
                        context.startActivity(fallback)
                    }
                }
            )

            ListItem(
                headlineContent = { Text("Get More Voices") },
                supportingContent = { Text("Search the Google Play Store for new Text-To-Speech engines") },
                modifier = Modifier.clickable {
                    val uri = android.net.Uri.parse("market://search?q=text to speech engine&c=apps")
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Fallback to web browser if Play Store app isn't found
                        val webUri = android.net.Uri.parse("https://play.google.com/store/search?q=text%20to%20speech%20engine&c=apps")
                        val webIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, webUri)
                        context.startActivity(webIntent)
                    }
                }
            )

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
