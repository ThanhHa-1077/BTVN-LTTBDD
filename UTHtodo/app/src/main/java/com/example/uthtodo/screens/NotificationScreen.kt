package com.example.uthtodo.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthtodo.model.AppFontSize
import com.example.uthtodo.model.NotificationItem
import com.example.uthtodo.model.NotificationKind
import com.example.uthtodo.model.TodoAppState
import com.example.uthtodo.model.scaledSp
import com.example.uthtodo.viewmodel.NotificationViewModel

@Composable
fun NotificationScreen(
    appState: TodoAppState,
    modifier: Modifier = Modifier,
    onEmptyStateChanged: (Boolean) -> Unit = {},
    onAddTaskClick: () -> Unit = {},
    onOpenReminderSettings: () -> Unit = {},
    viewModel: NotificationViewModel = viewModel()
) {
    val notifications by viewModel.notifications.collectAsState()

    val primary = appState.selectedPalette.primary
    val softBg = appState.selectedPalette.softBg
    val bgColor = appState.screenBackgroundColor
    val cardColor = appState.surfaceCardColor
    val textColor = appState.primaryTextColor
    val mutedColor = appState.secondaryTextColor
    val fontSize = appState.fontSize
    val isDark = appState.isDarkMode

    val borderColor = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)

    LaunchedEffect(Unit) {
        viewModel.startClearAfter10Seconds()
    }

    LaunchedEffect(notifications.isEmpty()) {
        onEmptyStateChanged(notifications.isEmpty())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Thông báo",
                fontSize = scaledSp(20f, fontSize),
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            if (notifications.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.markAllRead() },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Đánh dấu đã đọc",
                        fontSize = scaledSp(12f, fontSize),
                        fontWeight = FontWeight.Medium,
                        color = primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (notifications.isEmpty()) {
            EmptyNotificationContent(
                primaryColor = primary,
                softBgColor = if (isDark) primary.copy(alpha = 0.2f) else softBg,
                cardColor = cardColor,
                textColor = textColor,
                mutedColor = mutedColor,
                fontSize = fontSize,
                onAddTaskClick = onAddTaskClick,
                onOpenReminderSettings = onOpenReminderSettings
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { item ->
                    NotificationRowCard(
                        item = item,
                        primaryColor = primary,
                        cardColor = cardColor,
                        borderColor = borderColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        fontSize = fontSize,
                        isDarkMode = isDark
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationRowCard(
    item: NotificationItem,
    primaryColor: Color,
    cardColor: Color,
    borderColor: Color,
    textColor: Color,
    mutedColor: Color,
    fontSize: AppFontSize,
    isDarkMode: Boolean
) {
    val (icon, iconTint, iconBg) = when (item.kind) {
        NotificationKind.UPCOMING -> Triple(
            Icons.Rounded.Schedule,
            primaryColor,
            if (isDarkMode) primaryColor.copy(alpha = 0.2f) else Color(0xFFEFF6FF)
        )
        NotificationKind.OVERDUE -> Triple(
            Icons.Rounded.WarningAmber,
            Color(0xFFEA580C),
            if (isDarkMode) Color(0xFFEA580C).copy(alpha = 0.2f) else Color(0xFFFFF7ED)
        )
        NotificationKind.COMPLETED -> Triple(
            Icons.Rounded.CheckCircle,
            Color(0xFF16A34A),
            if (isDarkMode) Color(0xFF16A34A).copy(alpha = 0.2f) else Color(0xFFF0FDF4)
        )
        NotificationKind.REMINDER -> Triple(
            Icons.Rounded.Alarm,
            primaryColor,
            if (isDarkMode) primaryColor.copy(alpha = 0.2f) else Color(0xFFEFF6FF)
        )
        else -> Triple(
            Icons.Rounded.Notifications,
            primaryColor,
            if (isDarkMode) primaryColor.copy(alpha = 0.2f) else Color(0xFFEFF6FF)
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        fontSize = scaledSp(14f, fontSize),
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.timeText,
                            fontSize = scaledSp(11f, fontSize),
                            color = mutedColor
                        )
                        if (item.isUnread) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(primaryColor, CircleShape)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = item.subtitle,
                    fontSize = scaledSp(12f, fontSize),
                    lineHeight = scaledSp(17f, fontSize),
                    color = mutedColor
                )
            }
        }
    }
}

@Composable
private fun EmptyNotificationContent(
    primaryColor: Color,
    softBgColor: Color,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    fontSize: AppFontSize,
    onAddTaskClick: () -> Unit,
    onOpenReminderSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(softBgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsNone,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(38.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .background(Color(0xFF16A34A), CircleShape)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = cardColor,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Chưa có thông báo nào",
            fontSize = scaledSp(17f, fontSize),
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Khi có việc sắp đến hạn, quá hạn hoặc lời nhắc, bạn sẽ thấy chúng ở đây.",
            fontSize = scaledSp(12f, fontSize),
            lineHeight = scaledSp(18f, fontSize),
            color = mutedColor,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onAddTaskClick,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Thêm việc cần làm",
                fontSize = scaledSp(13f, fontSize),
                fontWeight = FontWeight.Medium
            )
        }

        TextButton(onClick = onOpenReminderSettings) {
            Text(
                text = "Cài đặt nhắc việc",
                fontSize = scaledSp(12f, fontSize),
                color = primaryColor
            )
        }
    }
}