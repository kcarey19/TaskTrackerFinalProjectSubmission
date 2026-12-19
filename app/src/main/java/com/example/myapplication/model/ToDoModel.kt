package com.example.myapplication.model

/**
 * ToDoModel: this class is used to store the data for each task in the list.
 */
class ToDoModel {
    private var id: Int = 0
    private var status: Int = 0
    private var task: String = ""
    private var description: String = ""

    fun getId(): Int = id
    fun setId(id: Int) { this.id = id }

    fun getStatus(): Int = status
    fun setStatus(status: Int) { this.status = status }

    fun getTask(): String = task
    fun setTask(task: String) { this.task = task }

    fun getDescription(): String = description
    fun setDescription(description: String) { this.description = description }
}
