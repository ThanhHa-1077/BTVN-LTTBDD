
package com.example.b2_btvn_t5

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class TodoRepository {

    private val db = FirebaseFirestore.getInstance()

    val categories = listOf(
        TodoCategory("Học tập"),
        TodoCategory("Cuộc sống")
    )

    private fun collection(uid: String) =
        db.collection("users")
            .document(uid)
            .collection("tasks")

    fun listenTasks(
        uid: String,
        onSuccess: (List<TodoTask>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return collection(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error)
                return@addSnapshotListener
            }

            val tasks = snapshot?.documents?.map { doc ->
                TodoTask(
                    id = doc.id,
                    title = doc.getString("title").orEmpty(),
                    category = doc.getString("category") ?: "Học tập",
                    time = doc.getString("time") ?: "09:00",
                    done = doc.getBoolean("done") ?: false
                )
            }.orEmpty().sortedWith(
                compareBy<TodoTask> { it.time }.thenBy { it.title }
            )

            onSuccess(tasks)
        }
    }

    fun addTask(
        uid: String,
        title: String,
        category: String,
        time: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val data = mapOf(
            "title" to title,
            "category" to category,
            "time" to time,
            "done" to false
        )

        collection(uid).add(data)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun toggleTask(
        uid: String,
        task: TodoTask,
        onError: (Exception) -> Unit
    ) {
        collection(uid)
            .document(task.id)
            .update("done", !task.done)
            .addOnFailureListener { onError(it) }
    }

    fun deleteTask(
        uid: String,
        task: TodoTask,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        collection(uid)
            .document(task.id)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun createSamplesIfNeeded(
        uid: String,
        onError: (Exception) -> Unit
    ) {
        val userRef = db.collection("users").document(uid)
        val markerRef = userRef.collection("metadata").document("setup")
        val tasksRef = userRef.collection("tasks")

        db.runTransaction { transaction ->
            val marker = transaction.get(markerRef)

            if (!marker.exists()) {
                val samples = listOf(
                    TodoTask(
                        id = "sample1",
                        title = "Tập thể dục 30 phút",
                        category = "Cuộc sống",
                        time = "06:30",
                        done = true
                    ),
                    TodoTask(
                        id = "sample2",
                        title = "Nộp bài tập Lập trình di động",
                        category = "Học tập",
                        time = "09:00",
                        done = true
                    ),
                    TodoTask(
                        id = "sample3",
                        title = "Ôn chương 3 – Cấu trúc dữ liệu",
                        category = "Học tập",
                        time = "14:00"
                    ),
                    TodoTask(
                        id = "sample4",
                        title = "Đi chợ mua đồ cho tuần",
                        category = "Cuộc sống",
                        time = "17:30"
                    )
                )

                samples.forEach { task ->
                    transaction.set(
                        tasksRef.document(task.id),
                        mapOf(
                            "title" to task.title,
                            "category" to task.category,
                            "time" to task.time,
                            "done" to task.done
                        )
                    )
                }

                transaction.set(
                    markerRef,
                    mapOf("initialized" to true)
                )
            }

            null
        }.addOnFailureListener { onError(it) }
    }
}
