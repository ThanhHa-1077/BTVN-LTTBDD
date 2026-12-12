package com.example.uthtodo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.uthtodo.data.FirebaseTodoRepository
import com.example.uthtodo.model.TodoTask
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TodoViewModel(
    private val repository: FirebaseTodoRepository = FirebaseTodoRepository()
) : ViewModel() {

    val tasks: StateFlow<List<TodoTask>> = repository.tasks

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var listenerRegistration: ListenerRegistration? = null

    init {
        startObservingTasks()
    }

    fun startObservingTasks() {
        listenerRegistration?.remove()
        _isLoading.value = true
        listenerRegistration = repository.observeTasks(
            onResult = {
                _isLoading.value = false
                _errorMessage.value = null
            },
            onError = { message ->
                _isLoading.value = false
                _errorMessage.value = message
            }
        )
    }

    fun addTask(task: TodoTask, onSuccess: () -> Unit = {}) {
        repository.addTask(
            task = task,
            onSuccess = {
                _errorMessage.value = null
                onSuccess()
            },
            onError = { message ->
                _errorMessage.value = message
            }
        )
    }

    fun toggleTaskCompleted(task: TodoTask, onSuccess: (Boolean) -> Unit = {}) {
        repository.toggleTaskCompleted(
            task = task,
            onSuccess = { newState ->
                _errorMessage.value = null
                onSuccess(newState)
            },
            onError = { message ->
                _errorMessage.value = message
            }
        )
    }

    fun deleteTask(taskId: String) {
        repository.deleteTask(
            taskId = taskId,
            onError = { message ->
                _errorMessage.value = message
            }
        )
    }

    fun signOut() {
        listenerRegistration?.remove()
        listenerRegistration = null
        repository.signOut()
    }

    fun clearError() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        listenerRegistration?.remove()
        listenerRegistration = null
        super.onCleared()
    }
}