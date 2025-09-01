package com.mohsin.dailytaskmanager

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.Timestamp
import com.mohsin.dailytaskmanager.data.TaskRepository
import com.mohsin.dailytaskmanager.dataclass.Task
import com.mohsin.dailytaskmanager.dataclass.TaskCategory
import com.mohsin.dailytaskmanager.dataclass.TaskPriority
import com.mohsin.dailytaskmanager.models.TaskViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.*
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class TaskViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockRepository: TaskRepository

    private lateinit var viewModel: TaskViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        
        // Setup repository mock to return empty listener by default
        whenever(mockRepository.listenToTasks(any(), any(), any(), any(), any())).thenReturn(null)
        
        viewModel = TaskViewModel(mockRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addTask should call repository addTask with correct parameters`() = runTest {
        // Given
        val title = "Test Task"
        val description = "Test Description"
        val priority = TaskPriority.HIGH
        val category = TaskCategory.WORK
        val tags = listOf("tag1", "tag2")

        // When
        viewModel.addTask(title, description, priority, category, tags = tags)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(mockRepository).addTask(argThat<Task> { task ->
            task.title == title &&
            task.description == description &&
            task.priority == priority &&
            task.category == category &&
            task.tags == tags
        })
    }

    @Test
    fun `removeTask should call repository deleteTask`() = runTest {
        // Given
        val task = Task(id = "test-id", title = "Test Task")

        // When
        viewModel.removeTask(task)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(mockRepository).deleteTask(task)
    }

    @Test
    fun `archiveTask should call repository archiveTask`() = runTest {
        // Given
        val task = Task(id = "test-id", title = "Test Task")

        // When
        viewModel.archiveTask(task)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(mockRepository).archiveTask(task)
    }

    @Test
    fun `toggleTaskDone should update task completion status`() = runTest {
        // Given
        val task = Task(id = "test-id", title = "Test Task", done = false)

        // When
        viewModel.toggleTaskDone(task)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(mockRepository).updateTask(argThat<Task> { task -> task.done == true })
    }

    @Test
    fun `updateSearchQuery should update search query and perform search`() = runTest {
        // Given
        val searchQuery = "test query"
        val searchResults = listOf(
            Task(id = "1", title = "Test Task 1"),
            Task(id = "2", title = "Another Test Task")
        )
        
        whenever(mockRepository.searchTasks(searchQuery)).thenReturn(searchResults)

        // When
        viewModel.updateSearchQuery(searchQuery)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(searchQuery, viewModel.searchQuery)
        verify(mockRepository).searchTasks(searchQuery)
    }

    @Test
    fun `setSelectedCategory should update category and reload tasks`() = runTest {
        // Given
        val category = TaskCategory.WORK

        // When
        viewModel.setSelectedCategory(category)

        // Then
        assertEquals(category, viewModel.selectedCategory)
        // Verify that listenToTasks is called with the new category
        verify(mockRepository, atLeast(2)).listenToTasks(
            includeArchived = eq(false),
            category = eq(category),
            priority = eq(null),
            onTasksChanged = any(),
            onError = any()
        )
    }

    @Test
    fun `setSelectedPriority should update priority and reload tasks`() = runTest {
        // Given
        val priority = TaskPriority.HIGH

        // When
        viewModel.setSelectedPriority(priority)

        // Then
        assertEquals(priority, viewModel.selectedPriority)
        // Verify that listenToTasks is called with the new priority
        verify(mockRepository, atLeast(2)).listenToTasks(
            includeArchived = eq(false),
            category = eq(null),
            priority = eq(priority),
            onTasksChanged = any(),
            onError = any()
        )
    }

    @Test
    fun `toggleShowArchived should update archived flag and reload tasks`() = runTest {
        // Given
        val initialShowArchived = viewModel.showArchived

        // When
        viewModel.toggleShowArchived()

        // Then
        assertEquals(!initialShowArchived, viewModel.showArchived)
    }

    @Test
    fun `getTasksByStatus should categorize tasks correctly`() = runTest {
        // Given - Add tasks to the viewModel's task list
        val tasks = listOf(
            Task(id = "1", title = "Pending Task", done = false, isArchived = false),
            Task(id = "2", title = "Completed Task", done = true, isArchived = false),
            Task(id = "3", title = "Archived Task", done = false, isArchived = true)
        )
        
        // Simulate loading tasks by triggering the callback
        whenever(mockRepository.listenToTasks(any(), any(), any(), any(), any())).thenAnswer { invocation ->
            val onTasksChanged = invocation.getArgument<(List<Task>) -> Unit>(3)
            onTasksChanged(tasks)
            null
        }
        
        // Recreate viewModel to trigger the listener
        viewModel = TaskViewModel(mockRepository)

        // When
        val tasksByStatus = viewModel.getTasksByStatus()

        // Then
        assertEquals(1, tasksByStatus["Pending"]?.size)
        assertEquals(1, tasksByStatus["Completed"]?.size)
        assertEquals(1, tasksByStatus["Archived"]?.size)
        assertEquals("Pending Task", tasksByStatus["Pending"]?.first()?.title)
        assertEquals("Completed Task", tasksByStatus["Completed"]?.first()?.title)
        assertEquals("Archived Task", tasksByStatus["Archived"]?.first()?.title)
    }

    @Test
    fun `clearError should reset error message`() = runTest {
        // When
        viewModel.clearError()

        // Then
        assertEquals(null, viewModel.errorMessage.first())
    }

    @Test
    fun `initial loading state should be true`() = runTest {
        // Then
        assertTrue(viewModel.isLoading.first())
    }
}
