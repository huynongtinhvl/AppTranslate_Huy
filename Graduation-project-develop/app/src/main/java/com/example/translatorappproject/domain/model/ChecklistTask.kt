package com.example.translatorappproject.domain.model

data class ChecklistTask(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val categoryId: Long? = null,
    val dueDateTime: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val hasReminder: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TaskPriority { HIGH, MEDIUM, LOW }
