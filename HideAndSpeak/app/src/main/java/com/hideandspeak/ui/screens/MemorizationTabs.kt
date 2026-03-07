package com.hideandspeak.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.hideandspeak.data.Verse
import java.util.*
import kotlinx.coroutines.delay

import com.hideandspeak.ui.viewmodels.SettingsViewModel
import com.hideandspeak.api.ElevenLabsClient
import com.hideandspeak.api.TtsRequest
import android.media.MediaPlayer
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ReadAndListenTab(verse: Verse, settingsViewModel: SettingsViewModel) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    val selectedVoiceName by settingsViewModel.currentTtsVoice.collectAsState()
    val currentRate by settingsViewModel.currentTtsRate.collectAsState()
    val elevenlabsApiKey by settingsViewModel.elevenlabsApiKey.collectAsState()
    val elevenlabsVoiceId by settingsViewModel.elevenlabsVoiceId.collectAsState()
    
    val coroutineScope = rememberCoroutineScope()
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    var isTtsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var ttsInstance: TextToSpeech? = null
        ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
            }
        }
        ttsInstance
    }



    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
            mediaPlayer?.release()
        }
    }

    fun formatReferenceForSpeech(reference: String): String {
        var speechRef = reference
        
        // Expand common book abbreviations
        val abbreviations = mapOf(
            "Gen" to "Genesis", "Ex" to "Exodus", "Lev" to "Leviticus", "Num" to "Numbers", "Deut" to "Deuteronomy",
            "Josh" to "Joshua", "Judg" to "Judges", "Ruth" to "Ruth", "1 Sam" to "First Samuel", "2 Sam" to "Second Samuel",
            "1 Kgs" to "First Kings", "2 Kgs" to "Second Kings", "1 Chron" to "First Chronicles", "2 Chron" to "Second Chronicles",
            "Ezra" to "Ezra", "Neh" to "Nehemiah", "Esth" to "Esther", "Job" to "Job", "Ps" to "Psalms", "Prov" to "Proverbs",
            "Eccles" to "Ecclesiastes", "Song" to "Song of Solomon", "Isa" to "Isaiah", "Jer" to "Jeremiah", "Lam" to "Lamentations",
            "Ezek" to "Ezekiel", "Dan" to "Daniel", "Hos" to "Hosea", "Joel" to "Joel", "Amos" to "Amos", "Obad" to "Obadiah",
            "Jon" to "Jonah", "Mic" to "Micah", "Nah" to "Nahum", "Hab" to "Habakkuk", "Zeph" to "Zephaniah", "Hag" to "Haggai",
            "Zech" to "Zechariah", "Mal" to "Malachi", "Matt" to "Matthew", "Mark" to "Mark", "Luke" to "Luke", "John" to "John",
            "Acts" to "Acts", "Rom" to "Romans", "1 Cor" to "First Corinthians", "2 Cor" to "Second Corinthians", "Gal" to "Galatians",
            "Eph" to "Ephesians", "Phil" to "Philippians", "Col" to "Colossians", "1 Thess" to "First Thessalonians",
            "2 Thess" to "Second Thessalonians", "1 Tim" to "First Timothy", "2 Tim" to "Second Timothy", "Titus" to "Titus",
            "Philem" to "Philemon", "Heb" to "Hebrews", "Jas" to "James", "1 Pet" to "First Peter", "2 Pet" to "Second Peter",
            "1 John" to "First John", "2 John" to "Second John", "3 John" to "Third John", "Jude" to "Jude", "Rev" to "Revelation"
        )
        
        for ((abbr, full) in abbreviations) {
            // Match abbreviation at the start, ensuring it's a full word, ignoring case, potentially followed by a dot
            val regex = Regex("(?i)^$abbr\\b\\.?\\s*")
            if (regex.containsMatchIn(speechRef)) {
                speechRef = speechRef.replaceRange(0, regex.find(speechRef)!!.range.last + 1, "$full ")
                break
            }
        }

        // Format chapter and verses (e.g., "Chapter 22 verses 18 to 19")
        speechRef = speechRef.replace(Regex("(\\d+):(\\d+)-(\\d+)")) { matchResult ->
            "Chapter ${matchResult.groupValues[1]} verses ${matchResult.groupValues[2]} to ${matchResult.groupValues[3]}"
        }
        speechRef = speechRef.replace(Regex("(\\d+):(\\d+)")) { matchResult ->
            "Chapter ${matchResult.groupValues[1]} verse ${matchResult.groupValues[2]}"
        }
        
        return speechRef.trim()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = verse.text, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (isPlaying) {
                    tts?.stop()
                    mediaPlayer?.let {
                        if (it.isPlaying) it.stop()
                        it.release()
                    }
                    mediaPlayer = null
                    isPlaying = false
                } else {
                    val spokenReference = formatReferenceForSpeech(verse.reference)
                    val speechText = "$spokenReference. ${verse.text}. $spokenReference"
                    
                    if (elevenlabsApiKey.isNotEmpty()) {
                        // Use ElevenLabs API
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                val request = TtsRequest(text = speechText)
                                val response = ElevenLabsClient.instance.textToSpeech(
                                    apiKey = elevenlabsApiKey,
                                    voiceId = elevenlabsVoiceId,
                                    request = request
                                )
                                
                                if (response.isSuccessful) {
                                    val body = response.body()
                                    if (body != null) {
                                        // Save to cache
                                        val tempFile = File(context.cacheDir, "elevenlabs_temp_${System.currentTimeMillis()}.mp3")
                                        withContext(Dispatchers.IO) {
                                            val inputStream = body.byteStream()
                                            val outputStream = FileOutputStream(tempFile)
                                            inputStream.copyTo(outputStream)
                                            outputStream.close()
                                            inputStream.close()
                                        }
                                        
                                        // Play via MediaPlayer
                                        mediaPlayer = MediaPlayer().apply {
                                            setDataSource(tempFile.absolutePath)
                                            prepare()
                                            start()
                                            setOnCompletionListener {
                                                isPlaying = false
                                                it.release()
                                                tempFile.delete()
                                            }
                                        }
                                        isPlaying = true
                                        isLoading = false
                                    } else {
                                        isLoading = false
                                    }
                                } else {
                                    // Fallback to native on API error
                                    isLoading = false
                                    fallbackToNativeTts(tts, speechText, selectedVoiceName, currentRate, { isPlaying = true })
                                }
                            } catch (e: Exception) {
                                // Fallback to native on Network error
                                isLoading = false
                                fallbackToNativeTts(tts, speechText, selectedVoiceName, currentRate, { isPlaying = true })
                            }
                        }
                    } else if (isTtsReady) {
                        // Native TTS Fallback
                        fallbackToNativeTts(tts, speechText, selectedVoiceName, currentRate, { isPlaying = true })
                    }
                }
            },
            modifier = Modifier.size(64.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Stop" else "Play",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

private fun fallbackToNativeTts(tts: TextToSpeech?, speechText: String, selectedVoiceName: String?, currentRate: Float, onPlay: () -> Unit) {
    if (selectedVoiceName != null) {
        try {
            val voice = tts?.voices?.find { it.name == selectedVoiceName }
            if (voice != null) {
                tts?.setVoice(voice)
                tts?.setLanguage(voice.locale)
            } else {
                tts?.language = Locale.US
            }
        } catch (e: Exception) {
            tts?.language = Locale.US
        }
    } else {
        tts?.language = Locale.US
    }

    tts?.setSpeechRate(currentRate)
    tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "TTS_ID")
    onPlay()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FillInTheBlankTab(verse: Verse) {
    val words = remember(verse.text) { verse.text.split(" ") }
    val hiddenIndices = remember(words) {
        val count = maxOf(1, words.size / 4)
        val indices = words.indices.shuffled().take(count).toSet()
        indices
    }
    
    // States for each hidden word
    val userInputs = remember(hiddenIndices) {
        mutableStateMapOf<Int, String>().apply {
            hiddenIndices.forEach { put(it, "") }
        }
    }
    var flashTrigger by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Fill in the missing words:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(24.dp))
        
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            words.forEachIndexed { index, word ->
                if (hiddenIndices.contains(index)) {
                    val cleanWordLength = word.replace("[^A-Za-z0-9]".toRegex(), "").length
                    val width = (cleanWordLength * 12 + 16).coerceAtLeast(40).dp // Approximate spacing needed for the word
                    
                    val cleanWord = word.replace("[^A-Za-z0-9]".toRegex(), "")
                    val userInputClean = (userInputs[index] ?: "").replace("[^A-Za-z0-9]".toRegex(), "")
                    val isCorrect = cleanWord.equals(userInputClean, ignoreCase = true)
                    
                    var isFlashing by remember { mutableStateOf(false) }
                    LaunchedEffect(flashTrigger) {
                        if (flashTrigger > 0 && !isCorrect) {
                            isFlashing = true
                            delay(2000L)
                            isFlashing = false
                        }
                    }
                    
                    val textColor = if (isFlashing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    val dividerColor = if (isFlashing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    
                    BasicTextField(
                        value = userInputs[index] ?: "",
                        onValueChange = { userInputs[index] = it },
                        modifier = Modifier
                            .width(width)
                            .padding(top = 4.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = textColor,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        ),
                        decorationBox = { innerTextField ->
                            Column {
                                innerTextField()
                                Divider(
                                    color = dividerColor,
                                    thickness = 2.dp,
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                                )
                            }
                        }
                    )
                    
                    // Add punctuation back if it was stripped from the hidden word
                    val punctuation = word.replace("[A-Za-z0-9]".toRegex(), "")
                    if (punctuation.isNotEmpty()) {
                        Text(
                            text = punctuation,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.align(Alignment.Bottom)
                        )
                    }
                } else {
                    Text(
                        text = word,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Bottom)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
        var showResults by remember { mutableStateOf(false) }
        Button(onClick = { 
            showResults = true 
            flashTrigger++
        }) {
            Text("Check Answers")
        }
        
        if (showResults) {
            Spacer(modifier = Modifier.height(16.dp))
            var correctCount = 0
            hiddenIndices.forEach { index ->
                val cleanWord = words[index].replace("[^A-Za-z0-9]".toRegex(), "")
                val userInputClean = (userInputs[index] ?: "").replace("[^A-Za-z0-9]".toRegex(), "")
                if (cleanWord.equals(userInputClean, ignoreCase = true)) {
                    correctCount++
                }
            }
            Text("You got $correctCount out of ${hiddenIndices.size} correct!", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ReciteTab(verse: Verse) {
    val context = LocalContext.current
    var spokenText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Can start listening
        }
    }

    DisposableEffect(Unit) {
        val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    spokenText = matches[0]
                }
                isListening = false
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        onDispose {
            speechRecognizer.destroy()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val annotatedString = buildAnnotatedString {
            if (spokenText.isEmpty()) {
                append("Press the microphone and recite the verse.")
            } else {
                val originalWords = verse.text.split(" ").map { it.replace("[^A-Za-z0-9]".toRegex(), "").lowercase() }
                val spokenWords = spokenText.split(" ").map { it.replace("[^A-Za-z0-9]".toRegex(), "").lowercase() }
                
                spokenText.split(" ").forEachIndexed { index, word ->
                    val cleanWord = word.replace("[^A-Za-z0-9]".toRegex(), "").lowercase()
                    if (originalWords.contains(cleanWord)) {
                        withStyle(style = SpanStyle(color = androidx.compose.ui.graphics.Color.Green)) {
                            append("$word ")
                        }
                    } else {
                        withStyle(style = SpanStyle(color = androidx.compose.ui.graphics.Color.Red)) {
                            append("$word ")
                        }
                    }
                }
            }
        }

        Text(text = annotatedString, style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(32.dp))

        FloatingActionButton(
            onClick = {
                val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    if (isListening) {
                        speechRecognizer.stopListening()
                    } else {
                        val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                        }
                        speechRecognizer.startListening(recognizerIntent)
                        isListening = true
                    }
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(Icons.Default.Mic, contentDescription = "Mic")
        }
    }
}
