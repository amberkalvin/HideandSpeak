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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import com.hideandspeak.ui.screens.AddVerseBottomSheet
import com.hideandspeak.ui.screens.DashboardScreen
import com.hideandspeak.worker.NotificationScheduler
import androidx.work.ExistingWorkPolicy
import androidx.compose.foundation.layout.padding

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Ensure the daily notification is scheduled and any existing rogue worker loop is replaced
        lifecycleScope.launch {
            val repo = SettingsRepository(applicationContext)
            val h = repo.notificationHourFlow.first()
            val m = repo.notificationMinuteFlow.first()
            NotificationScheduler.scheduleDailyNotification(
                context = applicationContext, 
                hour = h, 
                minute = m, 
                policy = ExistingWorkPolicy.REPLACE
            )
        }
        
        setContent {
            val context = LocalContext.current
            
            // Request Notification Permission for Android 13+
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                val permissionState = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, 
                    android.Manifest.permission.POST_NOTIFICATIONS
                )
                if (permissionState != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
                        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
                        onResult = { isGranted ->
                            // The user has chosen whether to grant the permission
                        }
                    )
                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }
            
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
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var showAddVerseSheet by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        settingsViewModel.recordAppOpen()
    }

    Scaffold(
        bottomBar = {
            // Hide bottom bar on screens where it shouldn't be visible
            if (currentRoute in listOf("dashboard", "library", "recite", "profile")) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface, // Ocean Surface
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.GridView, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        selected = currentRoute == "dashboard",
                        onClick = {
                            navController.navigate("dashboard") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = Color.Transparent
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.LibraryBooks, contentDescription = "Library") },
                        label = { Text("Library") },
                        selected = currentRoute == "library",
                        onClick = {
                            navController.navigate("library") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = Color.Transparent
                        )
                    )
                    
                    // Space for center FAB
                    NavigationBarItem(
                        icon = { },
                        label = { },
                        selected = false,
                        onClick = { },
                        enabled = false
                    )

                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Mic, contentDescription = "Recite") },
                        label = { Text("Recite") },
                        selected = currentRoute == "recite",
                        onClick = {
                            // Placeholder
                            navController.navigate("recite") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = Color.Transparent
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        selected = currentRoute == "profile",
                        onClick = {
                            // Map Profile to Settings for now
                            navController.navigate("profile") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentRoute in listOf("dashboard", "library", "recite")) {
                FloatingActionButton(
                    onClick = { showAddVerseSheet = true },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Verse")
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        NavHost(
            navController = navController, 
            startDestination = "dashboard",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    settingsViewModel = settingsViewModel,
                    onNavigateToMemorization = { verse ->
                        navController.navigate("memorization/${verse.id}")
                    },
                    onNavigateToLibrary = { navController.navigate("library") }
                )
            }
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
            composable("profile") {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("recite") {
                // Placeholder mapping to the existing Library to find something
                LibraryScreen(
                    viewModel = viewModel,
                    onVerseClick = { verse ->
                        navController.navigate("memorization/${verse.id}?tab=2")
                    },
                    onNavigateToArchive = { navController.navigate("archive") },
                    onNavigateToSettings = { navController.navigate("profile") }
                )
            }
            composable(
                route = "memorization/{verseId}?tab={tab}",
                arguments = listOf(
                    androidx.navigation.navArgument("tab") {
                        type = androidx.navigation.NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { backStackEntry ->
                val verseId = backStackEntry.arguments?.getString("verseId")?.toIntOrNull()
                val tabIndex = backStackEntry.arguments?.getInt("tab") ?: 0
                val verses by viewModel.allVerses.collectAsState()
                val selectedVerse = verses.find { it.id == verseId }

                if (selectedVerse != null) {
                    MemorizationScreen(
                        verse = selectedVerse,
                        verseViewModel = viewModel,
                        settingsViewModel = settingsViewModel,
                        initialPage = tabIndex,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
    
    if (showAddVerseSheet) {
        AddVerseBottomSheet(
            onDismiss = { showAddVerseSheet = false },
            onSave = { newVerse ->
                viewModel.insertVerse(newVerse)
                showAddVerseSheet = false
            }
        )
    }
}
