package com.example.matome.data.repository

import com.example.matome.R
import com.example.matome.data.remote.MatomeApi
import com.example.matome.data.remote.dto.CourseDto
import com.example.matome.data.remote.dto.TaskDocument
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor
import com.example.matome.domain.model.Task
import com.example.matome.domain.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TaskRepositoryImpl(
    private val api: MatomeApi,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : TaskRepository {

    private fun tasks() = db.collection("users")
        .document(checkNotNull(auth.currentUser).uid)
        .collection("tasks")

    override fun observeTasks(): Flow<List<Task>> =
        tasks().orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot -> snapshot.toObjects(TaskDocument::class.java).map { it.toDomain() } }

    override suspend fun getCourses(): List<Course> =
        api.getCourses().map { it.toDomain() }

    override suspend fun addTask(title: String, courseId: Int) {
        tasks().add(TaskDocument(title = title, courseId = courseId)).await()
    }

    override suspend fun setCompleted(id: String, completed: Boolean) {
        tasks().document(id).update("completed", completed).await()
    }

    override suspend fun deleteTask(id: String) {
        tasks().document(id).delete().await()
    }
}

private fun TaskDocument.toDomain() = Task(
    id = id, courseId = courseId, title = title, description = description,
    deadline = deadline, timeLeft = timeLeft, isUrgent = urgent,
    isDueToday = dueToday, isCompleted = completed,
)

private fun CourseDto.toDomain() = Course(
    id = id, name = name, teacher = teacher, room = room,
    progress = progress.toFloat(),
    color = CourseColor.valueOf(color),
    coverRes = when (cover) {
        "cover_android" -> R.drawable.cover_android
        "cover_ml" -> R.drawable.cover_ml
        "cover_algorithms" -> R.drawable.cover_algorithms
        else -> R.drawable.cover_databases
    },
)
