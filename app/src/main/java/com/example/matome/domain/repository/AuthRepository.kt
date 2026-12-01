package com.example.matome.domain.repository

interface AuthRepository {
    val currentUserId: String?
    val currentEmail: String?
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    fun signOut()
}
