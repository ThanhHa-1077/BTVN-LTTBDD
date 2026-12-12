package com.example.uthtodo.data

import android.os.Bundle
import com.example.uthtodo.model.TodoTask
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FirebaseTodoRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    private val db: FirebaseFirestore = Firebase.firestore,
    private val analytics: FirebaseAnalytics = Firebase.analytics
) {
    private val _tasks = MutableStateFlow<List<TodoTask>>(emptyList())
    val tasks: StateFlow<List<TodoTask>> = _tasks.asStateFlow()

    val currentUserId: String?
        get() = auth.currentUser?.uid

    fun logEvent(name: String, params: Map<String, String> = emptyMap()) {
        val bundle = Bundle().apply {
            params.forEach { (k, v) -> putString(k, v) }
        }
        analytics.logEvent(name, bundle)
    }

    fun observeTasks(
        onResult: (List<TodoTask>) -> Unit = {},
        onError: (String) -> Unit = {}
    ): ListenerRegistration? {
        val uid = currentUserId ?: run {
            _tasks.value = emptyList()
            onResult(emptyList())
            return null
        }

        return db.collection("users")
            .document(uid)
            .collection("tasks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.localizedMessage ?: "Lỗi đồng bộ Firestore")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(TodoTask::class.java)?.copy(id = doc.id)
                }.orEmpty()
                _tasks.value = list
                onResult(list)
            }
    }

    fun addTask(
        task: TodoTask,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val uid = currentUserId ?: run {
            onError("Bạn cần đăng nhập để lưu lên Firestore.")
            return
        }

        val docRef = db.collection("users").document(uid).collection("tasks").document()
        val itemWithId = task.copy(
            id = docRef.id,
            createdAt = if (task.createdAt == 0L) System.currentTimeMillis() else task.createdAt
        )

        docRef.set(itemWithId)
            .addOnSuccessListener {
                logEvent("add_todo_task", mapOf("category" to task.category))
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Không thêm được công việc")
            }
    }

    fun toggleTaskCompleted(
        task: TodoTask,
        onSuccess: (Boolean) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val uid = currentUserId ?: run {
            onError("Chưa đăng nhập tài khoản.")
            return
        }
        if (task.id.isBlank()) {
            onError("Thiếu ID công việc để cập nhật.")
            return
        }

        val newState = !task.isCompleted
        db.collection("users")
            .document(uid)
            .collection("tasks")
            .document(task.id)
            .update("isCompleted", newState)
            .addOnSuccessListener {
                if (newState) {
                    logEvent("complete_todo_task", mapOf("category" to task.category))
                }
                onSuccess(newState)
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Không cập nhật được trạng thái")
            }
    }

    fun deleteTask(
        taskId: String,
        onError: (String) -> Unit = {}
    ) {
        val uid = currentUserId ?: return
        if (taskId.isBlank()) return

        db.collection("users")
            .document(uid)
            .collection("tasks")
            .document(taskId)
            .delete()
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Không xóa được công việc")
            }
    }

    fun signOut() {
        logEvent("user_logout")
        auth.signOut()
        _tasks.value = emptyList()
    }
}