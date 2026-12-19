package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.TaskTrackerTheme

/**
 * Preferences Activity: allows the user to set their preferences for the app
 * such as notifications, dark mode, and sound settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
class PreferencesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sharedPreferences = getSharedPreferences("app_preferences", MODE_PRIVATE)
        val appTeal = Color(0xFF009688)

        setContent {
            var darkModeEnabled by remember {
                mutableStateOf(sharedPreferences.getBoolean("dark_mode_enabled", false))
            }

            TaskTrackerTheme(darkTheme = darkModeEnabled) {
                /**
                 * enables or disables push notifications based on user preferences
                 */
                var notificationsEnabled by remember {
                    mutableStateOf(sharedPreferences.getBoolean("notifications_enabled", true))
                }

                /**
                 * enables or disables sound effects based on user preferences
                 */
                var soundEnabled by remember {
                    mutableStateOf(sharedPreferences.getBoolean("sound_enabled", true))
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        /**
                         * opens the lists activity when the back button is clicked
                         */
                        TopAppBar(
                            title = { Text("Task Tracker - Preferences", color = Color.White) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = appTeal
                            ),
                            navigationIcon = {
                                /**
                                 * opens the lists activity when the back button is clicked
                                 */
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
                                        val intent = Intent(this@PreferencesActivity, ListsActivity::class.java).apply {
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
                                        val intent = Intent(this@PreferencesActivity, MainActivity::class.java).apply {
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
                                 * opens the help activity when the help icon is clicked
                                 */
                                IconButton(
                                    onClick = {
                                        startActivity(Intent(this@PreferencesActivity, HelpActivity::class.java))
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = "Help",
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        /**
                         * shows the user the choice for push notifications
                         */
                        PreferenceSwitchItem(
                            title = "Push Notifications",
                            subtitle = "Receive reminders for your tasks",
                            checked = notificationsEnabled
                        ) { newValue ->
                            notificationsEnabled = newValue
                            sharedPreferences.edit().putBoolean("notifications_enabled", newValue).apply()
                        }
                        /**
                         * shows the user the choice for dark mode
                         */
                        PreferenceSwitchItem(
                            title = "Dark Mode",
                            subtitle = "Use dark theme across the app",
                            checked = darkModeEnabled
                        ) { newValue ->
                            darkModeEnabled = newValue
                            sharedPreferences.edit().putBoolean("dark_mode_enabled", newValue).apply()
                            if (newValue) {
                                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                                    androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
                                )
                            } else {
                                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                                    androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
                                )
                            }
                        }
                        /**
                         * shows the user the choice for sound effects
                         */
                        PreferenceSwitchItem(
                            title = "Sound Effects",
                            subtitle = "Play sound when tasks are completed",
                            checked = soundEnabled
                        ) { newValue ->
                            soundEnabled = newValue
                            sharedPreferences.edit().putBoolean("sound_enabled", newValue).apply()
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val intent = Intent(this@PreferencesActivity, TaskReminderReceiver::class.java)
                                sendBroadcast(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = appTeal)
                        ) {
                            Text("Test Reminder Notification", color = Color.White)
                        }

                        Text(
                            text = "Note: Requires notifications enabled and at least one incomplete task.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PreferenceSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    /**
     * creates a card for each preference item and stylizes it
     */
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
