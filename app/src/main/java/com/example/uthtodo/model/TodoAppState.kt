package com.example.uthtodo.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class AuthType {
    NONE,
    GOOGLE,
    GUEST
}

object AppThemePalette {
    val Blue = Color(0xFF1A73E8)
    val Teal = Color(0xFF0D9488)
    val Indigo = Color(0xFF4F46E5)
    val Purple = Color(0xFF7C3AED)

    val all: List<Pair<String, Color>> = listOf(
        "Xanh dương" to Blue,
        "Xanh ngọc" to Teal,
        "Chàm" to Indigo,
        "Tím" to Purple
    )
}

class TodoAppState {
    var authType by mutableStateOf(AuthType.NONE)
    var userName by mutableStateOf("Minh Anh")
    var userEmail by mutableStateOf("minhanh@example.com")
    var accentColor by mutableStateOf(AppThemePalette.Blue)

    // 7 cột tương ứng T2, T3, T4, T5, T6, T7, CN
    val weeklyCompleted = mutableStateListOf(2, 4, 1, 3, 2, 1, 0)

    fun loginWithGoogle(name: String = "Minh Anh", email: String = "minhanh@example.com") {
        authType = AuthType.GOOGLE
        userName = name
        userEmail = email
    }

    fun loginAsGuest() {
        authType = AuthType.GUEST
        userName = "Khách ẩn danh"
        userEmail = "Chế độ dùng thử • Không cần tài khoản"
    }

    fun logout() {
        authType = AuthType.NONE
    }
}