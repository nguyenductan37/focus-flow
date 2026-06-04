package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Task
import com.example.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    // Filter states
    private val _eisenhowerFilter = MutableStateFlow<Int?>(null)
    val eisenhowerFilter: StateFlow<Int?> = _eisenhowerFilter.asStateFlow()

    private val _energyLevelFilter = MutableStateFlow<String?>(null)
    val energyLevelFilter: StateFlow<String?> = _energyLevelFilter.asStateFlow()

    // Combined live tasks stream matching filters (AND logic, soft delete excluded natively in DAO)
    val tasks: StateFlow<List<Task>> = combine(_eisenhowerFilter, _energyLevelFilter) { q, e ->
        q to e
    }.flatMapLatest { (q, e) ->
        repository.getFilteredTasks(q, e)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Suggestion states (Chunk 2, Chunk 3)
    private val _selectedSuggestionMinutes = MutableStateFlow<Int?>(null)
    val selectedSuggestionMinutes: StateFlow<Int?> = _selectedSuggestionMinutes.asStateFlow()

    private val _suggestions = MutableStateFlow<List<Task>>(emptyList())
    val suggestions: StateFlow<List<Task>> = _suggestions.asStateFlow()

    private val _isLoadingSuggestions = MutableStateFlow(false)
    val isLoadingSuggestions: StateFlow<Boolean> = _isLoadingSuggestions.asStateFlow()

    /**
     * Executes the Quick Suggest search action.
     */
    fun getQuickSuggestions(minutes: Int) {
        viewModelScope.launch {
            _isLoadingSuggestions.value = true
            _selectedSuggestionMinutes.value = minutes
            // Simulate brief, sub-200ms network-like mock speed for satisfying visual loading transition
            delay(150)
            _suggestions.value = repository.getQuickSuggest(minutes)
            _isLoadingSuggestions.value = false
        }
    }

    /**
     * Resets active suggestions state.
     */
    fun clearSuggestions() {
        _selectedSuggestionMinutes.value = null
        _suggestions.value = emptyList()
    }

    /**
     * Adds a new task.
     * Implements Chunk 5 - Auto default assignment: eisenhower_q = 2, energy_level = 'medium'
     */
    fun addTask(
        title: String,
        description: String?,
        durationStr: String,
        eisenhowerQ: Int?,
        energyLevel: String?,
        category: String?
    ): Boolean {
        if (title.isBlank()) return false

        val finalQ = eisenhowerQ ?: 2
        val finalEnergy = energyLevel ?: "medium"
        val duration = durationStr.trim().toIntOrNull()

        val newTask = Task(
            title = title.trim(),
            description = description?.trim()?.ifBlank { null },
            estimatedMin = duration,
            eisenhowerQ = finalQ,
            energyLevel = finalEnergy,
            category = category,
            status = "todo"
        )

        viewModelScope.launch {
            repository.insertTask(newTask)
        }
        return true
    }

    /**
     * Toggles complete status of a task
     */
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val isCompletedNow = task.status != "done"
            val newStatus = if (isCompletedNow) "done" else "todo"
            repository.updateTaskStatus(task.id, newStatus, isCompletedNow)
        }
    }

    /**
     * Deletes a task softly
     */
    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            repository.softDeleteTask(taskId)
        }
    }

    /**
     * Sets filters
     */
    fun setEisenhowerFilter(q: Int?) {
        _eisenhowerFilter.value = q
    }

    fun setEnergyLevelFilter(energy: String?) {
        _energyLevelFilter.value = energy
    }
}

// Custom ViewModel Factory as we don't have DI framework applied
class TaskViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
