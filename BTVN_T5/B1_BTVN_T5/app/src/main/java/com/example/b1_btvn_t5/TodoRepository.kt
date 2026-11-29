
package com.example.b1_btvn_t5

class TodoRepository {

    val categories = listOf(
        TodoCategory("Học tập"),
        TodoCategory("Cuộc sống")
    )

    fun getTasks(): List<TodoTask> = listOf(
        TodoTask(
            1,
            "Tập thể dục 30 phút",
            "Cuộc sống",
            "06:30",
            true
        ),
        TodoTask(
            2,
            "Nộp bài tập Lập trình di động",
            "Học tập",
            "09:00",
            true
        ),
        TodoTask(
            3,
            "Ôn chương 3 – Cấu trúc dữ liệu",
            "Học tập",
            "14:00",
            false
        ),
        TodoTask(
            4,
            "Đi chợ mua đồ cho tuần",
            "Cuộc sống",
            "17:30",
            false
        )
    )
}
