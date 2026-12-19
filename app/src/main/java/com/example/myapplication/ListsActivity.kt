package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.myapplication.ui.theme.TaskTrackerTheme

/**
 * Lists Activity: this activity allows the user to reference back to their lists of tasks and save multiple locally.
 */
@OptIn(ExperimentalMaterial3Api::class)
class ListsActivity : ComponentActivity() {
    private var lastDarkModeState: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sharedPreferences = getSharedPreferences("task_lists_pref", MODE_PRIVATE)
        val appPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        lastDarkModeState = appPrefs.getBoolean("dark_mode_enabled", false)
        val appTeal = Color(0xFF009688)
        val fabDarkGray = Color(0xFF646464)

        /**
         * Opens a list in the main activity when a list is selected
         */
        fun openListInMain(listName: String) {
            TaskStorage.setActiveListName(this, listName)
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("SELECTED_LIST_NAME", listName)
            }
            startActivity(intent)
        }
        /**
         * sets the content of the activity based on user choices, such as dark mode
         */
        setContent {
            var darkModeEnabled by remember {
                mutableStateOf(appPrefs.getBoolean("dark_mode_enabled", false))
            }

            TaskTrackerTheme(darkTheme = darkModeEnabled) {
                var lists by remember {
                    mutableStateOf(
                        sharedPreferences.getString("lists_set", "Personal|Work")
                            ?.split("|")
                            ?.filter { it.isNotBlank() } ?: listOf("Personal", "Work")
                    )
                }

                /**
                 * shows a dialog to add a new list
                 */
                var showAddDialog by remember { mutableStateOf(false) }
                var newListName by remember { mutableStateOf("") }

                var editingListOldName by remember { mutableStateOf<String?>(null) }
                var editingListNewName by remember { mutableStateOf("") }

                fun saveLists(updatedLists: List<String>) {
                    lists = updatedLists
                    val serialized = updatedLists.joinToString("|")
                    sharedPreferences.edit().putString("lists_set", serialized).apply()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text("Task Tracker - Lists", color = Color.White) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = appTeal
                            ),
                            actions = {
                                /**
                                 * opens the main activity when the tasks icon is clicked
                                 */
                                IconButton(
                                    onClick = {
                                        val intent = Intent(this@ListsActivity, MainActivity::class.java).apply {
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
                                        startActivity(Intent(this@ListsActivity, PreferencesActivity::class.java))
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = Color.White
                                    )
                                }
                                /**
                                 * opens the help activity when the help icon is clicked
                                 */
                                IconButton(
                                    onClick = {
                                        startActivity(Intent(this@ListsActivity, HelpActivity::class.java))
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
                    },
                    /**
                     * adds a floating action button to add a new list
                     */
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { showAddDialog = true },
                            containerColor = fabDarkGray,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add List")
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
                        /**
                         * displays the title of the activity
                         */
                        Text(
                            text = "My Task Lists",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        if (lists.isEmpty()) {
                            Text(
                                text = "No lists found. Tap '+' to create one!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(lists) { listName ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { openListInMain(listName) },
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = listName,
                                                modifier = Modifier.weight(1f),
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            /**
                                             * edits the list title when the edit icon is clicked
                                             */
                                            IconButton(onClick = {
                                                editingListOldName = listName
                                                editingListNewName = listName
                                            }) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Edit List Title",
                                                    tint = appTeal
                                                )
                                            }
                                            /**
                                             * deletes the list when the delete icon is clicked
                                             */
                                            IconButton(onClick = {
                                                val updated = lists.filter { it != listName }
                                                saveLists(updated)
                                                TaskStorage.deleteTasksForList(this@ListsActivity, listName)
                                            }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete List",
                                                    tint = Color(0xFFCC0000)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    /**
                     * shows a dialog to add a new list
                     */
                    if (showAddDialog) {
                        AlertDialog(
                            onDismissRequest = { showAddDialog = false },
                            title = { Text("Create New List") },
                            text = {
                                OutlinedTextField(
                                    value = newListName,
                                    onValueChange = { newListName = it },
                                    label = { Text("List Name") },
                                    singleLine = true
                                )
                            },
                            /**
                             * adds the new list to the list of lists when the add button is clicked
                             */
                            confirmButton = {
                                TextButton(onClick = {
                                    val trimmed = newListName.trim()
                                    if (trimmed.isNotBlank() && !lists.contains(trimmed)) {
                                        val updated = lists + trimmed
                                        saveLists(updated)
                                        newListName = ""
                                        showAddDialog = false
                                    }
                                }) {
                                    Text("Add")
                                }
                            },
                            /**
                             * closes the dialog when the cancel button is clicked
                             */
                            dismissButton = {
                                TextButton(onClick = { showAddDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }

                    /**
                     * shows a dialog to edit an existing list title
                     */
                    if (editingListOldName != null) {
                        AlertDialog(
                            onDismissRequest = { editingListOldName = null },
                            title = { Text("Edit List Name") },
                            text = {
                                OutlinedTextField(
                                    value = editingListNewName,
                                    onValueChange = { editingListNewName = it },
                                    label = { Text("List Name") },
                                    singleLine = true
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    val trimmed = editingListNewName.trim()
                                    val oldName = editingListOldName!!
                                    if (trimmed.isNotBlank() && (trimmed == oldName || !lists.contains(trimmed))) {
                                        val updated = lists.map { if (it == oldName) trimmed else it }
                                        saveLists(updated)
                                        TaskStorage.renameListTasks(this@ListsActivity, oldName, trimmed)
                                        editingListOldName = null
                                    }
                                }) {
                                    Text("Update")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { editingListOldName = null }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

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
