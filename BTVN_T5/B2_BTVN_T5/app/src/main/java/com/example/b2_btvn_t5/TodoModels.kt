
package com.example.b2_btvn_t5

data class TodoCategory(
    val name: String
)

data class TodoTask(
    val id: String = "",
    val title: String = "",
    val category: String = "Học tập",
    val time: String = "09:00",
    val done: Boolean = false
)

data class TodoProfile(
    val name: String,
    val email: String,
    val isGoogleLinked: Boolean
)
