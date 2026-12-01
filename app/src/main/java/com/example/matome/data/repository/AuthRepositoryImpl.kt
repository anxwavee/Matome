package com.example.matome.data.repository

import android.util.Log
import com.example.matome.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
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

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
        saveFcmToken()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
        saveFcmToken()
    }

    override fun signOut() = auth.signOut()

    private suspend fun saveFcmToken() {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            val token = messaging.token.await()
            Log.d("FCM", "token: $token")
            db.collection("users").document(uid)
                .set(mapOf("fcmToken" to token), SetOptions.merge())
                .await()
        }.onFailure { Log.w("FCM", "could not save token", it) }
    }
}
