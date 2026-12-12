package com.example.uthtodo.model

import com.google.firebase.firestore.PropertyName

data class TodoTask(
    val id: String = "",
    val title: String = "",
    val category: String = "Học tập", // "Học tập" | "Cuộc sống"
    val timeLabel: String = "08:00",
    val isToday: Boolean = true,
    @get:PropertyName("isCompleted")
    @set:PropertyName("isCompleted")
    var isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)