package com.example.uthtodo.viewmodel

import com.example.uthtodo.ui.tasks.AddTaskViewModel
import com.example.uthtodo.ui.tasks.HomeViewModel
import com.example.uthtodo.ui.tasks.TaskDetailViewModel
import com.example.uthtodo.ui.tasks.TaskListViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.uthtodo.model.SmartTasksRepository
// TODO: Mở comment và đổi package cho khớp nơi định nghĩa thực tế của 4 ViewModel bên dưới:
// import com.example.uthtodo.ui.tasks.HomeViewModel
// import com.example.uthtodo.ui.tasks.TaskListViewModel
// import com.example.uthtodo.ui.tasks.AddTaskViewModel
// import com.example.uthtodo.ui.tasks.TaskDetailViewModel

class SmartTasksViewModelFactory(
    private val repository: SmartTasksRepository,
    private val taskId: Int? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(repository) as T

            modelClass.isAssignableFrom(TaskListViewModel::class.java) ->
                TaskListViewModel(repository) as T

            modelClass.isAssignableFrom(AddTaskViewModel::class.java) ->
                AddTaskViewModel(repository) as T

            modelClass.isAssignableFrom(TaskDetailViewModel::class.java) -> {
                val id = requireNotNull(taskId) {
                    "taskId is required for TaskDetailViewModel"
                }
                TaskDetailViewModel(id, repository) as T
            }

            else -> throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}"
            )
        }
    }
}