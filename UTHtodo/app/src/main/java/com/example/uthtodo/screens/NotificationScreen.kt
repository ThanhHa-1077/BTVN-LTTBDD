package com.example.uthtodo.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotificationScreen(
    modifier: Modifier = Modifier,
    onEmptyStateChanged: (Boolean) -> Unit = {}
) {
    // Danh sách mẫu theo slide Thông báo (sau này chuyển sang ViewModel)
    val notifications = remember { mutableStateListOf("Sắp đến hạn: Ôn chương 3 lúc 14:00") }

    LaunchedEffect(notifications.size) {
        onEmptyStateChanged(notifications.isEmpty())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Thông báo", style = MaterialTheme.typography.titleLarge)

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Chưa có thông báo nào")
            }
        } else {
            notifications.forEach { item ->
                Card {
                    Text(item, modifier = Modifier.padding(14.dp))
                }
            }
            Button(onClick = { notifications.clear() }) {
                Text("Xóa hết / Đánh dấu đã đọc")
            }
        }
    }
}