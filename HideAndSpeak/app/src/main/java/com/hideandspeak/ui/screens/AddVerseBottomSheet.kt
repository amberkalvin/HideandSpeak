package com.hideandspeak.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hideandspeak.api.RetrofitClient
import com.hideandspeak.data.Verse
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVerseBottomSheet(
    onDismiss: () -> Unit,
    onSave: (Verse) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    
    var reference by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("NIV") }
    var isFetching by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var fetchJob by remember { mutableStateOf<Job?>(null) }
    
    val translations = listOf("NIV", "ESV", "KJV", "NLT")
    var expanded by remember { mutableStateOf(false) }

    // Map user-friendly translations to API specific translation IDs
    val translationMap = mapOf(
        "NIV" to "web", // Bible-API.com doesn't have modern NIV due to copyright. Using World English Bible as default.
        "KJV" to "kjv",
        "ESV" to "web", 
        "NLT" to "web"  
    )

    // Debounce reference input changes to fetch text
    LaunchedEffect(reference, translation) {
        if (reference.length > 3) {
            fetchJob?.cancel()
            fetchJob = coroutineScope.launch {
                delay(800) // 800ms debounce
                try {
                    isFetching = true
                    val apiTranslation = translationMap[translation] ?: "kjv"
                    val response = RetrofitClient.instance.getVerse(reference, apiTranslation)
                    text = response.text.trim()
                    // Auto-expand book abbreviations by replacing the user input with the normalized API result reference
                    reference = response.reference
                } catch (e: Exception) {
                    // Ignore errors (like invalid reference forms)
                } finally {
                    isFetching = false
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Add New Verse", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = reference,
                onValueChange = { reference = it },
                label = { Text("Reference (e.g. John 3:16)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(if (isFetching) "Fetching..." else "Scripture Text") },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                maxLines = 5
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = translation,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Translation") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    translations.forEach { selectedTranslation ->
                        DropdownMenuItem(
                            text = { Text(selectedTranslation) },
                            onClick = {
                                translation = selectedTranslation
                                expanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (reference.isNotBlank() && text.isNotBlank()) {
                        onSave(Verse(reference = reference, text = text, translation = translation))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = reference.isNotBlank() && text.isNotBlank()
            ) {
                Text("Save Verse")
            }
        }
    }
}
