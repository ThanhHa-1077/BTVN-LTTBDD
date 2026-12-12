package com.example.uthtodo.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.uthtodo.model.AppFontSize
import com.example.uthtodo.model.TodoAppState
import com.example.uthtodo.model.TodoTask
import com.example.uthtodo.model.scaledSp

@Composable
fun HomeScreen(
    appState: TodoAppState,
    modifier: Modifier = Modifier,
    hasNotifications: Boolean = false,
    onOpenNotifications: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onSeeAllTasks: () -> Unit = {}
) {
    val context = LocalContext.current
    val primary = appState.selectedPalette.primary
    val softBg = if (appState.isDarkMode) primary.copy(alpha = 0.2f) else appState.selectedPalette.softBg
    val bgColor = appState.screenBackgroundColor
    val cardColor = appState.surfaceCardColor
    val textColor = appState.primaryTextColor
    val mutedColor = appState.secondaryTextColor
    val fontSize = appState.fontSize
    val borderColor = if (appState.isDarkMode) Color(0xFF334155) else Color(0xFFE5E7EB)

    LaunchedEffect(appState.errorMessage) {
        val err = appState.errorMessage
        if (err != null) {
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
            appState.errorMessage = null
        }
    }

    val todayTasks = appState.tasks.filter { it.isToday }
    val completedCount = todayTasks.count { it.isCompleted }
    val totalCount = todayTasks.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val percentText = "${(progress * 100).toInt()}%"

    val studyPending = appState.tasks.count { it.category == "Học tập" && !it.isCompleted }
    val lifePending = appState.tasks.count { it.category == "Cuộc sống" && !it.isCompleted }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header chào mừng & mở hồ sơ
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenProfile)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(softBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = appState.userName.take(2).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = primary,
                            fontSize = scaledSp(14f, fontSize)
                        )
                    }
                    Column {
                        Text(
                            text = "Thứ Hai, 7 tháng 12",
                            fontSize = scaledSp(12f, fontSize),
                            color = mutedColor
                        )
                        Text(
                            text = "Chào ${appState.userName}!",
                            fontSize = scaledSp(20f, fontSize),
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(cardColor)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = "Thông báo",
                            tint = textColor
                        )
                    }
                    if (hasNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                    }
                }
            }
        }

        // Thẻ tiến độ hôm nay
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Tiến độ hôm nay",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = scaledSp(13f, fontSize)
                        )
                        Text(
                            text = "$completedCount/$totalCount việc",
                            color = Color.White,
                            fontSize = scaledSp(24f, fontSize),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (totalCount == 0) {
                                "Chưa có công việc nào hôm nay"
                            } else if (completedCount == totalCount) {
                                "Tuyệt vời! Bạn đã hoàn thành hết việc hôm nay"
                            } else {
                                "Đã hơn nửa chặng, cố lên!"
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = scaledSp(12f, fontSize)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(64.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(64.dp),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 6.dp
                        )
                        Text(
                            text = percentText,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = scaledSp(13f, fontSize)
                        )
                    }
                }
            }
        }

        // 2 thẻ danh mục: Học tập & Cuộc sống
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategorySummaryCard(
                    title = "Học tập",
                    subtitle = "$studyPending việc còn lại",
                    badgeBg = if (appState.isDarkMode) Color(0xFF2563EB).copy(alpha = 0.2f) else Color(0xFFEFF6FF),
                    iconTint = Color(0xFF2563EB),
                    cardColor = cardColor,
                    borderColor = borderColor,
                    textColor = textColor,
                    mutedColor = mutedColor,
                    fontSize = fontSize,
                    isStudy = true,
                    modifier = Modifier.weight(1f),
                    onClick = onSeeAllTasks
                )
                CategorySummaryCard(
                    title = "Cuộc sống",
                    subtitle = "$lifePending việc còn lại",
                    badgeBg = if (appState.isDarkMode) Color(0xFF059669).copy(alpha = 0.2f) else Color(0xFFECFDF5),
                    iconTint = Color(0xFF059669),
                    cardColor = cardColor,
                    borderColor = borderColor,
                    textColor = textColor,
                    mutedColor = mutedColor,
                    fontSize = fontSize,
                    isStudy = false,
                    modifier = Modifier.weight(1f),
                    onClick = onSeeAllTasks
                )
            }
        }

        // Tiêu đề "Việc hôm nay"
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Việc hôm nay",
                    fontSize = scaledSp(18f, fontSize),
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                TextButton(onClick = onSeeAllTasks) {
                    Text(
                        text = "Xem tất cả",
                        color = primary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = scaledSp(13f, fontSize)
                    )
                }
            }
        }

        // Danh sách việc hôm nay
        if (todayTasks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hôm nay chưa có công việc nào. Nhấn + để thêm mới!",
                        modifier = Modifier.padding(18.dp),
                        color = mutedColor,
                        fontSize = scaledSp(14f, fontSize)
                    )
                }
            }
        } else {
            items(
                items = todayTasks,
                key = { task -> task.id.ifBlank { task.hashCode().toString() } }
            ) { task ->
                TaskRowItem(
                    task = task,
                    primaryColor = primary,
                    cardColor = cardColor,
                    borderColor = borderColor,
                    textColor = textColor,
                    mutedColor = mutedColor,
                    fontSize = fontSize,
                    isDarkMode = appState.isDarkMode,
                    onToggle = { appState.toggleTaskCompleted(task) }
                )
            }
        }
    }
}

@Composable
private fun CategorySummaryCard(
    title: String,
    subtitle: String,
    badgeBg: Color,
    iconTint: Color,
    cardColor: Color,
    borderColor: Color,
    textColor: Color,
    mutedColor: Color,
    fontSize: AppFontSize,
    isStudy: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isStudy) Icons.Rounded.MenuBook else Icons.Rounded.Home,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = scaledSp(15f, fontSize),
                color = textColor
            )
            Text(
                text = subtitle,
                fontSize = scaledSp(12f, fontSize),
                color = mutedColor
            )
        }
    }
}

@Composable
private fun TaskRowItem(
    task: TodoTask,
    primaryColor: Color,
    cardColor: Color,
    borderColor: Color,
    textColor: Color,
    mutedColor: Color,
    fontSize: AppFontSize,
    isDarkMode: Boolean,
    onToggle: () -> Unit
) {
    val uncheckedCircleBg = if (isDarkMode) Color(0xFF334155) else Color(0xFFF3F4F6)
    val completedTitleColor = if (isDarkMode) Color(0xFF64748B) else Color(0xFF9CA3AF)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (task.isCompleted) primaryColor else uncheckedCircleBg)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Đã hoàn thành",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = task.title,
                    fontSize = scaledSp(15f, fontSize),
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.isCompleted) completedTitleColor else textColor,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = task.category,
                        fontSize = scaledSp(12f, fontSize),
                        color = primaryColor,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = task.timeLabel,
                        fontSize = scaledSp(12f, fontSize),
                        color = mutedColor
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = mutedColor
            )
        }
    }
}