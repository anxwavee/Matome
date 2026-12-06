package com.example.matome.data.repository

import android.util.Log
import com.example.matome.data.mapper.toDocument
import com.example.matome.data.mapper.toDomain
import com.example.matome.data.remote.dto.TaskDocument
import com.example.matome.domain.model.Task
import com.example.matome.domain.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

// writes are not awaited: Firestore saves them locally first and syncs when online
class TaskRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : TaskRepository {

    private fun userTasks(): CollectionReference {
        val uid = auth.currentUser?.uid ?: error("User is not signed in")
        return db.collection("users").document(uid).collection("tasks")
    }

    override fun observeTasks(): Flow<List<Task>> = flow {
        val tasks = userTasks()
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot -> snapshot.toObjects(TaskDocument::class.java).map { it.toDomain() } }
        emitAll(tasks)
    }

    override fun observeTask(id: String): Flow<Task?> = flow {
        val task = userTasks().document(id)
            .snapshots()
            .map { it.toObject(TaskDocument::class.java)?.toDomain() }
        emitAll(task)
    }

    override suspend fun getTask(id: String): Task? =
        userTasks().document(id).get().await().toObject(TaskDocument::class.java)?.toDomain()

    override fun addTask(task: Task) {
        userTasks().add(task.toDocument())
            .addOnFailureListener { Log.w(TAG, "add failed", it) }
    }

    override fun updateTask(task: Task) {
        val fields = mapOf<String, Any?>(
            "title" to task.title,
            "description" to task.description,
            "courseRef" to task.courseId,
            "dueDate" to task.dueDate,
        )
        userTasks().document(task.id).update(fields)
            .addOnFailureListener { Log.w(TAG, "update failed", it) }
    }

    override fun restoreTask(task: Task) {
        userTasks().document(task.id).set(task.toDocument())
            .addOnFailureListener { Log.w(TAG, "restore failed", it) }
    }

    override fun setCompleted(id: String, completed: Boolean) {
        val fields = mapOf<String, Any?>(
            "completed" to completed,
            "completedAt" to if (completed) System.currentTimeMillis() else null,
        )
        userTasks().document(id).update(fields)
            .addOnFailureListener { Log.w(TAG, "toggle failed", it) }
    }

    override fun deleteTask(id: String) {
        userTasks().document(id).delete()
            .addOnFailureListener { Log.w(TAG, "delete failed", it) }
    }

    override fun removeCourseFromTasks(courseId: String) {
        userTasks().whereEqualTo("courseRef", courseId).get()
            .addOnSuccessListener { tasks ->
                tasks.forEach { it.reference.update("courseRef", null) }
            }
            .addOnFailureListener { Log.w(TAG, "could not clear course $courseId", it) }
    }

    private companion object {
        const val TAG = "TaskRepository"
    }
}
