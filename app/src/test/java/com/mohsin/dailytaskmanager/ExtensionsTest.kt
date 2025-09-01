package com.mohsin.dailytaskmanager

import com.google.firebase.Timestamp
import com.mohsin.dailytaskmanager.dataclass.TaskCategory
import com.mohsin.dailytaskmanager.dataclass.TaskPriority
import com.mohsin.dailytaskmanager.ui.theme.*
import com.mohsin.dailytaskmanager.utils.*
import org.junit.Test
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExtensionsTest {

    @Test
    fun `TaskPriority getColor should return correct colors`() {
        // Test all priority levels return expected colors
        assertEquals(TaskPriorityHigh, TaskPriority.HIGH.getColor())
        assertEquals(TaskPriorityMedium, TaskPriority.MEDIUM.getColor())
        assertEquals(TaskPriorityLow, TaskPriority.LOW.getColor())
    }

    @Test
    fun `TaskPriority getLabel should return correct labels`() {
        // Test all priority levels return expected labels
        assertEquals("High Priority", TaskPriority.HIGH.getLabel())
        assertEquals("Medium Priority", TaskPriority.MEDIUM.getLabel())
        assertEquals("Low Priority", TaskPriority.LOW.getLabel())
    }

    @Test
    fun `TaskCategory getColor should return correct colors`() {
        // Test all categories return expected colors
        assertEquals(CategoryWork, TaskCategory.WORK.getColor())
        assertEquals(CategoryPersonal, TaskCategory.PERSONAL.getColor())
        assertEquals(CategoryHealth, TaskCategory.HEALTH.getColor())
        assertEquals(CategoryFinance, TaskCategory.FINANCE.getColor())
        assertEquals(CategoryShopping, TaskCategory.SHOPPING.getColor())
        assertEquals(CategoryEducation, TaskCategory.EDUCATION.getColor())
    }

    @Test
    fun `TaskCategory getLabel should return correct labels`() {
        // Test all categories return expected labels
        assertEquals("Work", TaskCategory.WORK.getLabel())
        assertEquals("Personal", TaskCategory.PERSONAL.getLabel())
        assertEquals("Health", TaskCategory.HEALTH.getLabel())
        assertEquals("Finance", TaskCategory.FINANCE.getLabel())
        assertEquals("Shopping", TaskCategory.SHOPPING.getLabel())
        assertEquals("Education", TaskCategory.EDUCATION.getLabel())
    }

    @Test
    fun `Timestamp toFormattedString should format correctly`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2023, Calendar.DECEMBER, 25, 10, 30, 0)
        }
        val timestamp = Timestamp(calendar.time)

        // When
        val formatted = timestamp.toFormattedString()

        // Then
        assertEquals("Dec 25, 2023", formatted)
    }

    @Test
    fun `Timestamp toFormattedTimeString should include time`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2023, Calendar.DECEMBER, 25, 14, 30, 0)
        }
        val timestamp = Timestamp(calendar.time)

        // When
        val formatted = timestamp.toFormattedTimeString()

        // Then
        assertTrue(formatted.contains("Dec 25, 2023"))
        assertTrue(formatted.contains("14:30"))
    }

    @Test
    fun `Timestamp isOverdue should return true for past dates`() {
        // Given - A timestamp from yesterday
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, -1)
        }
        val pastTimestamp = Timestamp(calendar.time)

        // When & Then
        assertTrue(pastTimestamp.isOverdue())
    }

    @Test
    fun `Timestamp isOverdue should return false for future dates`() {
        // Given - A timestamp from tomorrow
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val futureTimestamp = Timestamp(calendar.time)

        // When & Then
        assertFalse(futureTimestamp.isOverdue())
    }

    @Test
    fun `Timestamp isOverdue should return false for current time`() {
        // Given - Current timestamp
        val currentTimestamp = Timestamp.now()

        // When & Then
        // Note: This might be flaky if the test runs exactly at the timestamp creation
        // but it's generally acceptable for unit tests
        assertFalse(currentTimestamp.isOverdue())
    }
}
