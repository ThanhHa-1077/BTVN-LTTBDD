package com.example.uthtodo.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.model.TodoAppState

private data class NavTab(val label: String, val icon: ImageVector)

@Composable
fun MainScreen(
    appState: TodoAppState,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var hasNotifications by remember { mutableStateOf(true) }

    // Lấy màu chủ đạo động từ TodoAppState (có thể đổi ở trang Cài đặt)
    val accentColor = appState.accentColor

    val tabs = listOf(
        NavTab("Trang chủ", Icons.Outlined.Home),
        NavTab("Danh sách", Icons.Outlined.List),
        NavTab("Thông báo", Icons.Outlined.Notifications),
        NavTab("Cài đặt", Icons.Outlined.Settings)
    )

    Scaffold(
        containerColor = Color(0xFFF8F9FA),
        bottomBar = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    color = Color.White,
                    tonalElevation = 3.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TabItem(
                            tab = tabs[0],
                            selected = selectedIndex == 0,
                            activeColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedIndex = 0 }
                        )
                        TabItem(
                            tab = tabs[1],
                            selected = selectedIndex == 1,
                            activeColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedIndex = 1 }
                        )

                        Spacer(modifier = Modifier.width(64.dp))

                        TabItem(
                            tab = tabs[2],
                            selected = selectedIndex == 2,
                            activeColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedIndex = 2 }
                        )
                        TabItem(
                            tab = tabs[3],
                            selected = selectedIndex == 3,
                            activeColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedIndex = 3 }
                        )
                    }
                }

                FloatingActionButton(
                    onClick = { /* TODO: Mở form/sheet thêm công việc */ },
                    shape = CircleShape,
                    containerColor = accentColor,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-18).dp)
                        .size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Thêm công việc",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selectedIndex) {
            0 -> HomeScreen(
                modifier = modifier,
                appState = appState,
                hasNotifications = hasNotifications,
                onOpenProfile = onOpenProfile,
                onOpenNotifications = { selectedIndex = 2 }
            )
            1 -> TaskListScreen(modifier = modifier)
            2 -> NotificationScreen(
                modifier = modifier,
                onEmptyStateChanged = { isEmpty -> hasNotifications = !isEmpty }
            )
            3 -> SettingsScreen(
                modifier = modifier,
                appState = appState,
                onOpenProfile = onOpenProfile,
                onLogout = onLogout
            )
        }
    }
}

@Composable
private fun TabItem(
    tab: NavTab,
    selected: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentColor = if (selected) activeColor else Color(0xFF6B7280)

    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) activeColor.copy(alpha = 0.14f) else Color.Transparent
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = contentColor,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.label,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            color = contentColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}