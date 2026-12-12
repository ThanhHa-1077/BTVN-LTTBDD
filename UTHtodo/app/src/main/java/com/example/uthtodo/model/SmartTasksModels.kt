package com.example.uthtodo.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// --- Thực hành 1: Thông báo ---

data class NotificationUiState(
    val items: List<NotificationItem> = emptyList(),
    val showEmptyView: Boolean = false
)

// --- Bài tập về nhà Tuần 04: SmartTasks ---
enum class TaskCategory(val key: String, val label: String) {
    STUDY("study", "Học tập"),
    LIFE("life", "Cuộc sống")
}

enum class TaskPriority(val key: String, val label: String) {
    LOW("low", "Thấp"),
    MEDIUM("medium", "Vừa"),
    HIGH("high", "Cao")
}

enum class DueOption(val label: String) {
    TODAY("Hôm nay"),
    TOMORROW("Ngày mai"),
    THIS_WEEK("Tuần này")
}

@Serializable
data class SubTaskItem(
    val id: Int? = null,
    val title: String,
    val isCompleted: Boolean = false
)

@Serializable
data class TaskItem(
    val id: Int? = null,
    val title: String,
    val note: String = "",
    val category: String = TaskCategory.STUDY.key,
    val dueLabel: String = DueOption.TODAY.label,
    val date: String? = null,
    val time: String = "19:00",
    val priority: String = TaskPriority.MEDIUM.key,
    val reminderEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 15,
    val isCompleted: Boolean = false,
    val subtasks: List<SubTaskItem> = emptyList()
)

interface SmartTasksApi {
    @GET("mock/teach/tasks")
    suspend fun getTasks(
        @Query("category") category: String? = null
    ): List<TaskItem>

    @GET("mock/teach/tasks/{id}")
    suspend fun getTaskById(@Path("id") id: Int): TaskItem

    @POST("mock/teach/tasks")
    suspend fun createTask(@Body task: TaskItem): TaskItem

    @PATCH("mock/teach/tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: Int,
        @Body updates: Map<String, @JvmSuppressWildcards Any>
    ): TaskItem

    @DELETE("mock/teach/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int)
}

class SmartTasksRepository(
    private val api: SmartTasksApi? = null
) {
    // Dữ liệu mẫu dự phòng để chạy thử ngay khi chưa gắn Retrofit client
    private val localTasks = mutableListOf(
        TaskItem(
            id = 1,
            title = "Ôn chương 3 - Cấu trúc dữ liệu",
            note = "Tập trung phần cây nhị phân và bảng băm.",
            category = TaskCategory.STUDY.key,
            dueLabel = DueOption.TODAY.label,
            time = "14:00",
            priority = TaskPriority.HIGH.key,
            reminderEnabled = true,
            isCompleted = false,
            subtasks = listOf(
                SubTaskItem(1, "Đọc lại slide bài giảng", isCompleted = true),
                SubTaskItem(2, "Làm 10 bài tập cuối chương", isCompleted = false)
            )
        ),
        TaskItem(
            id = 2,
            title = "Đi chợ mua đồ cho tuần",
            note = "Rau củ, trái cây, đồ ăn sáng",
            category = TaskCategory.LIFE.key,
            dueLabel = DueOption.TODAY.label,
            time = "17:30",
            priority = TaskPriority.MEDIUM.key,
            isCompleted = false
        ),
        TaskItem(
            id = 3,
            title = "Gọi điện về nhà",
            note = "",
            category = TaskCategory.LIFE.key,
            dueLabel = DueOption.TOMORROW.label,
            time = "20:00",
            priority = TaskPriority.LOW.key,
            isCompleted = false
        ),
        TaskItem(
            id = 4,
            title = "Họp nhóm đồ án",
            note = "Chốt kiến trúc MVVM và API",
            category = TaskCategory.STUDY.key,
            dueLabel = DueOption.THIS_WEEK.label,
            time = "20:00",
            priority = TaskPriority.MEDIUM.key,
            isCompleted = false
        ),
        TaskItem(
            id = 5,
            title = "Tập thể dục 30 phút",
            note = "",
            category = TaskCategory.LIFE.key,
            dueLabel = DueOption.TODAY.label,
            time = "06:30",
            priority = TaskPriority.MEDIUM.key,
            isCompleted = true
        ),
        TaskItem(
            id = 6,
            title = "Nộp bài tập Lập trình di động",
            note = "Đẩy mã nguồn lên GitHub",
            category = TaskCategory.STUDY.key,
            dueLabel = DueOption.TODAY.label,
            time = "09:00",
            priority = TaskPriority.HIGH.key,
            isCompleted = true
        )
    )

    suspend fun fetchTasks(): Result<List<TaskItem>> = runCatching {
        api?.getTasks() ?: localTasks.toList()
    }

    suspend fun fetchTaskDetail(id: Int): Result<TaskItem> = runCatching {
        api?.getTaskById(id) ?: localTasks.first { it.id == id }
    }

    suspend fun addTask(task: TaskItem): Result<TaskItem> = runCatching {
        if (api != null) {
            api.createTask(task)
        } else {
            val nextId = (localTasks.maxOfOrNull { it.id ?: 0 } ?: 0) + 1
            val created = task.copy(id = nextId)
            localTasks.add(0, created)
            created
        }
    }

    suspend fun toggleTaskCompleted(id: Int, isCompleted: Boolean): Result<TaskItem> = runCatching {
        if (api != null) {
            api.updateTask(id, mapOf("isCompleted" to isCompleted))
        } else {
            val idx = localTasks.indexOfFirst { it.id == id }
            require(idx >= 0)
            val updated = localTasks[idx].copy(isCompleted = isCompleted)
            localTasks[idx] = updated
            updated
        }
    }

    suspend fun updateSubtasks(id: Int, subtasks: List<SubTaskItem>): Result<TaskItem> = runCatching {
        if (api != null) {
            api.updateTask(id, mapOf("subtasks" to subtasks))
        } else {
            val idx = localTasks.indexOfFirst { it.id == id }
            require(idx >= 0)
            val updated = localTasks[idx].copy(subtasks = subtasks)
            localTasks[idx] = updated
            updated
        }
    }

    suspend fun deleteTask(id: Int): Result<Unit> = runCatching {
        if (api != null) {
            api.deleteTask(id)
        } else {
            localTasks.removeAll { it.id == id }
        }
    }
}