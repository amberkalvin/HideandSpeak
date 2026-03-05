package com.hideandspeak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hideandspeak.data.AppDatabase
import com.hideandspeak.data.VerseRepository
import com.hideandspeak.ui.screens.ArchiveScreen
import com.hideandspeak.ui.screens.LibraryScreen
import com.hideandspeak.ui.screens.MemorizationScreen
import com.hideandspeak.ui.screens.SettingsScreen
import com.hideandspeak.ui.theme.HideAndSpeakTheme
import com.hideandspeak.ui.viewmodels.VerseViewModel
import com.hideandspeak.ui.viewmodels.VerseViewModelFactory
import com.hideandspeak.data.SettingsRepository
import com.hideandspeak.ui.viewmodels.SettingsViewModel
import com.hideandspeak.ui.viewmodels.SettingsViewModelFactory
import androidx.work.ExistingWorkPolicy
import com.hideandspeak.worker.NotificationScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Ensure the daily notification is scheduled (without overwriting an existing delayed task)
        lifecycleScope.launch {
            val repo = SettingsRepository(applicationContext)
            val h = repo.notificationHourFlow.first()
            val m = repo.notificationMinuteFlow.first()
            NotificationScheduler.scheduleDailyNotification(
                applicationContext, 
                h, 
                m, 
                ExistingWorkPolicy.KEEP
            )
        }
        
        setContent {
            val context = LocalContext.current
            val settingsRepository = SettingsRepository(context)
            val settingsFactory = SettingsViewModelFactory(settingsRepository)
            val settingsViewModel: SettingsViewModel = viewModel(factory = settingsFactory)
            val currentTheme by settingsViewModel.currentTheme.collectAsState()

            HideAndSpeakTheme(themeName = currentTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HideAndSpeakApp(settingsViewModel)
                }
            }
        }
    }
}

@Composable
fun HideAndSpeakApp(settingsViewModel: SettingsViewModel) {
    val context = LocalContext.current
    
    // Database dependencies
    val database = AppDatabase.getDatabase(context)
    val repository = VerseRepository(database.verseDao())
    val factory = VerseViewModelFactory(repository)
    val viewModel: VerseViewModel = viewModel(factory = factory)
    
    val currentTheme by settingsViewModel.currentTheme.collectAsState()
    
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "library") {
        composable("library") {
            LibraryScreen(
                viewModel = viewModel,
                onVerseClick = { verse ->
                    navController.navigate("memorization/${verse.id}")
                },
                onNavigateToArchive = { navController.navigate("archive") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }
        composable("archive") {
            ArchiveScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("memorization/{verseId}") { backStackEntry ->
            val verseId = backStackEntry.arguments?.getString("verseId")?.toIntOrNull()
            val verses by viewModel.allVerses.collectAsState()
            val selectedVerse = verses.find { it.id == verseId }

            if (selectedVerse != null) {
                MemorizationScreen(
                    verse = selectedVerse,
                    verseViewModel = viewModel,
                    settingsViewModel = settingsViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
