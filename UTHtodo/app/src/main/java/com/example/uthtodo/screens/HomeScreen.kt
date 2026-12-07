package com.example.uthtodo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.model.AuthType
import com.example.uthtodo.model.TodoAppState

private data class TodayTaskUi(
    val id: Int,
    val title: String,
    val category: String,
    val time: String,
    val isDone: Boolean
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    appState: TodoAppState,
    hasNotifications: Boolean = true,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val accentColor = appState.accentColor
    val isGuest = appState.authType == AuthType.GUEST
    val displayName = if (isGuest) "Khách ẩn danh" else appState.userName
    val initials = if (isGuest) {
        "KA"
    } else {
        displayName
            .trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "MA" }
    }

    val tasks = remember {
        mutableStateListOf(
            TodayTaskUi(1, "Tập thể dục 30 phút", "Cuộc sống", "06:30", true),
            TodayTaskUi(2, "Nộp bài tập Lập trình di động", "Học tập", "09:00", true),
            TodayTaskUi(3, "Ôn chương 3 - Cấu trúc dữ liệu", "Học tập", "14:00", false),
            TodayTaskUi(4, "Đi chợ mua đồ cho tuần", "Cuộc sống", "17:30", false)
        )
    }

    val doneCount = tasks.count { it.isDone }
    val totalCount = tasks.size.coerceAtLeast(1)
    val progressFraction = doneCount.toFloat() / totalCount
    val progressPercent = (progressFraction * 100).toInt()

    val studyRemaining = tasks.count { it.category == "Học tập" && !it.isDone }
    val lifeRemaining = tasks.count { it.category == "Cuộc sống" && !it.isDone }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Header: Bấm Avatar/Tên mở Hồ sơ; Bấm Chuông mở Thông báo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenProfile() }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(accentColor.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Thứ Ba, 20 tháng 10", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = "Chào $displayName!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                }
            }

            // Chuông thông báo + chấm đỏ khi có thông báo
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable { onOpenNotifications() }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Thông báo",
                        tint = Color(0xFF1F2937),
                        modifier = Modifier.size(22.dp)
                    )
                    if (hasNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 9.dp)
                                .size(8.dp)
                                .background(Color(0xFFEF4444), CircleShape)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Banner Tiến độ hôm nay
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = accentColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tiến độ hôm nay",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$doneCount/$totalCount việc",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (doneCount >= totalCount / 2) {
                            "Đã hơn nửa chặng, cố lên!"
                        } else {
                            "Bắt đầu từng việc nhỏ nhé!"
                        },
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.size(56.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        strokeWidth = 5.dp
                    )
                    Text(
                        text = "$progressPercent%",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2 thẻ danh mục: Học tập (nón tốt nghiệp) & Cuộc sống (ngôi nhà)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryCard(
                modifier = Modifier.weight(1f),
                title = "Học tập",
                subtitle = "$studyRemaining việc còn lại",
                icon = Icons.Outlined.School,
                iconBgColor = accentColor.copy(alpha = 0.12f),
                iconTint = accentColor
            )
            CategoryCard(
                modifier = Modifier.weight(1f),
                title = "Cuộc sống",
                subtitle = "$lifeRemaining việc còn lại",
                icon = Icons.Outlined.Home,
                iconBgColor = Color(0xFFFEF3E7),
                iconTint = Color(0xFFB45309)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Việc hôm nay", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Xem tất cả",
                fontSize = 13.sp,
                color = accentColor,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        tasks.forEachIndexed { index, item ->
            TaskRow(
                title = item.title,
                meta = "${item.category} • ${item.time}",
                isDone = item.isDone,
                accentColor = accentColor,
                onToggle = {
                    val nextDone = !item.isDone
                    tasks[index] = item.copy(isDone = nextDone)
                    // Cập nhật số việc hoàn thành của ngày đầu tuần (index 0) để đồng bộ biểu đồ Hồ sơ
                    val currentDayCount = appState.weeklyCompleted.getOrElse(0) { 0 }
                    if (nextDone) {
                        appState.weeklyCompleted[0] = currentDayCount + 1
                    } else if (currentDayCount > 0) {
                        appState.weeklyCompleted[0] = currentDayCount - 1
                    }
                }
            )
        }
    }
}

@Composable
private fun CategoryCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBgColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF111827)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )
        }
    }
}

@Composable
private fun TaskRow(
    title: String,
    meta: String,
    isDone: Boolean,
    accentColor: Color,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable { onToggle() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isDone) accentColor else Color.Gray
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isDone) Color.Gray else Color(0xFF111827)
                )
                Text(text = meta, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}