
package com.example.b2_btvn_t5

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val repository by lazy { TodoRepository() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val credentialManager = CredentialManager.create(this)

        setContent {
            MaterialTheme {
                var page by remember {
                    mutableStateOf(
                        if (auth.currentUser == null) "login" else "home"
                    )
                }

                var loading by remember { mutableStateOf(false) }
                var error by remember { mutableStateOf<String?>(null) }
                var tasks by remember { mutableStateOf(emptyList<TodoTask>()) }
                var selectedTab by remember { mutableIntStateOf(0) }
                var showAdd by remember { mutableStateOf(false) }

                val scope = rememberCoroutineScope()

                fun message(value: String) {
                    Toast.makeText(
                        this@MainActivity,
                        value,
                        Toast.LENGTH_SHORT
                    ).show()
                }

                val uid = if (page != "login") {
                    auth.currentUser?.uid
                } else {
                    null
                }

                DisposableEffect(uid) {
                    if (uid == null) {
                        onDispose { }
                    } else {
                        val listener = repository.listenTasks(
                            uid = uid,
                            onSuccess = { tasks = it },
                            onError = {
                                Log.e(
                                    "UTH_FIRESTORE",
                                    "Listen Tasks Error",
                                    it
                                )

                                message(
                                    it.localizedMessage ?: "Lỗi Firestore"
                                )
                            }
                        )

                        repository.createSamplesIfNeeded(uid) {
                            Log.e(
                                "UTH_FIRESTORE",
                                "Create Samples Error",
                                it
                            )

                            message(
                                it.localizedMessage ?: "Lỗi dữ liệu mẫu"
                            )
                        }

                        onDispose { listener.remove() }
                    }
                }

                BackHandler(enabled = page == "profile") {
                    page = "home"
                }

                if (error != null) {
                    AlertDialog(
                        onDismissRequest = { error = null },
                        title = { Text("Đăng nhập thất bại") },
                        text = { Text(error.orEmpty()) },
                        confirmButton = {
                            TextButton(onClick = { error = null }) {
                                Text("Đóng")
                            }
                        }
                    )
                }

                if (showAdd && uid != null) {
                    AddTaskDialog(
                        onDismiss = { showAdd = false },

                        onSave = { title, category, time ->
                            repository.addTask(
                                uid = uid,
                                title = title,
                                category = category,
                                time = time,

                                onSuccess = {
                                    showAdd = false
                                    message("Đã thêm công việc")
                                },

                                onError = {
                                    Log.e(
                                        "UTH_FIRESTORE",
                                        "Add Task Error",
                                        it
                                    )

                                    message(
                                        it.localizedMessage
                                            ?: "Không thể thêm công việc"
                                    )
                                }
                            )
                        }
                    )
                }

                when (page) {

                    "login" -> LoginScreen(
                        loading = loading,

                        onGoogle = {
                            loading = true
                            error = null

                            scope.launch {
                                try {
                                    val googleOption =
                                        GetSignInWithGoogleOption.Builder(
                                            getString(
                                                R.string.default_web_client_id
                                            )
                                        ).build()

                                    val request =
                                        GetCredentialRequest.Builder()
                                            .addCredentialOption(googleOption)
                                            .build()

                                    val result =
                                        credentialManager.getCredential(
                                            context = this@MainActivity,
                                            request = request
                                        )

                                    val googleCredential =
                                        GoogleIdTokenCredential.createFrom(
                                            result.credential.data
                                        )

                                    val firebaseCredential =
                                        GoogleAuthProvider.getCredential(
                                            googleCredential.idToken,
                                            null
                                        )

                                    auth.signInWithCredential(firebaseCredential)
                                        .addOnSuccessListener {
                                            loading = false
                                            page = "home"
                                            message("Đăng nhập thành công")
                                        }
                                        .addOnFailureListener {
                                            loading = false

                                            Log.e(
                                                "UTH_AUTH",
                                                "Firebase Google Login Error",
                                                it
                                            )

                                            error = it.localizedMessage
                                                ?: "Lỗi đăng nhập Google"
                                        }

                                } catch (e: Exception) {
                                    loading = false

                                    Log.e(
                                        "UTH_AUTH",
                                        "Google Credential Error",
                                        e
                                    )

                                    error = e.localizedMessage
                                        ?: "Không thể đăng nhập Google"
                                }
                            }
                        },

                        onGuest = {
                            loading = true
                            error = null

                            auth.signInAnonymously()
                                .addOnSuccessListener {
                                    loading = false
                                    page = "home"
                                    message("Đăng nhập thành công")
                                }
                                .addOnFailureListener {
                                    loading = false

                                    Log.e(
                                        "UTH_AUTH",
                                        "Anonymous Login Error",
                                        it
                                    )

                                    error = it.localizedMessage
                                        ?: "Lỗi đăng nhập khách"
                                }
                        }
                    )

                    "home" -> HomeScreen(
                        tasks = tasks,
                        selectedTab = selectedTab,

                        onProfile = {
                            page = "profile"
                        },

                        onTabSelected = { tab ->
                            when (tab) {
                                2 -> showAdd = true
                                3 -> message("Chưa có thông báo mới")
                                4 -> page = "profile"
                                else -> selectedTab = tab
                            }
                        },

                        onToggleTask = { task ->
                            auth.currentUser?.uid?.let { userId ->
                                repository.toggleTask(
                                    uid = userId,
                                    task = task,

                                    onError = {
                                        Log.e(
                                            "UTH_FIRESTORE",
                                            "Toggle Task Error",
                                            it
                                        )

                                        message(
                                            it.localizedMessage
                                                ?: "Lỗi cập nhật"
                                        )
                                    }
                                )
                            }
                        }
                    )

                    "profile" -> {
                        val user = auth.currentUser

                        val profile = TodoProfile(
                            name = user?.displayName ?: "Minh Anh",
                            email = user?.email ?: "Tài khoản khách",
                            isGoogleLinked = user?.providerData?.any {
                                it.providerId == "google.com"
                            } == true
                        )

                        ProfileScreen(
                            profile = profile,
                            completedCount = tasks.count { it.done },
                            pendingCount = tasks.count { !it.done },

                            onBack = {
                                page = "home"
                            },

                            onLogout = {
                                auth.signOut()
                                tasks = emptyList()
                                selectedTab = 0
                                showAdd = false
                                page = "login"

                                message("Đã đăng xuất")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Học tập") }
    var time by remember { mutableStateOf("09:00") }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Thêm công việc")
        },

        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên công việc") },
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                Text("Danh mục")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Học tập", "Cuộc sống").forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item) }
                        )
                    }
                }

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Giờ (HH:mm)") },
                    singleLine = true
                )
            }
        },

        confirmButton = {
            TextButton(
                enabled = title.isNotBlank()
                        && Regex("""^([01]\d|2[0-3]):[0-5]\d$""")
                    .matches(time),

                onClick = {
                    onSave(title.trim(), category, time)
                }
            ) {
                Text("Lưu")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
