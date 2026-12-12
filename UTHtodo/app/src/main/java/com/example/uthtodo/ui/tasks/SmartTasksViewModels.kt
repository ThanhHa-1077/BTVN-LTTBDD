package com.example.uthtodo.ui.tasks

import androidx.lifecycle.ViewModel
import com.example.uthtodo.model.SmartTasksRepository

class HomeViewModel(
    private val repository: SmartTasksRepository
) : ViewModel()

class TaskListViewModel(
    private val repository: SmartTasksRepository
) : ViewModel()

class AddTaskViewModel(
    private val repository: SmartTasksRepository
) : ViewModel()

class TaskDetailViewModel(
    private val taskId: Int,
    private val repository: SmartTasksRepository
) : ViewModel()