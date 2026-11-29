
package com.example.b2_btvn_t5

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF395CE5)
private val Background = Color(0xFFF6F5FA)
private val Dark = Color(0xFF22232B)
private val Gray = Color(0xFF858793)
private val LightBlue = Color(0xFFE9EEFF)
private val LightOrange = Color(0xFFFAEBDD)

@Composable
fun LoginScreen(
    loading: Boolean,
    onGoogle: () -> Unit,
    onGuest: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 26.dp)
    ) {
        val screenHeight = maxHeight

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = screenHeight * 0.28f)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(
                        Blue,
                        RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Checklist,
                    contentDescription = "UTH Todo",
                    tint = Color.White,
                    modifier = Modifier.size(37.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "Chào mừng đến với\nUTH Todo",
                fontSize = 26.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Dark
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Đăng nhập để lưu công việc và đồng bộ\n" +
                        "trên mọi thiết bị của bạn.",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Gray
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedButton(
                onClick = onGoogle,
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    Color(0xFFE4E4E9)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                )
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(
                            1.dp,
                            Color.LightGray,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "G",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Blue
                    )
                }

                Spacer(Modifier.width(10.dp))

                Text(
                    if (loading) "Đang đăng nhập..."
                    else "Tiếp tục với Google",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFEDEDF1)
                )

                Text(
                    "hoặc",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    fontSize = 10.sp,
                    color = Gray
                )

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFEDEDF1)
                )
            }

            TextButton(
                onClick = onGuest,
                enabled = !loading
            ) {
                Text(
                    "Dùng thử không cần tài khoản",
                    color = Blue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính\n" +
                        "sách quyền riêng tư của UTH Todo.",
                fontSize = 9.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                color = Gray
            )
        }
    }
}

@Composable
fun HomeScreen(
    tasks: List<TodoTask>,
    selectedTab: Int,
    onProfile: () -> Unit,
    onTabSelected: (Int) -> Unit,
    onToggleTask: (TodoTask) -> Unit
) {
    val completed = tasks.count { it.done }
    val progress = completed.toFloat() / tasks.size.coerceAtLeast(1)

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp,
                modifier = Modifier.height(74.dp)
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    icon = {
                        Icon(
                            Icons.Outlined.Home,
                            contentDescription = "Trang chủ",
                            modifier = Modifier.size(21.dp)
                        )
                    },
                    label = { Text("Trang chủ", fontSize = 9.sp) },
                    colors = navColors()
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = "Danh sách",
                            modifier = Modifier.size(21.dp)
                        )
                    },
                    label = { Text("Danh sách", fontSize = 9.sp) },
                    colors = navColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { onTabSelected(2) },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(49.dp)
                                .background(Blue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = "Thêm",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    },
                    colors = navColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { onTabSelected(3) },
                    icon = {
                        Icon(
                            Icons.Outlined.NotificationsNone,
                            contentDescription = "Thông báo",
                            modifier = Modifier.size(21.dp)
                        )
                    },
                    label = { Text("Thông báo", fontSize = 9.sp) },
                    colors = navColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { onTabSelected(4) },
                    icon = {
                        Icon(
                            Icons.Outlined.Tune,
                            contentDescription = "Cài đặt",
                            modifier = Modifier.size(21.dp)
                        )
                    },
                    label = { Text("Cài đặt", fontSize = 9.sp) },
                    colors = navColors()
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(
                top = 20.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TodoAvatar("MA", 43, onProfile)

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            "Thứ Ba, 20 tháng 10",
                            fontSize = 11.sp,
                            color = Gray
                        )

                        Text(
                            "Chào Minh Anh!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Dark
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(39.dp)
                            .background(Color.White, CircleShape)
                            .clickable { onTabSelected(3) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.NotificationsNone,
                            contentDescription = "Thông báo",
                            tint = Dark,
                            modifier = Modifier.size(21.dp)
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-8).dp, y = 8.dp)
                                .size(6.dp)
                                .background(Color.Red, CircleShape)
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Blue
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Tiến độ hôm nay",
                                color = Color.White.copy(alpha = .85f),
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                "$completed/${tasks.size} việc",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                "Đã hơn nửa chặng, cố lên!",
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier.size(65.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxSize(),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = .28f),
                                strokeWidth = 6.dp
                            )

                            Text(
                                "${(progress * 100).toInt()}%",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategoryCard(
                        "Học tập",
                        "2 việc còn lại",
                        true,
                        Modifier.weight(1f)
                    )

                    CategoryCard(
                        "Cuộc sống",
                        "2 việc còn lại",
                        false,
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Việc hôm nay",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Dark
                    )

                    Text(
                        "Xem tất cả",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Blue,
                        modifier = Modifier.clickable {
                            onTabSelected(1)
                        }
                    )
                }
            }

            items(tasks, key = { it.id }) { task ->
                TaskCard(task, onToggleTask)
            }
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = Blue,
    selectedTextColor = Blue,
    unselectedIconColor = Color(0xFF777985),
    unselectedTextColor = Color(0xFF777985),
    indicatorColor = Color.Transparent
)

@Composable
private fun TodoAvatar(
    initials: String,
    size: Int,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(LightBlue, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials,
            color = Blue,
            fontSize = (size * .35f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CategoryCard(
    title: String,
    subtitle: String,
    study: Boolean,
    modifier: Modifier
) {
    Card(
        modifier = modifier.height(107.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(31.dp)
                    .background(
                        if (study) LightBlue else LightOrange,
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (study) Icons.Outlined.School
                    else Icons.Outlined.Home,
                    contentDescription = null,
                    tint = if (study) Blue
                    else Color(0xFFB7804E),
                    modifier = Modifier.size(19.dp)
                )
            }

            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )

            Text(
                subtitle,
                fontSize = 10.sp,
                color = Gray
            )
        }
    }
}

@Composable
private fun TaskCard(
    task: TodoTask,
    onToggle: (TodoTask) -> Unit
) {
    Card(
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 57.dp)
                .clickable { onToggle(task) }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .then(
                        if (task.done) {
                            Modifier.background(Blue, CircleShape)
                        } else {
                            Modifier.border(
                                1.5.dp,
                                Color(0xFFCBCDD4),
                                CircleShape
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (task.done) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Hoàn thành",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (task.done) Gray else Dark,
                    textDecoration = if (task.done)
                        TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(5.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (task.category == "Học tập")
                                    LightBlue else LightOrange,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(
                                horizontal = 5.dp,
                                vertical = 2.dp
                            )
                    ) {
                        Text(
                            task.category,
                            fontSize = 9.sp,
                            color = if (task.category == "Học tập")
                                Color(0xFF4162AD)
                            else Color(0xFF98693D),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.width(7.dp))

                    Text(
                        task.time,
                        fontSize = 10.sp,
                        color = Gray
                    )
                }
            }

            Icon(
                Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = "Chi tiết",
                tint = Color(0xFFB6B8C0),
                modifier = Modifier.size(13.dp)
            )
        }
    }
}


@Composable
fun ProfileScreen(
    profile: TodoProfile,
    completedCount: Int,
    pendingCount: Int,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        containerColor = Background,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Background)
                    .padding(horizontal = 20.dp, vertical = 15.dp)
            ) {
                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFFB75A52)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Icon(
                        Icons.Outlined.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "Đăng xuất",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onBack),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = Blue,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(4.dp))

                    Text(
                        "Cài đặt",
                        color = Blue,
                        fontSize = 12.sp
                    )
                }

                Text(
                    "Hồ sơ",
                    fontWeight = FontWeight.Bold,
                    color = Dark,
                    fontSize = 15.sp
                )

                Spacer(Modifier.weight(1f))
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val initials = if (profile.name == "Minh Anh") {
                    "MA"
                } else {
                    profile.name
                        .split(" ")
                        .mapNotNull { it.firstOrNull()?.toString() }
                        .takeLast(2)
                        .joinToString("")
                        .uppercase()
                }

                TodoAvatar(initials, 70)

                Spacer(Modifier.height(12.dp))

                Text(
                    profile.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Dark
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    profile.email,
                    fontSize = 11.sp,
                    color = Gray
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    if (profile.isGoogleLinked)
                        "✓ Đã liên kết tài khoản Google"
                    else
                        "Đang sử dụng tài khoản khách",
                    color = if (profile.isGoogleLinked)
                        Color(0xFF38885A)
                    else Gray,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(25.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                ProfileStat("2", "Việc đã xong", Modifier.weight(1f))
                ProfileStat("4", "Đang chờ", Modifier.weight(1f))
                ProfileStat("33%", "Hoàn thành", Modifier.weight(1f))
            }

            Spacer(Modifier.height(19.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Tuần này",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Dark
                        )

                        Text(
                            "Việc xong mỗi ngày",
                            fontSize = 10.sp,
                            color = Gray
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                    WeekChart()
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    modifier: Modifier
) {
    Card(
        modifier = modifier.height(70.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                value,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Dark
            )

            Spacer(Modifier.height(4.dp))

            Text(
                label,
                fontSize = 9.sp,
                color = Gray,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeekChart() {
    val values = listOf(
        .62f, .86f, .13f, .08f, .07f, .05f, .04f
    )
    val labels = listOf(
        "T2", "T3", "T4", "T5", "T6", "T7", "CN"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(103.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, value ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(15.dp)
                        .height((70f * value).dp)
                        .background(
                            when (index) {
                                0 -> Color(0xFFA6B5F3)
                                1 -> Blue
                                else -> Color(0xFFEDEEF4)
                            },
                            RoundedCornerShape(
                                topStart = 4.dp,
                                topEnd = 4.dp
                            )
                        )
                )

                Spacer(Modifier.height(9.dp))

                Text(
                    labels[index],
                    fontSize = 9.sp,
                    color = Gray
                )
            }
        }
    }
}
