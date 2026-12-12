package com.example.uthtodo.model

enum class NotificationType {
    UPCOMING, OVERDUE, COMPLETED, REMINDER
}

data class TodoNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val type: NotificationType,
    val isUnread: Boolean = true
)