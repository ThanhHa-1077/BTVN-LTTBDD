
package com.example.b1_btvn_t5

data class TodoCategory(
    val name: String
)

data class TodoTask(
    val id: Int,
    val title: String,
    val category: String,
    val time: String,
    val done: Boolean = false
)

data class TodoProfile(
    val name: String,
    val email: String,
    val isGoogleLinked: Boolean
)
