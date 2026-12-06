package com.example.matome.data.repository

import android.util.Log
import com.example.matome.data.local.CourseDao
import com.example.matome.data.mapper.toDocument
import com.example.matome.data.mapper.toDomain
import com.example.matome.data.mapper.toEntity
import com.example.matome.data.remote.MatomeApi
import com.example.matome.data.remote.dto.CourseDocument
import com.example.matome.domain.model.Course
import com.example.matome.domain.repository.CourseRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

// The user's own courses live in Firestore. The catalog comes from the API and is cached in Room.
class CourseRepositoryImpl(
    private val api: MatomeApi,
    private val dao: CourseDao,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : CourseRepository {

    private fun userCourses(): CollectionReference {
        val uid = auth.currentUser?.uid ?: error("User is not signed in")
        return db.collection("users").document(uid).collection("courses")
    }

    override fun observeCourses(): Flow<List<Course>> = flow {
        val courses = userCourses()
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot -> snapshot.toObjects(CourseDocument::class.java).map { it.toDomain() } }
        emitAll(courses)
    }

    override fun observeCourse(id: String): Flow<Course?> = flow {
        val course = userCourses().document(id)
            .snapshots()
            .map { it.toObject(CourseDocument::class.java)?.toDomain() }
        emitAll(course)
    }

    override suspend fun getCourse(id: String): Course? =
        userCourses().document(id).get().await().toObject(CourseDocument::class.java)?.toDomain()

    override fun addCourse(course: Course) {
        userCourses().add(course.toDocument())
            .addOnFailureListener { Log.w(TAG, "add failed", it) }
    }

    override fun updateCourse(course: Course) {
        val fields = mapOf<String, Any?>(
            "name" to course.name,
            "teacher" to course.teacher,
            "room" to course.room,
            "color" to course.color.name,
            "cover" to course.cover,
        )
        userCourses().document(course.id).update(fields)
            .addOnFailureListener { Log.w(TAG, "update failed", it) }
    }

    override fun deleteCourse(id: String) {
        userCourses().document(id).delete()
            .addOnFailureListener { Log.w(TAG, "delete failed", it) }
    }

    override fun observeCatalog(): Flow<List<Course>> =
        dao.observeCourses().map { courses -> courses.map { it.toDomain() } }

    override suspend fun refreshCatalog(): Boolean = withContext(Dispatchers.IO) {
        try {
            val courses = api.getCourses()
            dao.upsertAll(courses.map { it.toEntity() })
            true
        } catch (e: IOException) {
            Log.w(TAG, "no connection", e)
            false
        } catch (e: HttpException) {
            Log.w(TAG, "server error ${e.code()}", e)
            false
        }
    }

    private companion object {
        const val TAG = "CourseRepository"
    }
}
