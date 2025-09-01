package com.mohsin.dailytaskmanager.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.mohsin.dailytaskmanager.dataclass.Task
import com.mohsin.dailytaskmanager.dataclass.TaskCategory
import com.mohsin.dailytaskmanager.dataclass.TaskPriority
import kotlinx.coroutines.tasks.await

class TaskRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private fun userTasksCollection() =
        firestore.collection("users")
            .document(auth.currentUser?.uid ?: "")
            .collection("tasks")

    suspend fun addTask(task: Task) {
        val user = auth.currentUser ?: return
        val taskId = task.id.ifEmpty { userTasksCollection().document().id }
        val taskWithId = task.copy(
            id = taskId,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        userTasksCollection().document(taskId).set(taskWithId).await()
    }

    suspend fun updateTask(task: Task) {
        val user = auth.currentUser ?: return
        val updatedTask = task.copy(updatedAt = Timestamp.now())
        userTasksCollection().document(task.id).set(updatedTask).await()
    }

    suspend fun deleteTask(task: Task) {
        val user = auth.currentUser ?: return
        userTasksCollection().document(task.id).delete().await()
    }

    suspend fun archiveTask(task: Task) {
        val user = auth.currentUser ?: return
        val archivedTask = task.copy(isArchived = true, updatedAt = Timestamp.now())
        userTasksCollection().document(task.id).set(archivedTask).await()
    }

    fun listenToTasks(
        includeArchived: Boolean = false,
        category: TaskCategory? = null,
        priority: TaskPriority? = null,
        onTasksChanged: (List<Task>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration? {
        val user = auth.currentUser ?: return null
        
        var query: Query = userTasksCollection()
            .whereEqualTo("isArchived", includeArchived)
            .orderBy("createdAt", Query.Direction.DESCENDING)
        
        category?.let {
            query = query.whereEqualTo("category", it.name)
        }
        
        priority?.let {
            query = query.whereEqualTo("priority", it.name)
        }
        
        return query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error)
                return@addSnapshotListener
            }
            val tasks = snapshot?.toObjects(Task::class.java) ?: emptyList()
            onTasksChanged(tasks)
        }
    }

    suspend fun searchTasks(searchQuery: String): List<Task> {
        val user = auth.currentUser ?: return emptyList()
        return try {
            val snapshot = userTasksCollection()
                .whereEqualTo("isArchived", false)
                .get()
                .await()
                
            snapshot.toObjects(Task::class.java)
                .filter { task ->
                    task.title.contains(searchQuery, ignoreCase = true) ||
                    task.description.contains(searchQuery, ignoreCase = true) ||
                    task.tags.any { it.contains(searchQuery, ignoreCase = true) }
                }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
