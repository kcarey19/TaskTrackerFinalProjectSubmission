package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.TaskTrackerTheme

/**
 * Help Activity: Displays help and app guide information.
 */
@OptIn(ExperimentalMaterial3Api::class)
class HelpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        val appTeal = Color(0xFF009688)

        setContent {
            var darkModeEnabled by remember {
                mutableStateOf(appPrefs.getBoolean("dark_mode_enabled", false))
            }

            TaskTrackerTheme(darkTheme = darkModeEnabled) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text("Task Tracker - Help", color = Color.White) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = appTeal
                            ),
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                            },
                            actions = {
                                /**
                                 * opens the lists activity when the lists icon is clicked
                                 */
                                IconButton(
                                    onClick = {
                                        val intent = Intent(this@HelpActivity, ListsActivity::class.java).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                                        }
                                        startActivity(intent)
                                    }
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.List,
                                        contentDescription = "Lists",
                                        tint = Color.White
                                    )
                                }
                                /**
                                 * opens the main activity when the tasks icon is clicked
                                 */
                                IconButton(
                                    onClick = {
                                        val intent = Intent(this@HelpActivity, MainActivity::class.java).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                                        }
                                        startActivity(intent)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Tasks",
                                        tint = Color.White
                                    )
                                }
                                /**
                                 * opens the preferences activity when the settings icon is clicked
                                 */
                                IconButton(
                                    onClick = {
                                        startActivity(Intent(this@HelpActivity, PreferencesActivity::class.java))
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = Color.White
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        HelpSection(
                            title = "About Task Tracker",
                            content = "Task Tracker is designed to help you stay organized, promote productivity, and manage your daily goals efficiently. You can add new tasks, track your completion percentage in real time, and save multiple lists, along with app preferences."
                        )

                        HelpSection(
                            title = "How Preferences Affect the App",

                            // TODO Push notifications and audio need checked, not sure if its fully implemented but the preference settings are at least visible
                            content = "• Push Notifications: Controls whether you receive helpful reminders and alerts for pending tasks.\n\n• Dark Mode: Adjusts the app's color theme to dark mode, or device default when toggled off. \n\n• Sound Effects: Toggles sound when completing or checking off tasks."
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HelpSection(title: String, content: String) {
    Card(
        /**
         * creates a card for each help section and stylizes it
         */
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
