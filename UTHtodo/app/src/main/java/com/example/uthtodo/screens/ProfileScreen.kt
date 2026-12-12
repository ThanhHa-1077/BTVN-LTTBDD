package com.example.uthtodo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.model.AuthType
import com.example.uthtodo.model.TodoAppState

@Composable
fun ProfileScreen(
    appState: TodoAppState,
    onBackToSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val accent = appState.selectedPalette.primary
    val isGoogle = appState.authType == AuthType.GOOGLE
    val initials = if (isGoogle) {
        appState.userName
            .trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "MA" }
    } else {
        "KA"
    }

    val dayLabels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    val counts = appState.weeklyCompleted
    val maxCount = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
    val totalCompleted = counts.sum()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Hàng trên cùng: Trái có '< Cài đặt' màu accent; Giữa có chữ 'Hồ sơ'
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onBackToSettings() }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Cài đặt",
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Cài đặt",
                    color = accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "Hồ sơ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Phần nội dung có thể cuộn khi màn hình nhỏ
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Avatar + Tên + Email
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .background(accent.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isGoogle) appState.userName else "Khách ẩn danh",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (isGoogle) appState.userEmail else "Chế độ dùng thử • Không cần tài khoản",
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center
                )

                // Chỉ hiển thị khi khách nhấn Tiếp tục với Google
                if (isGoogle) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFDCFCE7)
                    ) {
                        Text(
                            text = "✓ Đã liên kết tài khoản Google",
                            color = Color(0xFF15803D),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3 thẻ thống kê tổng quan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    value = totalCompleted.toString(),
                    label = "Việc đã xong"
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    value = "2",
                    label = "Đang chờ"
                )
                val rate = ((totalCompleted.toFloat() / (totalCompleted + 2).coerceAtLeast(1)) * 100).toInt()
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    value = "$rate%",
                    label = "Hoàn thành"
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bảng hiệu suất 7 ngày trong tuần (dựa trên số việc hoàn thành từng ngày)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tuần này",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = "Việc xong mỗi ngày",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        dayLabels.forEachIndexed { index, day ->
                            val dayCount = counts.getOrElse(index) { 0 }
                            val ratio = if (dayCount > 0) {
                                (dayCount.toFloat() / maxCount).coerceIn(0.18f, 1f)
                            } else {
                                0.08f
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = dayCount.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (dayCount > 0) accent else Color(0xFF9CA3AF)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height((84 * ratio).dp)
                                        .background(
                                            color = if (dayCount > 0) accent else Color(0xFFE5E7EB),
                                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                        )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = day,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF4B5563)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Nút Đăng xuất / Thoát chế độ dùng thử cố định ở dưới cùng
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                tint = Color(0xFFDC2626)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isGoogle) "Đăng xuất" else "Thoát chế độ dùng thử",
                color = Color(0xFFDC2626),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ProfileStatCard(
    modifier: Modifier,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )
        }
    }
}