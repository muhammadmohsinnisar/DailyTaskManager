package com.mohsin.dailytaskmanager

import com.google.firebase.Timestamp
import com.mohsin.dailytaskmanager.dataclass.Task
import com.mohsin.dailytaskmanager.dataclass.TaskCategory
import com.mohsin.dailytaskmanager.dataclass.TaskPriority
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TaskTest {

    @Test
    fun `Task default values should be set correctly`() {
        // When
        val task = Task()

        // Then
        assertEquals("", task.id)
        assertEquals("", task.title)
        assertEquals("", task.description)
        assertFalse(task.done)
        assertEquals(TaskPriority.MEDIUM, task.priority)
        assertEquals(TaskCategory.PERSONAL, task.category)
        assertEquals(null, task.dueDate)
        assertFalse(task.isArchived)
        assertTrue(task.tags.isEmpty())
    }

    @Test
    fun `Task with custom values should maintain those values`() {
        // Given
        val customTimestamp = Timestamp.now()
        val customTags = listOf("urgent", "important")

        // When
        val task = Task(
            id = "custom-id",
            title = "Custom Task",
            description = "Custom Description",
            done = true,
            priority = TaskPriority.HIGH,
            category = TaskCategory.WORK,
            dueDate = customTimestamp,
            isArchived = true,
            tags = customTags
        )

        // Then
        assertEquals("custom-id", task.id)
        assertEquals("Custom Task", task.title)
        assertEquals("Custom Description", task.description)
        assertTrue(task.done)
        assertEquals(TaskPriority.HIGH, task.priority)
        assertEquals(TaskCategory.WORK, task.category)
        assertEquals(customTimestamp, task.dueDate)
        assertTrue(task.isArchived)
        assertEquals(customTags, task.tags)
    }

    @Test
    fun `Task copy should create new instance with modified values`() {
        // Given
        val originalTask = Task(
            id = "original-id",
            title = "Original Task",
            done = false,
            priority = TaskPriority.LOW
        )

        // When
        val copiedTask = originalTask.copy(
            title = "Modified Task",
            done = true,
            priority = TaskPriority.HIGH
        )

        // Then
        assertEquals("original-id", copiedTask.id) // Unchanged
        assertEquals("Modified Task", copiedTask.title) // Changed
        assertTrue(copiedTask.done) // Changed
        assertEquals(TaskPriority.HIGH, copiedTask.priority) // Changed
    }

    @Test
    fun `TaskPriority enum should have correct values`() {
        // Test enum values
        val priorities = TaskPriority.values()
        
        assertEquals(3, priorities.size)
        assertTrue(priorities.contains(TaskPriority.LOW))
        assertTrue(priorities.contains(TaskPriority.MEDIUM))
        assertTrue(priorities.contains(TaskPriority.HIGH))
    }

    @Test
    fun `TaskCategory enum should have correct values`() {
        // Test enum values
        val categories = TaskCategory.values()
        
        assertEquals(6, categories.size)
        assertTrue(categories.contains(TaskCategory.WORK))
        assertTrue(categories.contains(TaskCategory.PERSONAL))
        assertTrue(categories.contains(TaskCategory.HEALTH))
        assertTrue(categories.contains(TaskCategory.FINANCE))
        assertTrue(categories.contains(TaskCategory.SHOPPING))
        assertTrue(categories.contains(TaskCategory.EDUCATION))
    }

    @Test
    fun `Task equality should work correctly`() {
        // Given
        val task1 = Task(
            id = "same-id",
            title = "Same Task",
            priority = TaskPriority.HIGH
        )
        
        val task2 = Task(
            id = "same-id",
            title = "Same Task",
            priority = TaskPriority.HIGH
        )
        
        val task3 = Task(
            id = "different-id",
            title = "Same Task",
            priority = TaskPriority.HIGH
        )

        // Then
        assertEquals(task1, task2) // Same values
        assertTrue(task1 != task3) // Different ID
    }
}
