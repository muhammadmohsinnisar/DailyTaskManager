package com.mohsin.dailytaskmanager.dataclass

import com.google.firebase.Timestamp
import java.util.*

enum class TaskPriority {
    LOW, MEDIUM, HIGH
}

enum class TaskCategory {
    WORK, PERSONAL, HEALTH, FINANCE, SHOPPING, EDUCATION
}

data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val done: Boolean = false,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val dueDate: Timestamp? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
    val isArchived: Boolean = false,
    val tags: List<String> = emptyList()
)
