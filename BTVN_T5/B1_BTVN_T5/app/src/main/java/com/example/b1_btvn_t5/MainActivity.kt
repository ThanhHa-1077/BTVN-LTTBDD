
package com.example.b1_btvn_t5

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val repository = TodoRepository()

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
                var tasks by remember { mutableStateOf(repository.getTasks()) }
                var selectedTab by remember { mutableIntStateOf(0) }

                val scope = rememberCoroutineScope()

                fun notifyUser(message: String) {
                    Toast.makeText(
                        this@MainActivity,
                        message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

                BackHandler(page == "profile") {
                    page = "home"
                }

                if (error != null) {
                    AlertDialog(
                        onDismissRequest = { error = null },
                        title = { Text("Đăng nhập thất bại") },
                        text = { Text(error ?: "Đã xảy ra lỗi") },
                        confirmButton = {
                            TextButton(onClick = { error = null }) {
                                Text("Đóng")
                            }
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
                                    val option =
                                        GetSignInWithGoogleOption.Builder(
                                            getString(
                                                R.string.default_web_client_id
                                            )
                                        ).build()

                                    val request =
                                        GetCredentialRequest.Builder()
                                            .addCredentialOption(option)
                                            .build()

                                    val response =
                                        credentialManager.getCredential(
                                            context = this@MainActivity,
                                            request = request
                                        )

                                    val googleCredential =
                                        GoogleIdTokenCredential.createFrom(
                                            response.credential.data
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

                                            notifyUser(
                                                "Đăng nhập thành công"
                                            )
                                        }
                                        .addOnFailureListener {
                                            loading = false

                                            Log.e(
                                                "UTH_AUTH",
                                                "Firebase Google Login Error",
                                                it
                                            )

                                            error = it.localizedMessage
                                                ?: "Không thể đăng nhập Google"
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

                                    notifyUser(
                                        "Đăng nhập thành công"
                                    )
                                }
                                .addOnFailureListener {
                                    loading = false

                                    Log.e(
                                        "UTH_AUTH",
                                        "Anonymous Login Error",
                                        it
                                    )

                                    error = it.localizedMessage
                                        ?: "Không thể đăng nhập khách"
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
                                4 -> page = "profile"
                                2 -> notifyUser(
                                    "Chức năng thêm công việc"
                                )
                                3 -> notifyUser(
                                    "Chức năng thông báo"
                                )
                                else -> selectedTab = tab
                            }
                        },

                        onToggleTask = { selected ->
                            tasks = tasks.map {
                                if (it.id == selected.id) {
                                    it.copy(done = !it.done)
                                } else {
                                    it
                                }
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

                            onBack = {
                                page = "home"
                            },

                            onLogout = {
                                auth.signOut()

                                tasks = repository.getTasks()
                                selectedTab = 0
                                page = "login"

                                notifyUser("Đã đăng xuất")
                            }
                        )
                    }
                }
            }
        }
    }
}
