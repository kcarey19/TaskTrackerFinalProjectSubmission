package com.example.myapplication

import android.content.Context
import com.example.myapplication.model.ToDoModel
import org.json.JSONArray
import org.json.JSONObject

/**
 * TaskStorage: this object is used to save and load tasks for each list locally
 */
object TaskStorage {
    private const val PREFS_NAME = "task_lists_pref"
    private const val KEY_ACTIVE_LIST = "active_list_name"

    fun getActiveListName(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACTIVE_LIST, "Personal") ?: "Personal"
    }

    fun setActiveListName(context: Context, listName: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ACTIVE_LIST, listName).apply()
    }

    /**
     * Saves all tasks for a specific list name under a specific key
     */
    fun saveTasksForList(context: Context, listName: String, tasks: List<ToDoModel>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val array = JSONArray()
        for (item in tasks) {
            val obj = JSONObject().apply {
                put("id", item.getId())
                put("task", item.getTask())
                put("description", item.getDescription())
                put("status", item.getStatus())
            }
            array.put(obj)
        }
        prefs.edit().putString("tasks_$listName", array.toString()).apply()
    }

    /**
     * Loads all saved tasks for a specific list name
      */
    fun loadTasksForList(context: Context, listName: String): MutableList<ToDoModel> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString("tasks_$listName", null) ?: return mutableListOf()
        val array = JSONArray(raw)
        val result = mutableListOf<ToDoModel>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val task = ToDoModel().apply {
                setId(obj.getInt("id"))
                setTask(obj.getString("task"))
                setDescription(obj.optString("description", ""))
                setStatus(obj.getInt("status"))
            }
            result.add(task)
        }
        return result
    }

    /**
     * Renames a list and migrates its stored tasks to the new list name
     */
    fun renameListTasks(context: Context, oldName: String, newName: String) {
        val tasks = loadTasksForList(context, oldName)
        saveTasksForList(context, newName, tasks)
        deleteTasksForList(context, oldName)
        if (getActiveListName(context) == oldName) {
            setActiveListName(context, newName)
        }
    }

    /**
     * Deletes stored tasks when a list is deleted in ListsActivity
     */
    fun deleteTasksForList(context: Context, listName: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove("tasks_$listName").apply()
    }
}
