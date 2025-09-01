package com.mohsin.dailytaskmanager.utils

import com.google.firebase.Timestamp
import com.mohsin.dailytaskmanager.dataclass.TaskCategory
import com.mohsin.dailytaskmanager.dataclass.TaskPriority
import com.mohsin.dailytaskmanager.ui.theme.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.SimpleDateFormat
import java.util.*

// Priority Extensions
fun TaskPriority.getColor(): Color {
    return when (this) {
        TaskPriority.HIGH -> TaskPriorityHigh
        TaskPriority.MEDIUM -> TaskPriorityMedium
        TaskPriority.LOW -> TaskPriorityLow
    }
}

fun TaskPriority.getLabel(): String {
    return when (this) {
        TaskPriority.HIGH -> "High Priority"
        TaskPriority.MEDIUM -> "Medium Priority"
        TaskPriority.LOW -> "Low Priority"
    }
}

fun TaskPriority.getIcon(): ImageVector {
    return when (this) {
        TaskPriority.HIGH -> Icons.Default.KeyboardArrowUp
        TaskPriority.MEDIUM -> Icons.Default.KeyboardArrowRight
        TaskPriority.LOW -> Icons.Default.KeyboardArrowDown
    }
}

// Category Extensions
fun TaskCategory.getColor(): Color {
    return when (this) {
        TaskCategory.WORK -> CategoryWork
        TaskCategory.PERSONAL -> CategoryPersonal
        TaskCategory.HEALTH -> CategoryHealth
        TaskCategory.FINANCE -> CategoryFinance
        TaskCategory.SHOPPING -> CategoryShopping
        TaskCategory.EDUCATION -> CategoryEducation
    }
}

fun TaskCategory.getLabel(): String {
    return when (this) {
        TaskCategory.WORK -> "Work"
        TaskCategory.PERSONAL -> "Personal"
        TaskCategory.HEALTH -> "Health"
        TaskCategory.FINANCE -> "Finance"
        TaskCategory.SHOPPING -> "Shopping"
        TaskCategory.EDUCATION -> "Education"
    }
}

fun TaskCategory.getIcon(): ImageVector {
    return when (this) {
        TaskCategory.WORK -> Icons.Default.Work
        TaskCategory.PERSONAL -> Icons.Default.Person
        TaskCategory.HEALTH -> Icons.Default.FavoriteBorder
        TaskCategory.FINANCE -> Icons.Default.AttachMoney
        TaskCategory.SHOPPING -> Icons.Default.ShoppingCart
        TaskCategory.EDUCATION -> Icons.Default.School
    }
}

// Timestamp Extensions
fun Timestamp.toFormattedString(): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return dateFormat.format(this.toDate())
}

fun Timestamp.toFormattedTimeString(): String {
    val timeFormat = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
    return timeFormat.format(this.toDate())
}

fun Timestamp.isOverdue(): Boolean {
    return this.toDate().before(Date())
}
