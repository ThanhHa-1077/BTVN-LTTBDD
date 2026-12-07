package com.example.uthtodo.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

private class SavedGmailPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("uth_todo_gmail_prefs", Context.MODE_PRIVATE)

    fun getSavedEmails(): List<String> {
        return prefs.getStringSet("saved_emails", emptySet())
            ?.toList()
            ?.sorted()
            ?: emptyList()
    }

    fun saveEmail(email: String) {
        val clean = email.trim().lowercase()
        if (clean.isBlank()) return
        val current = prefs.getStringSet("saved_emails", emptySet())?.toMutableSet() ?: mutableSetOf()
        current.add(clean)
        prefs.edit().putStringSet("saved_emails", current).apply()
    }
}

@Composable
fun WelcomeScreen(
    onGoogleLogin: () -> Unit,
    onGuestLogin: () -> Unit
) {
    val context = LocalContext.current
    val bluePrimary = Color(0xFF1A73E8)
    val savedGmailPrefs = remember(context) { SavedGmailPrefs(context) }
    val auth = remember { FirebaseAuth.getInstance() }

    var showLoginDialog by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var savedEmails by remember { mutableStateOf(savedGmailPrefs.getSavedEmails()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Column {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color(0xFF315CE6), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(34.dp)) {
                    val strokeWidth = size.minDimension * 0.085f
                    val leftX = size.width * 0.16f
                    val topRowY = size.height * 0.30f
                    val bottomRowY = size.height * 0.70f
                    val circleRadius = size.minDimension * 0.125f

                    drawCircle(
                        color = Color.White,
                        radius = circleRadius,
                        center = Offset(leftX, topRowY),
                        style = Stroke(width = strokeWidth)
                    )
                    val checkPath = Path().apply {
                        moveTo(leftX - circleRadius * 0.48f, topRowY + circleRadius * 0.02f)
                        lineTo(leftX - circleRadius * 0.10f, topRowY + circleRadius * 0.45f)
                        lineTo(leftX + circleRadius * 0.52f, topRowY - circleRadius * 0.38f)
                    }
                    drawPath(
                        path = checkPath,
                        color = Color.White,
                        style = Stroke(
                            width = strokeWidth * 0.85f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    drawLine(
                        color = Color.White,
                        start = Offset(size.width * 0.42f, topRowY),
                        end = Offset(size.width * 0.86f, topRowY),
                        strokeWidth = strokeWidth * 1.15f,
                        cap = StrokeCap.Round
                    )

                    drawCircle(
                        color = Color.White,
                        radius = circleRadius,
                        center = Offset(leftX, bottomRowY),
                        style = Stroke(width = strokeWidth)
                    )

                    drawLine(
                        color = Color.White,
                        start = Offset(size.width * 0.42f, bottomRowY),
                        end = Offset(size.width * 0.70f, bottomRowY),
                        strokeWidth = strokeWidth * 1.15f,
                        cap = StrokeCap.Round
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Chào mừng đến với\nUTH Todo",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 34.sp,
                color = Color(0xFF111827)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Đăng nhập để lưu công việc và đồng bộ trên mọi thiết bị của bạn.",
                fontSize = 15.sp,
                color = Color(0xFF6B7280)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedButton(
                onClick = {
                    errorMessage = null
                    isRegisterMode = false
                    savedEmails = savedGmailPrefs.getSavedEmails()
                    showLoginDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Tiếp tục với Google",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "hoặc", fontSize = 13.sp, color = Color(0xFF9CA3AF))

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "Đang dùng thử ở chế độ ẩn danh", Toast.LENGTH_SHORT).show()
                    onGuestLogin()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE8F0FE),
                    contentColor = bluePrimary
                )
            ) {
                Text(
                    text = "Dùng thử không cần tài khoản",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư của UTH Todo.",
                fontSize = 12.sp,
                color = Color(0xFF9CA3AF),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showLoginDialog) {
        val currentRegisterMode = isRegisterMode
        GmailPasswordDialog(
            savedEmails = savedEmails,
            isRegisterMode = currentRegisterMode,
            isLoading = isLoading,
            errorMessage = errorMessage,
            onToggleMode = {
                errorMessage = null
                isRegisterMode = !isRegisterMode
            },
            onDismiss = {
                if (!isLoading) {
                    showLoginDialog = false
                    errorMessage = null
                    isRegisterMode = false
                }
            },
            onSubmit = { email, password ->
                val cleanEmail = email.trim()
                if (cleanEmail.isBlank() || password.isBlank()) {
                    errorMessage = "Vui lòng nhập đầy đủ Gmail và mật khẩu."
                    return@GmailPasswordDialog
                }

                isLoading = true
                errorMessage = null

                val authTask = if (currentRegisterMode) {
                    auth.createUserWithEmailAndPassword(cleanEmail, password)
                } else {
                    auth.signInWithEmailAndPassword(cleanEmail, password)
                }

                authTask.addOnCompleteListener { task ->
                    isLoading = false
                    if (task.isSuccessful) {
                        savedGmailPrefs.saveEmail(cleanEmail)
                        savedEmails = savedGmailPrefs.getSavedEmails()
                        showLoginDialog = false
                        isRegisterMode = false
                        val successMsg = if (currentRegisterMode) {
                            "Tạo tài khoản và đăng nhập thành công!"
                        } else {
                            "Đăng nhập thành công!"
                        }
                        Toast.makeText(context, successMsg, Toast.LENGTH_SHORT).show()
                        onGoogleLogin()
                    } else {
                        val detail = task.exception?.localizedMessage
                            ?: "Sai thông tin hoặc lỗi kết nối"
                        errorMessage = if (currentRegisterMode) {
                            "Không tạo được tài khoản: $detail"
                        } else {
                            "Không đăng nhập được: $detail"
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun GmailPasswordDialog(
    savedEmails: List<String>,
    isRegisterMode: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onToggleMode: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (email: String, password: String) -> Unit
) {
    var email by remember(savedEmails) { mutableStateOf(savedEmails.firstOrNull() ?: "") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isRegisterMode) "Tạo tài khoản Gmail" else "Đăng nhập bằng Gmail",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (savedEmails.isNotEmpty()) {
                    Text(
                        text = "Tài khoản Gmail đã lưu trên máy:",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                    savedEmails.forEach { saved ->
                        val selected = email.equals(saved, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (selected) Color(0xFFE8F0FE) else Color(0xFFF3F4F6),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable(enabled = !isLoading) { email = saved }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = saved,
                                fontSize = 13.sp,
                                color = if (selected) Color(0xFF1A73E8) else Color(0xFF111827),
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Gmail") },
                    placeholder = { Text("ten@gmail.com") },
                    singleLine = true,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu (tối thiểu 6 ký tự)") },
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = "Ẩn/hiện mật khẩu"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(
                    onClick = onToggleMode,
                    enabled = !isLoading,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isRegisterMode) {
                            "Đã có tài khoản? Đăng nhập"
                        } else {
                            "Chưa có tài khoản? Tạo tài khoản mới"
                        },
                        fontSize = 13.sp
                    )
                }

                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Đang xử lý...", fontSize = 13.sp, color = Color(0xFF6B7280))
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(email, password) },
                enabled = !isLoading
            ) {
                Text(if (isRegisterMode) "Tạo tài khoản" else "Đăng nhập")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("Hủy")
            }
        }
    )
}