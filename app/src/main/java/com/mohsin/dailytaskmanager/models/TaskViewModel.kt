package com.mohsin.dailytaskmanager.models

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.mohsin.dailytaskmanager.data.TaskRepository
import com.mohsin.dailytaskmanager.dataclass.Task
import com.mohsin.dailytaskmanager.dataclass.TaskCategory
import com.mohsin.dailytaskmanager.dataclass.TaskPriority
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _tasks = mutableStateListOf<Task>()
    val tasks: SnapshotStateList<Task> get() = _tasks

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    var searchQuery by mutableStateOf("")
        private set

    private var _selectedCategory by mutableStateOf<TaskCategory?>(null)
    val selectedCategory: TaskCategory? get() = _selectedCategory

    private var _selectedPriority by mutableStateOf<TaskPriority?>(null)
    val selectedPriority: TaskPriority? get() = _selectedPriority

    var showArchived by mutableStateOf(false)
        private set

    init {
        loadTasks()
    }

    private fun loadTasks() {
        _isLoading.value = true
        repository.listenToTasks(
            includeArchived = showArchived,
            category = _selectedCategory,
            priority = _selectedPriority,
            onTasksChanged = { updatedTasks ->
                _tasks.clear()
                _tasks.addAll(updatedTasks)
                _isLoading.value = false
                _errorMessage.value = null
            },
            onError = { error ->
                Log.e("TaskViewModel", "Error loading tasks", error)
                _errorMessage.value = error.localizedMessage ?: "Failed to load tasks"
                _isLoading.value = false
            }
        )
    }

    fun addTask(
        title: String,
        description: String,
        priority: TaskPriority = TaskPriority.MEDIUM,
        category: TaskCategory = TaskCategory.PERSONAL,
        dueDate: Timestamp? = null,
        tags: List<String> = emptyList()
    ) {
        val task = Task(
            title = title,
            description = description,
            priority = priority,
            category = category,
            dueDate = dueDate,
            tags = tags
        )
        viewModelScope.launch {
            try {
                repository.addTask(task)
                _errorMessage.value = null
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Failed to add task", e)
                _errorMessage.value = e.localizedMessage ?: "Failed to add task"
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.updateTask(task)
                _errorMessage.value = null
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Failed to update task", e)
                _errorMessage.value = e.localizedMessage ?: "Failed to update task"
            }
        }
    }

    fun removeTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.deleteTask(task)
                _errorMessage.value = null
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Failed to delete task", e)
                _errorMessage.value = e.localizedMessage ?: "Failed to delete task"
            }
        }
    }

    fun archiveTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.archiveTask(task)
                _errorMessage.value = null
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Failed to archive task", e)
                _errorMessage.value = e.localizedMessage ?: "Failed to archive task"
            }
        }
    }

    fun toggleTaskDone(task: Task) {
        val updatedTask = task.copy(done = !task.done)
        updateTask(updatedTask)
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        performSearch()
    }

    fun setSelectedCategory(category: TaskCategory?) {
        _selectedCategory = category
        loadTasks()
    }

    fun setSelectedPriority(priority: TaskPriority?) {
        _selectedPriority = priority
        loadTasks()
    }

    fun toggleShowArchived() {
        showArchived = !showArchived
        loadTasks()
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun performSearch() {
        if (searchQuery.isBlank()) {
            loadTasks()
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true
                val searchResults = repository.searchTasks(searchQuery)
                _tasks.clear()
                _tasks.addAll(searchResults)
                _isLoading.value = false
                _errorMessage.value = null
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Failed to search tasks", e)
                _errorMessage.value = e.localizedMessage ?: "Failed to search tasks"
                _isLoading.value = false
            }
        }
    }

    fun getTasksByStatus(): Map<String, List<Task>> {
        return mapOf(
            "Pending" to tasks.filter { !it.done && !it.isArchived },
            "Completed" to tasks.filter { it.done && !it.isArchived },
            "Archived" to tasks.filter { it.isArchived }
        )
    }
}
