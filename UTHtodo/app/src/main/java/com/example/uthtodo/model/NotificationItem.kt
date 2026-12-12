package com.example.uthtodo.model

enum class NotificationKind {
    UPCOMING, OVERDUE, COMPLETED, REMINDER
}

data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeText: String,
    val kind: NotificationKind,
    val isUnread: Boolean = true
)