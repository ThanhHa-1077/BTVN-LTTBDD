package com.example.uthtodo.ui.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationItem(
    val id: String,
    val typeLabel: String,
    val message: String,
    val timeText: String,
    val isUnread: Boolean = true
)

data class NotificationUiState(
    val items: List<NotificationItem> = emptyList(),
    val showEmptyView: Boolean = false
)

class NotificationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        NotificationUiState(
            items = listOf(
                NotificationItem(
                    id = "1",
                    typeLabel = "Sắp đến hạn",
                    message = "Ôn chương 3 - Cấu trúc dữ liệu lúc 14:00",
                    timeText = "13:45",
                    isUnread = true
                ),
                NotificationItem(
                    id = "2",
                    typeLabel = "Đã quá hạn",
                    message = "Bài đọc tham khảo môn Mạng máy tính chưa xong",
                    timeText = "10:10",
                    isUnread = true
                ),
                NotificationItem(
                    id = "3",
                    typeLabel = "Làm tốt lắm!",
                    message = "Bạn đã xong 2 việc trong sáng nay",
                    timeText = "11:30",
                    isUnread = false
                ),
                NotificationItem(
                    id = "4",
                    typeLabel = "Nhắc việc",
                    message = "Họp nhóm đồ án trong tuần này",
                    timeText = "Hôm qua",
                    isUnread = false
                )
            ),
            showEmptyView = false
        )
    )
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(10_000L)
            _uiState.value = NotificationUiState(
                items = emptyList(),
                showEmptyView = true
            )
        }
    }

    fun markAllAsRead() {
        _uiState.update { state ->
            state.copy(items = state.items.map { it.copy(isUnread = false) })
        }
    }
}