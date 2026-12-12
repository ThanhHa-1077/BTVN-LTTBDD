package com.example.uthtodo.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.model.TodoAppState
import com.example.uthtodo.model.scaledSp

private enum class DayOption(val label: String, val isTodayDefault: Boolean) {
    TODAY("Hôm nay", true),
    TOMORROW("Ngày mai", false),
    THIS_WEEK("Tuần này", false)
}

private enum class PriorityOption(val label: String) {
    LOW("Thấp"),
    MEDIUM("Vừa"),
    HIGH("Cao")
}

@Composable
fun AddTaskScreen(
    appState: TodoAppState,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        note: String,
        category: String,
        dayLabel: String,
        timeLabel: String,
        remindBefore15Min: Boolean,
        priority: String,
        isToday: Boolean
    ) -> Unit
) {
    val primary = appState.selectedPalette.primary
    val softBg = appState.selectedPalette.softBg
    val bgColor = appState.screenBackgroundColor
    val cardColor = appState.surfaceCardColor
    val textColor = appState.primaryTextColor
    val mutedColor = appState.secondaryTextColor
    val fontSize = appState.fontSize

    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Học tập") }
    var selectedDay by remember { mutableStateOf(DayOption.TODAY) }
    var timeLabel by remember { mutableStateOf("19:00") }
    var remindBefore15Min by remember { mutableStateOf(true) }
    var selectedPriority by remember { mutableStateOf(PriorityOption.MEDIUM) }

    val canSave = title.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar: Hủy | Việc mới | Lưu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardColor)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hủy",
                fontSize = scaledSp(14f, fontSize),
                color = mutedColor,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            )

            Text(
                text = "Việc mới",
                fontSize = scaledSp(16f, fontSize),
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            Text(
                text = "Lưu",
                fontSize = scaledSp(14f, fontSize),
                fontWeight = FontWeight.SemiBold,
                color = if (canSave) primary else mutedColor.copy(alpha = 0.5f),
                modifier = Modifier
                    .clickable(enabled = canSave) {
                        onSave(
                            title.trim(),
                            note.trim(),
                            category,
                            selectedDay.label,
                            timeLabel.trim().ifBlank { "19:00" },
                            remindBefore15Min,
                            selectedPriority.label,
                            selectedDay == DayOption.TODAY
                        )
                    }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            )
        }

        HorizontalDivider(color = Color(0xFFE5E7EB))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tên công việc
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tên công việc",
                    fontSize = scaledSp(12f, fontSize),
                    color = mutedColor
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = {
                        Text(
                            text = "Ví dụ: Ôn chương 4 - Giải thuật",
                            fontSize = scaledSp(13f, fontSize),
                            color = mutedColor.copy(alpha = 0.7f)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Ghi chú (không bắt buộc)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ghi chú",
                    fontSize = scaledSp(12f, fontSize),
                    color = mutedColor
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = {
                        Text(
                            text = "Thêm ghi chú (không bắt buộc)",
                            fontSize = scaledSp(13f, fontSize),
                            color = mutedColor.copy(alpha = 0.7f)
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Nhóm: Học tập | Cuộc sống
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Nhóm",
                    fontSize = scaledSp(12f, fontSize),
                    color = mutedColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Học tập", "Cuộc sống").forEach { item ->
                        val selected = category == item
                        Surface(
                            onClick = { category = item },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) softBg else cardColor,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) primary else Color(0xFFD1D5DB)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item,
                                    fontSize = scaledSp(13f, fontSize),
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) primary else textColor
                                )
                            }
                        }
                    }
                }
            }

            // Ngày: Hôm nay | Ngày mai | Tuần này
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ngày",
                    fontSize = scaledSp(12f, fontSize),
                    color = mutedColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DayOption.entries.forEach { option ->
                        val selected = selectedDay == option
                        Surface(
                            onClick = { selectedDay = option },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) softBg else cardColor,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) primary else Color(0xFFD1D5DB)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.label,
                                    fontSize = scaledSp(12f, fontSize),
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) primary else textColor
                                )
                            }
                        }
                    }
                }
            }

            // Giờ
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = cardColor,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = mutedColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Giờ",
                            fontSize = scaledSp(13f, fontSize),
                            color = textColor
                        )
                    }

                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = scaledSp(13f, fontSize),
                            fontWeight = FontWeight.SemiBold,
                            color = textColor
                        ),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.width(126.dp)
                    )
                }
            }

            // Nhắc tôi (Trước 15 phút) + Switch
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = cardColor,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = mutedColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Nhắc tôi",
                                fontSize = scaledSp(13f, fontSize),
                                fontWeight = FontWeight.Medium,
                                color = textColor
                            )
                            Text(
                                text = "Trước 15 phút",
                                fontSize = scaledSp(11f, fontSize),
                                color = mutedColor
                            )
                        }
                    }

                    Switch(
                        checked = remindBefore15Min,
                        onCheckedChange = { remindBefore15Min = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = primary
                        )
                    )
                }
            }

            // Mức ưu tiên: Thấp | Vừa | Cao
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Mức ưu tiên",
                    fontSize = scaledSp(12f, fontSize),
                    color = mutedColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityOption.entries.forEach { priority ->
                        val selected = selectedPriority == priority
                        Surface(
                            onClick = { selectedPriority = priority },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) softBg else cardColor,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) primary else Color(0xFFD1D5DB)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = priority.label,
                                    fontSize = scaledSp(12f, fontSize),
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) primary else textColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Nút lớn cuối trang: Lưu công việc
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardColor)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = {
                    if (canSave) {
                        onSave(
                            title.trim(),
                            note.trim(),
                            category,
                            selectedDay.label,
                            timeLabel.trim().ifBlank { "19:00" },
                            remindBefore15Min,
                            selectedPriority.label,
                            selectedDay == DayOption.TODAY
                        )
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary,
                    contentColor = Color.White,
                    disabledContainerColor = primary.copy(alpha = 0.35f),
                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Lưu công việc",
                    fontSize = scaledSp(14f, fontSize),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}