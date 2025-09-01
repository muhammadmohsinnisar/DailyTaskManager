package com.mohsin.dailytaskmanager

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.mohsin.dailytaskmanager.data.TaskRepository
import com.mohsin.dailytaskmanager.dataclass.Task
import com.mohsin.dailytaskmanager.dataclass.TaskCategory
import com.mohsin.dailytaskmanager.dataclass.TaskPriority
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.*
import java.util.*

@RunWith(MockitoJUnitRunner::class)
class TaskRepositoryTest {

    @Mock
    private lateinit var mockAuth: FirebaseAuth
    
    @Mock
    private lateinit var mockFirestore: FirebaseFirestore
    
    @Mock
    private lateinit var mockUser: FirebaseUser
    
    @Mock
    private lateinit var mockCollectionRef: CollectionReference
    
    @Mock
    private lateinit var mockDocumentRef: DocumentReference
    
    private lateinit var taskRepository: TaskRepository
    
    private val testUserId = "test-user-id"
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        
        // Setup auth mock
        whenever(mockAuth.currentUser).thenReturn(mockUser)
        whenever(mockUser.uid).thenReturn(testUserId)
        
        // Setup firestore mocks
        whenever(mockFirestore.collection("users")).thenReturn(mockCollectionRef)
        whenever(mockCollectionRef.document(testUserId)).thenReturn(mockDocumentRef)
        whenever(mockDocumentRef.collection("tasks")).thenReturn(mockCollectionRef)
        whenever(mockCollectionRef.document()).thenReturn(mockDocumentRef)
        whenever(mockDocumentRef.id).thenReturn("generated-task-id")
        
        taskRepository = TaskRepository(mockAuth, mockFirestore)
    }
    
    @Test
    fun `addTask should create task with generated ID when task ID is empty`() = runTest {
        // Given
        val task = Task(
            title = "Test Task",
            description = "Test Description",
            priority = TaskPriority.HIGH,
            category = TaskCategory.WORK
        )
        
        // When
        taskRepository.addTask(task)
        
        // Then
        verify(mockDocumentRef).set(argThat<Task> { task ->
            task.id == "generated-task-id" &&
            task.title == "Test Task" &&
            task.description == "Test Description" &&
            task.priority == TaskPriority.HIGH &&
            task.category == TaskCategory.WORK
        })
    }
    
    @Test
    fun `addTask should use existing ID when task has ID`() = runTest {
        // Given
        val existingId = "existing-task-id"
        val task = Task(
            id = existingId,
            title = "Test Task",
            description = "Test Description"
        )
        
        whenever(mockCollectionRef.document(existingId)).thenReturn(mockDocumentRef)
        
        // When
        taskRepository.addTask(task)
        
        // Then
        verify(mockCollectionRef).document(existingId)
        verify(mockDocumentRef).set(argThat<Task> { task -> task.id == existingId })
    }
    
    @Test
    fun `addTask should not execute when user is not authenticated`() = runTest {
        // Given
        whenever(mockAuth.currentUser).thenReturn(null)
        val task = Task(title = "Test Task")
        
        // When
        taskRepository.addTask(task)
        
        // Then
        verify(mockDocumentRef, never()).set(any())
    }
    
    @Test
    fun `updateTask should update existing task with timestamp`() = runTest {
        // Given
        val taskId = "existing-task-id"
        val task = Task(
            id = taskId,
            title = "Updated Task",
            description = "Updated Description",
            done = true
        )
        
        whenever(mockCollectionRef.document(taskId)).thenReturn(mockDocumentRef)
        
        // When
        taskRepository.updateTask(task)
        
        // Then
        verify(mockCollectionRef).document(taskId)
        verify(mockDocumentRef).set(argThat<Task> { task ->
            task.title == "Updated Task" && 
            task.description == "Updated Description" && 
            task.done == true
        })
    }
    
    @Test
    fun `deleteTask should delete task document`() = runTest {
        // Given
        val taskId = "task-to-delete"
        val task = Task(id = taskId, title = "Task to Delete")
        
        whenever(mockCollectionRef.document(taskId)).thenReturn(mockDocumentRef)
        
        // When
        taskRepository.deleteTask(task)
        
        // Then
        verify(mockCollectionRef).document(taskId)
        verify(mockDocumentRef).delete()
    }
    
    @Test
    fun `archiveTask should mark task as archived`() = runTest {
        // Given
        val taskId = "task-to-archive"
        val task = Task(id = taskId, title = "Task to Archive", isArchived = false)
        
        whenever(mockCollectionRef.document(taskId)).thenReturn(mockDocumentRef)
        
        // When
        taskRepository.archiveTask(task)
        
        // Then
        verify(mockCollectionRef).document(taskId)
        verify(mockDocumentRef).set(argThat<Task> { task -> task.isArchived == true })
    }
}
