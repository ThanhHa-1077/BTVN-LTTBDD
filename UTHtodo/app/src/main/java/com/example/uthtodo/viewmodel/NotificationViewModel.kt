package com.example.uthtodo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.model.NotificationItem
import com.example.uthtodo.model.NotificationKind
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationViewModel : ViewModel() {

    private val initialList = listOf(
        NotificationItem(
            id = "1",
            title = "Sắp đến hạn",
            subtitle = "Ôn chương 3 - Cấu trúc dữ liệu lúc 14:00.",
            timeText = "13:45",
            kind = NotificationKind.UPCOMING,
            isUnread = true
        ),
        NotificationItem(
            id = "2",
            title = "Đã quá hạn",
            subtitle = "Bài đọc tham khảo môn Mạng máy tính chưa xong.",
            timeText = "10:10",
            kind = NotificationKind.OVERDUE,
            isUnread = true
        ),
        NotificationItem(
            id = "3",
            title = "Làm tốt lắm!",
            subtitle = "Bạn đã xong 2 việc trong sáng nay.",
            timeText = "11:30",
            kind = NotificationKind.COMPLETED,
            isUnread = false
        ),
        NotificationItem(
            id = "4",
            title = "Nhắc việc",
            subtitle = "Họp nhóm đồ án trong tuần này.",
            timeText = "Hôm qua",
            kind = NotificationKind.REMINDER,
            isUnread = false
        )
    )

    private val _notifications = MutableStateFlow(initialList)
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private var emptyTimerJob: Job? = null

    fun startClearAfter10Seconds() {
        emptyTimerJob?.cancel()
        emptyTimerJob = viewModelScope.launch {
            delay(10_000L)
            _notifications.value = emptyList()
        }
    }

    fun markAllRead() {
        _notifications.update { list ->
            list.map { it.copy(isUnread = false) }
        }
    }

    fun restoreSample() {
        _notifications.value = initialList
        startClearAfter10Seconds()
    }
}