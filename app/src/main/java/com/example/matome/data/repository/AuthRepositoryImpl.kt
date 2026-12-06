package com.example.matome.data.repository

import android.util.Log
import com.example.matome.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val messaging: FirebaseMessaging,
) : AuthRepository {

    override val currentUserId: String? get() = auth.currentUser?.uid
    override val currentEmail: String? get() = auth.currentUser?.email

    override val currentUserName: String?
        get() {
            val user = auth.currentUser ?: return null
            val name = user.displayName
            return if (name.isNullOrBlank()) user.email?.substringBefore("@") else name
        }

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
        saveCurrentToken()
    }

    override suspend fun signUp(name: String, email: String, password: String) {
        val user = auth.createUserWithEmailAndPassword(email, password).await().user
        val profile = UserProfileChangeRequest.Builder().setDisplayName(name).build()
        user?.updateProfile(profile)?.await()
        saveCurrentToken()
    }

    override fun signOut() = auth.signOut()

    override suspend fun deleteAccount() {
        val user = auth.currentUser ?: return
        val userDoc = db.collection("users").document(user.uid)
        for (collection in listOf("tasks", "courses")) {
            val documents = userDoc.collection(collection).get().await()
            documents.forEach { it.reference.delete().await() }
        }
        userDoc.delete().await()
        user.delete().await()
    }

    override fun saveMessagingToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
    }

    private suspend fun saveCurrentToken() {
        try {
            saveMessagingToken(messaging.token.await())
        } catch (e: Exception) {
            Log.w("FCM", "could not get token", e)
        }
    }
}
