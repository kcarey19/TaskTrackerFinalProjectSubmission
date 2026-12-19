package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.ToDoModel
import com.example.myapplication.ui.theme.TaskTrackerTheme

/**
 * MainActivity: displays tasks for the currently active list, allowing the user to add, edit,
 * check off, or delete tasks while tracking progress in real time.
 */
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private var lastDarkModeState: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        TaskReminderReceiver.scheduleHourlyReminder(this)

        val appPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        lastDarkModeState = appPrefs.getBoolean("dark_mode_enabled", false)
        if (lastDarkModeState) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }

        val passedList = intent.getStringExtra("SELECTED_LIST_NAME")
        val currentListName = if (!passedList.isNullOrBlank()) {
            passedList
        } else {
            TaskStorage.getActiveListName(this)
        }
        TaskStorage.setActiveListName(this, currentListName)

        setContent {
            var darkModeEnabled by remember {
                mutableStateOf(appPrefs.getBoolean("dark_mode_enabled", false))
            }
            /**
             * enables or disables dark mode based on user preferences
             */
            TaskTrackerTheme(darkTheme = darkModeEnabled) {
                var tasks by remember {
                    mutableStateOf(TaskStorage.loadTasksForList(this@MainActivity, currentListName))
                }

                val appTeal = Color(0xFF009688)
                val fabDarkGray = Color(0xFF646464)

                var showAddDialog by remember { mutableStateOf(false) }
                var newTaskTitle by remember { mutableStateOf("") }
                var newTaskDesc by remember { mutableStateOf("") }
                var editingTaskIndex by remember { mutableStateOf<Int?>(null) }
                var editingTaskTitle by remember { mutableStateOf("") }
                var editingTaskDesc by remember { mutableStateOf("") }

                fun saveTasks(updated: List<ToDoModel>) {
                    TaskStorage.saveTasksForList(this@MainActivity, currentListName, updated)
                    tasks = TaskStorage.loadTasksForList(this@MainActivity, currentListName)
                }

                val completedCount = tasks.count { it.getStatus() != 0 }
                val percent = if (tasks.isEmpty()) 0 else (completedCount * 100) / tasks.size

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            /**
                             * opens the lists activity when the lists icon is clicked
                             */
                            title = { Text("Task Tracker - $currentListName", color = Color.White) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = appTeal
                            ),
                            actions = {
                                IconButton(onClick = {
                                    val intent = Intent(this@MainActivity, ListsActivity::class.java).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                                    }
                                    startActivity(intent)
                                }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.List,
                                        contentDescription = "Lists",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    startActivity(Intent(this@MainActivity, PreferencesActivity::class.java))
                                }) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    startActivity(Intent(this@MainActivity, HelpActivity::class.java))
                                }) {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = "Help",
                                        tint = Color.White
                                    )
                                }
                            }
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = {
                                newTaskTitle = ""
                                newTaskDesc = ""
                                showAddDialog = true
                            },
                            containerColor = fabDarkGray,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Task")
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = currentListName,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        // Progress Card
                        Card(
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
                                    text = "$percent% Done",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                LinearProgressIndicator(
                                    progress = { percent / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (tasks.isEmpty()) {
                            Text(
                                text = "No tasks yet. Tap '+' to add one!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                itemsIndexed(tasks) { index, task ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Checkbox(
                                                    checked = task.getStatus() != 0,
                                                    onCheckedChange = { checked ->
                                                        task.setStatus(if (checked) 1 else 0)
                                                        if (checked) {
                                                            val prefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
                                                            val soundEnabled = prefs.getBoolean("sound_enabled", true)
                                                            if (soundEnabled) {
                                                                try {
                                                                    val notification = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                                                                    val r = android.media.RingtoneManager.getRingtone(this@MainActivity, notification)
                                                                    r.play()
                                                                } catch (_: Exception) {
                                                                    // ignore audio errors
                                                                }
                                                            }
                                                        }
                                                        saveTasks(tasks)
                                                    }
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = task.getTask(),
                                                        style = MaterialTheme.typography.titleMedium
                                                    )
                                                    if (task.getDescription().isNotBlank()) {
                                                        Text(
                                                            text = task.getDescription(),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }

                                            IconButton(onClick = {
                                                editingTaskIndex = index
                                                editingTaskTitle = task.getTask()
                                                editingTaskDesc = task.getDescription()
                                            }) {
                                                Icon(
                                                    /**
                                                     * opens the edit activity when the edit icon is clicked
                                                     */
                                                    Icons.Default.Edit,
                                                    contentDescription = "Edit Task",
                                                    tint = appTeal
                                                )
                                            }
                                            /**
                                             * deletes the task when the delete icon is clicked
                                             */
                                            IconButton(onClick = {
                                                val updated = tasks.filterIndexed { i, _ -> i != index }
                                                saveTasks(updated)
                                            }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete Task",
                                                    tint = Color(0xFFCC0000)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Add Task Dialog
                    if (showAddDialog) {
                        AlertDialog(
                            onDismissRequest = { showAddDialog = false },
                            title = { Text("Add New Task") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newTaskTitle,
                                        onValueChange = { newTaskTitle = it },
                                        label = { Text("Task name") },
                                        singleLine = true
                                    )
                                    /**
                                     * allows the user to add a description to the task
                                     */
                                    OutlinedTextField(
                                        value = newTaskDesc,
                                        onValueChange = { newTaskDesc = it },
                                        label = { Text("Task description (optional)") },
                                        singleLine = true
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    val trimmedTitle = newTaskTitle.trim()
                                    if (trimmedTitle.isNotEmpty()) {
                                        val newTask = ToDoModel().apply {
                                            setTask(trimmedTitle)
                                            setDescription(newTaskDesc.trim())
                                            setStatus(0)
                                            setId(tasks.size + 1)
                                        }
                                        saveTasks(tasks + newTask)
                                        showAddDialog = false
                                    }
                                }) {
                                    Text("Add")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showAddDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }

                    /**
                     * Edit task dialog
                     */
                    if (editingTaskIndex != null) {
                        AlertDialog(
                            onDismissRequest = { editingTaskIndex = null },
                            title = { Text("Edit Task") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = editingTaskTitle,
                                        onValueChange = { editingTaskTitle = it },
                                        label = { Text("Task name") },
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = editingTaskDesc,
                                        onValueChange = { editingTaskDesc = it },
                                        label = { Text("Task description (optional)") },
                                        singleLine = true
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    val trimmedTitle = editingTaskTitle.trim()
                                    if (trimmedTitle.isNotEmpty()) {
                                        val idx = editingTaskIndex!!
                                        tasks[idx].setTask(trimmedTitle)
                                        tasks[idx].setDescription(editingTaskDesc.trim())
                                        saveTasks(tasks)
                                        editingTaskIndex = null
                                    }
                                }) {
                                    Text("Update")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { editingTaskIndex = null }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    /**
     * updates the dark mode state when the activity is resumed
     */
    override fun onResume() {
        super.onResume()
        val appPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        val currentDarkMode = appPrefs.getBoolean("dark_mode_enabled", false)
        if (currentDarkMode != lastDarkModeState) {
            lastDarkModeState = currentDarkMode
            recreate()
        }
    }
}
