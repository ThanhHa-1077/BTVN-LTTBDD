package com.example.uthtodo.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.*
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
import com.example.uthtodo.model.AppFontSize
import com.example.uthtodo.model.AppThemeMode
import com.example.uthtodo.model.AppearanceOptions
import com.example.uthtodo.model.AuthType
import com.example.uthtodo.model.TodoAppState
import com.example.uthtodo.model.scaledSp

private enum class MainTab(
    val label: String,
    val icon: ImageVector
) {
    HOME("Trang chủ", Icons.Rounded.Home),
    TASKS("Danh sách", Icons.AutoMirrored.Rounded.FormatListBulleted),
    NOTIFICATIONS("Thông báo", Icons.Rounded.Notifications),
    SETTINGS("Cài đặt", Icons.Rounded.Settings)
}

@Composable
fun MainScreen(
    appState: TodoAppState,
    onOpenProfile: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val primary = appState.selectedPalette.primary
    val softBg = appState.selectedPalette.softBg

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var showAddDialog by remember { mutableStateOf(false) }
    var isNotificationEmpty by remember { mutableStateOf(false) }

    LaunchedEffect(appState.authType) {
        if (appState.authType == AuthType.GOOGLE) {
            appState.startObservingTasks()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            appState.stopObservingTasks()
        }
    }

    Scaffold(
        containerColor = appState.screenBackgroundColor,
        bottomBar = {
            CenterPlusBottomBar(
                selectedTab = selectedTab,
                primaryColor = primary,
                softBgColor = softBg,
                isDarkMode = appState.isDarkMode,
                fontSize = appState.fontSize,
                hasUnreadNotifications = !isNotificationEmpty,
                onSelectTab = { selectedTab = it },
                onAddClick = { showAddDialog = true }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(appState.screenBackgroundColor)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                MainTab.HOME -> {
                    HomeScreen(
                        appState = appState,
                        hasNotifications = !isNotificationEmpty,
                        onOpenNotifications = { selectedTab = MainTab.NOTIFICATIONS },
                        onOpenProfile = onOpenProfile,
                        onSeeAllTasks = { selectedTab = MainTab.TASKS }
                    )
                }

                MainTab.TASKS -> {
                    TaskListTab(
                        appState = appState,
                        onAddClick = { showAddDialog = true }
                    )
                }

                MainTab.NOTIFICATIONS -> {
                    NotificationScreen(
                        appState = appState,
                        onEmptyStateChanged = { isEmpty ->
                            isNotificationEmpty = isEmpty
                        },
                        onAddTaskClick = { showAddDialog = true },
                        onOpenReminderSettings = { selectedTab = MainTab.SETTINGS }
                    )
                }

                MainTab.SETTINGS -> {
                    SettingsTab(
                        appState = appState,
                        onOpenProfile = onOpenProfile,
                        onLogout = {
                            appState.logout()
                            onLogout()
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskScreen(
            appState = appState,
            onDismiss = { showAddDialog = false },
            onSave = { title, _, category, _, timeLabel, _, _, isToday ->
                appState.addTask(
                    title = title,
                    category = category,
                    timeLabel = timeLabel,
                    isToday = isToday
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun CenterPlusBottomBar(
    selectedTab: MainTab,
    primaryColor: Color,
    softBgColor: Color,
    isDarkMode: Boolean,
    fontSize: AppFontSize,
    hasUnreadNotifications: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onAddClick: () -> Unit
) {
    val barColor = if (isDarkMode) Color(0xFF1E293B) else Color.White
    val activeSoftBg = if (isDarkMode) primaryColor.copy(alpha = 0.22f) else softBgColor

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = barColor,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTabItem(
                tab = MainTab.HOME,
                selected = selectedTab == MainTab.HOME,
                primaryColor = primaryColor,
                softBgColor = activeSoftBg,
                isDarkMode = isDarkMode,
                fontSize = fontSize,
                showBadge = false,
                onClick = { onSelectTab(MainTab.HOME) },
                modifier = Modifier.weight(1f)
            )

            BottomNavTabItem(
                tab = MainTab.TASKS,
                selected = selectedTab == MainTab.TASKS,
                primaryColor = primaryColor,
                softBgColor = activeSoftBg,
                isDarkMode = isDarkMode,
                fontSize = fontSize,
                showBadge = false,
                onClick = { onSelectTab(MainTab.TASKS) },
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    onClick = onAddClick,
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = primaryColor,
                    contentColor = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Thêm công việc"
                        )
                    }
                }
            }

            BottomNavTabItem(
                tab = MainTab.NOTIFICATIONS,
                selected = selectedTab == MainTab.NOTIFICATIONS,
                primaryColor = primaryColor,
                softBgColor = activeSoftBg,
                isDarkMode = isDarkMode,
                fontSize = fontSize,
                showBadge = hasUnreadNotifications,
                onClick = { onSelectTab(MainTab.NOTIFICATIONS) },
                modifier = Modifier.weight(1f)
            )

            BottomNavTabItem(
                tab = MainTab.SETTINGS,
                selected = selectedTab == MainTab.SETTINGS,
                primaryColor = primaryColor,
                softBgColor = activeSoftBg,
                isDarkMode = isDarkMode,
                fontSize = fontSize,
                showBadge = false,
                onClick = { onSelectTab(MainTab.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    tab: MainTab,
    selected: Boolean,
    primaryColor: Color,
    softBgColor: Color,
    isDarkMode: Boolean,
    fontSize: AppFontSize,
    showBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unselectedColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF6B7280)
    val contentColor = if (selected) primaryColor else unselectedColor

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = if (selected) {
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(softBgColor)
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            } else {
                Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            },
            contentAlignment = Alignment.Center
        ) {
            BadgedBox(
                badge = {
                    if (showBadge) {
                        Badge(containerColor = Color(0xFFEF4444))
                    }
                }
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = contentColor
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.label,
            fontSize = scaledSp(11f, fontSize),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AddTaskDialog(
    appState: TodoAppState,
    primaryColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String, timeLabel: String, isToday: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Học tập") }
    var timeLabel by remember { mutableStateOf("08:00") }
    var isToday by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appState.surfaceCardColor,
        titleContentColor = appState.primaryTextColor,
        textContentColor = appState.primaryTextColor,
        title = {
            Text(
                text = "Thêm công việc mới",
                fontWeight = FontWeight.Bold,
                fontSize = scaledSp(18f, appState.fontSize)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên công việc", fontSize = scaledSp(12f, appState.fontSize)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Học tập", "Cuộc sống").forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item, fontSize = scaledSp(12f, appState.fontSize)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primaryColor.copy(alpha = 0.14f),
                                selectedLabelColor = primaryColor
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Giờ (VD: 14:30)", fontSize = scaledSp(12f, appState.fontSize)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Việc hôm nay", fontSize = scaledSp(14f, appState.fontSize))
                    Switch(checked = isToday, onCheckedChange = { isToday = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, category, timeLabel, isToday)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Text("Lưu", fontSize = scaledSp(13f, appState.fontSize))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", fontSize = scaledSp(13f, appState.fontSize))
            }
        }
    )
}

@Composable
private fun TaskListTab(
    appState: TodoAppState,
    onAddClick: () -> Unit,
    onTaskClick: (com.example.uthtodo.model.TodoTask) -> Unit = {}
) {
    val primary = appState.selectedPalette.primary
    val softBg = if (appState.isDarkMode) primary.copy(alpha = 0.2f) else appState.selectedPalette.softBg
    val bgColor = appState.screenBackgroundColor
    val cardColor = appState.surfaceCardColor
    val textColor = appState.primaryTextColor
    val mutedColor = appState.secondaryTextColor
    val fontSize = appState.fontSize
    val borderColor = if (appState.isDarkMode) Color(0xFF334155) else Color(0xFFE5E7EB)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tất cả") }

    val categories = listOf("Tất cả", "Học tập", "Cuộc sống")

    val filteredTasks = remember(appState.tasks.toList(), searchQuery, selectedCategory) {
        appState.tasks.filter { task ->
            val matchCat = selectedCategory == "Tất cả" || task.category.equals(selectedCategory, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() || task.title.contains(searchQuery.trim(), ignoreCase = true)
            matchCat && matchQuery
        }
    }

    val pendingTasks = filteredTasks.filter { !it.isCompleted }
    val completedTasks = filteredTasks.filter { it.isCompleted }
    val remainingAllCount = appState.tasks.count { !it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: Danh sách + số việc chưa xong
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Danh sách",
                fontSize = scaledSp(20f, fontSize),
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = "$remainingAllCount việc chưa xong",
                fontSize = scaledSp(12f, fontSize),
                color = mutedColor
            )
        }

        // Ô tìm kiếm công việc
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Tìm công việc",
                    fontSize = scaledSp(13f, fontSize),
                    color = mutedColor
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = mutedColor
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Xóa tìm kiếm",
                            tint = mutedColor
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = cardColor,
                unfocusedContainerColor = cardColor,
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedBorderColor = primary,
                unfocusedBorderColor = borderColor
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Bộ lọc nhóm: Tất cả | Học tập | Cuộc sống
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) primary else cardColor,
                    border = BorderStroke(1.dp, if (isSelected) primary else borderColor),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            fontSize = scaledSp(12f, fontSize),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else textColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (filteredTasks.isEmpty()) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Không có công việc phù hợp",
                        fontSize = scaledSp(14f, fontSize),
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                    Button(
                        onClick = onAddClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primary)
                    ) {
                        Text("+ Thêm việc mới", fontSize = scaledSp(13f, fontSize))
                    }
                }
            }
        } else {
            // Nhóm CẦN LÀM
            if (pendingTasks.isNotEmpty()) {
                Text(
                    text = "CẦN LÀM (${pendingTasks.size})",
                    fontSize = scaledSp(11f, fontSize),
                    fontWeight = FontWeight.Bold,
                    color = mutedColor
                )
                pendingTasks.forEach { task ->
                    TaskFlowItemCard(
                        task = task,
                        primaryColor = primary,
                        softBgColor = softBg,
                        cardColor = cardColor,
                        borderColor = borderColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        fontSize = fontSize,
                        onToggle = { appState.toggleTaskCompleted(task) },
                        onClick = { onTaskClick(task) }
                    )
                }
            }

            // Nhóm ĐÃ XONG
            if (completedTasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ĐÃ XONG (${completedTasks.size})",
                    fontSize = scaledSp(11f, fontSize),
                    fontWeight = FontWeight.Bold,
                    color = mutedColor
                )
                completedTasks.forEach { task ->
                    TaskFlowItemCard(
                        task = task,
                        primaryColor = primary,
                        softBgColor = softBg,
                        cardColor = cardColor,
                        borderColor = borderColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        fontSize = fontSize,
                        onToggle = { appState.toggleTaskCompleted(task) },
                        onClick = { onTaskClick(task) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskFlowItemCard(
    task: com.example.uthtodo.model.TodoTask,
    primaryColor: Color,
    softBgColor: Color,
    cardColor: Color,
    borderColor: Color,
    textColor: Color,
    mutedColor: Color,
    fontSize: com.example.uthtodo.model.AppFontSize,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val dayText = if (task.isToday) "Hôm nay" else "Lịch khác"

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (task.isCompleted) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = if (task.isCompleted) primaryColor else mutedColor
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = scaledSp(14f, fontSize),
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.isCompleted) mutedColor else textColor,
                    textDecoration = if (task.isCompleted) {
                        androidx.compose.ui.text.style.TextDecoration.LineThrough
                    } else {
                        androidx.compose.ui.text.style.TextDecoration.None
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = softBgColor
                    ) {
                        Text(
                            text = task.category,
                            fontSize = scaledSp(11f, fontSize),
                            fontWeight = FontWeight.Medium,
                            color = primaryColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "$dayText • ${task.timeLabel}",
                        fontSize = scaledSp(11f, fontSize),
                        color = mutedColor
                    )
                }
            }
        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsTab(
    appState: TodoAppState,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val primary = appState.selectedPalette.primary
    val textColor = appState.primaryTextColor
    val mutedText = appState.secondaryTextColor
    val cardBg = appState.surfaceCardColor
    val fontSize = appState.fontSize

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appState.screenBackgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Cài đặt",
            fontSize = scaledSp(20f, fontSize),
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Chế độ sáng / tối",
                    fontSize = scaledSp(14f, fontSize),
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val isSelected = appState.themeMode == mode
                        FilterChip(
                            selected = isSelected,
                            onClick = { appState.updateDarkMode(mode == AppThemeMode.DARK) },
                            label = {
                                Text(
                                    text = mode.label,
                                    fontSize = scaledSp(12f, fontSize),
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (mode == AppThemeMode.LIGHT) {
                                        Icons.Rounded.LightMode
                                    } else {
                                        Icons.Rounded.DarkMode
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.16f),
                                selectedLabelColor = primary,
                                selectedLeadingIconColor = primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Cỡ chữ",
                    fontSize = scaledSp(14f, fontSize),
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppFontSize.entries.forEach { option ->
                        val isSelected = appState.fontSize == option
                        FilterChip(
                            selected = isSelected,
                            onClick = { appState.updateFontSize(option) },
                            label = {
                                Text(
                                    text = option.label,
                                    fontSize = scaledSp(12f, fontSize),
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.16f),
                                selectedLabelColor = primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Màu nền ứng dụng",
                    fontSize = scaledSp(14f, fontSize),
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppearanceOptions.backgrounds.forEach { bg ->
                        val isSelected = appState.selectedBackground == bg
                        val swatchColor = if (appState.isDarkMode) bg.darkColor else bg.lightColor
                        Surface(
                            onClick = { appState.updateBackground(bg) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) primary.copy(alpha = 0.12f) else Color.Transparent,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) primary else Color(0xFFCBD5E1)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(swatchColor)
                                )
                                Text(
                                    text = bg.name,
                                    fontSize = scaledSp(12f, fontSize),
                                    color = textColor
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Màu chữ ứng dụng",
                    fontSize = scaledSp(14f, fontSize),
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppearanceOptions.textColors.forEach { tc ->
                        val isSelected = appState.selectedTextColor == tc
                        val swatchColor = if (appState.isDarkMode) tc.darkColor else tc.lightColor
                        Surface(
                            onClick = { appState.updateTextColor(tc) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) primary.copy(alpha = 0.12f) else Color.Transparent,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) primary else Color(0xFFCBD5E1)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(swatchColor)
                                )
                                Text(
                                    text = tc.name,
                                    fontSize = scaledSp(12f, fontSize),
                                    color = swatchColor,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Tài khoản: ${appState.userEmail}",
            fontSize = scaledSp(13f, fontSize),
            color = mutedText
        )

        OutlinedButton(
            onClick = onOpenProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Xem hồ sơ & thống kê",
                fontSize = scaledSp(13f, fontSize),
                color = textColor
            )
        }

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Đăng xuất",
                fontSize = scaledSp(13f, fontSize),
                color = Color.White
            )
        }
    }
}