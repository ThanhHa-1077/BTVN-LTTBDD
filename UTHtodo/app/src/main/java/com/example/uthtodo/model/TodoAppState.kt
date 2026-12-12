package com.example.uthtodo.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.uthtodo.data.FirebaseTodoRepository
import com.google.firebase.firestore.ListenerRegistration

enum class AuthType {
    NONE, GOOGLE, GUEST
}

enum class AppThemePalette(
    val label: String,
    val primary: Color,
    val softBg: Color
) {
    BLUE("Xanh dương", Color(0xFF1A73E8), Color(0xFFE8F0FE)),
    TEAL("Xanh ngọc", Color(0xFF0D9488), Color(0xFFCCFBF1)),
    INDIGO("Chàm", Color(0xFF4F46E5), Color(0xFFE0E7FF)),
    PURPLE("Tím", Color(0xFF7C3AED), Color(0xFFEDE9FE))
}

enum class AppThemeMode(val label: String) {
    LIGHT("Chế độ sáng"),
    DARK("Chế độ tối")
}

enum class AppFontSize(val label: String, val deltaSp: Float) {
    SMALL("Nhỏ", -1.5f),
    NORMAL("Vừa", 0f),
    LARGE("Lớn", 2f)
}

data class BackgroundOption(
    val name: String,
    val lightColor: Color,
    val darkColor: Color
)

data class TextColorOption(
    val name: String,
    val lightColor: Color,
    val darkColor: Color
)

object AppearanceOptions {
    val backgrounds = listOf(
        BackgroundOption("Xám nhạt", Color(0xFFF8FAFC), Color(0xFF0F172A)),
        BackgroundOption("Trắng tinh", Color(0xFFFFFFFF), Color(0xFF111827)),
        BackgroundOption("Xanh dịu", Color(0xFFEFF6FF), Color(0xFF0B192C)),
        BackgroundOption("Kem ấm", Color(0xFFFAF7F2), Color(0xFF1C1917))
    )

    val textColors = listOf(
        TextColorOption("Đen than", Color(0xFF111827), Color(0xFFF9FAFB)),
        TextColorOption("Xanh đậm", Color(0xFF1E3A8A), Color(0xFF93C5FD)),
        TextColorOption("Xám đậm", Color(0xFF374151), Color(0xFFD1D5DB)),
        TextColorOption("Xanh ngọc", Color(0xFF0F766E), Color(0xFF5EEAD4))
    )
}

fun scaledSp(baseSp: Float, fontSize: AppFontSize): TextUnit =
    (baseSp + fontSize.deltaSp).coerceAtLeast(10f).sp

class TodoAppState(
    private val repository: FirebaseTodoRepository = FirebaseTodoRepository()
) {
    var authType by mutableStateOf(AuthType.NONE)
        private set

    var userName by mutableStateOf("Minh Anh")
        private set

    var userEmail by mutableStateOf("minhanh.uth@gmail.com")
        private set

    var selectedPalette by mutableStateOf(AppThemePalette.BLUE)
        private set

    var isDarkMode by mutableStateOf(false)
        private set

    var fontSize by mutableStateOf(AppFontSize.NORMAL)
        private set

    var selectedBackground by mutableStateOf(AppearanceOptions.backgrounds.first())
        private set

    var selectedTextColor by mutableStateOf(AppearanceOptions.textColors.first())
        private set

    val themeMode: AppThemeMode
        get() = if (isDarkMode) AppThemeMode.DARK else AppThemeMode.LIGHT

    val screenBackgroundColor: Color
        get() = if (isDarkMode) selectedBackground.darkColor else selectedBackground.lightColor

    val surfaceCardColor: Color
        get() = if (isDarkMode) Color(0xFF1E293B) else Color.White

    val primaryTextColor: Color
        get() = if (isDarkMode) selectedTextColor.darkColor else selectedTextColor.lightColor

    val secondaryTextColor: Color
        get() = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF6B7280)

    val tasks = mutableStateListOf<TodoTask>()

    var errorMessage by mutableStateOf<String?>(null)

    private var tasksListener: ListenerRegistration? = null

    val completedTodayCount: Int
        get() = tasks.count { it.isToday && it.isCompleted }

    val totalTodayCount: Int
        get() = tasks.count { it.isToday }

    val pendingCount: Int
        get() = tasks.count { !it.isCompleted }

    val weeklyCompleted = mutableStateListOf(3, 5, 4, 6, 2, 4, 3)

    fun startObservingTasks() {
        tasksListener?.remove()
        if (repository.currentUserId == null) return

        tasksListener = repository.observeTasks(
            onResult = { remoteTasks ->
                tasks.clear()
                tasks.addAll(remoteTasks)
            },
            onError = { msg ->
                errorMessage = msg
            }
        )
    }

    fun stopObservingTasks() {
        tasksListener?.remove()
        tasksListener = null
    }

    fun addTask(title: String, category: String, timeLabel: String, isToday: Boolean = true) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return

        if (repository.currentUserId != null) {
            val newTask = TodoTask(
                title = cleanTitle,
                category = category,
                timeLabel = timeLabel.ifBlank { "08:00" },
                isToday = isToday,
                isCompleted = false
            )
            repository.addTask(
                task = newTask,
                onError = { msg -> errorMessage = msg }
            )
        } else {
            tasks.add(
                0,
                TodoTask(
                    id = "local_${System.currentTimeMillis()}",
                    title = cleanTitle,
                    category = category,
                    timeLabel = timeLabel.ifBlank { "08:00" },
                    isToday = isToday,
                    isCompleted = false
                )
            )
        }
    }

    fun toggleTaskCompleted(task: TodoTask) {
        val index = tasks.indexOfFirst { it.id == task.id && (it.id.isNotBlank() || it === task) }
        if (index == -1) return

        val oldTask = tasks[index]
        val newState = !oldTask.isCompleted

        tasks[index] = oldTask.copy(isCompleted = newState)

        val todayIdx = weeklyCompleted.lastIndex
        if (todayIdx >= 0) {
            if (newState) {
                weeklyCompleted[todayIdx] = weeklyCompleted[todayIdx] + 1
            } else if (weeklyCompleted[todayIdx] > 0) {
                weeklyCompleted[todayIdx] = weeklyCompleted[todayIdx] - 1
            }
        }

        if (repository.currentUserId != null && oldTask.id.isNotBlank()) {
            repository.toggleTaskCompleted(
                task = oldTask,
                onError = { msg ->
                    val rollbackIdx = tasks.indexOfFirst { it.id == oldTask.id }
                    if (rollbackIdx != -1) {
                        tasks[rollbackIdx] = oldTask
                    }
                    errorMessage = msg
                }
            )
        }
    }

    fun loginWithGoogle(name: String = "Minh Anh", email: String = "minhanh.uth@gmail.com") {
        userName = name
        userEmail = email
        authType = AuthType.GOOGLE
        startObservingTasks()
    }

    fun loginAsGuest() {
        stopObservingTasks()
        userName = "Khách dùng thử"
        userEmail = "guest@uthtodo.local"
        authType = AuthType.GUEST
        if (tasks.isEmpty()) {
            tasks.addAll(sampleTasks())
        }
    }

    fun logout() {
        stopObservingTasks()
        repository.signOut()
        tasks.clear()
        authType = AuthType.NONE
    }

    fun updatePalette(palette: AppThemePalette) {
        selectedPalette = palette
    }

    fun updateDarkMode(enabled: Boolean) {
        isDarkMode = enabled
    }

    fun updateFontSize(newFontSize: AppFontSize) {
        fontSize = newFontSize
    }

    fun updateBackground(background: BackgroundOption) {
        selectedBackground = background
    }

    fun updateTextColor(textColor: TextColorOption) {
        selectedTextColor = textColor
    }

    private fun sampleTasks(): List<TodoTask> = listOf(
        TodoTask(id = "1", title = "Tập thể dục 30 phút", category = "Cuộc sống", timeLabel = "06:30", isToday = true, isCompleted = true),
        TodoTask(id = "2", title = "Nộp bài tập Lập trình di động", category = "Học tập", timeLabel = "09:00", isToday = true, isCompleted = true),
        TodoTask(id = "3", title = "Ôn chương 3 - Cấu trúc dữ liệu", category = "Học tập", timeLabel = "14:00", isToday = true, isCompleted = false),
        TodoTask(id = "4", title = "Đi chợ mua đồ cho tuần", category = "Cuộc sống", timeLabel = "17:30", isToday = true, isCompleted = false)
    )
}