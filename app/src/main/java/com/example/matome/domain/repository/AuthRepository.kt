package com.example.matome.domain.repository

interface AuthRepository {
    val currentUserId: String?
    val currentEmail: String?
    val currentUserName: String?
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(name: String, email: String, password: String)
    fun signOut()
    suspend fun deleteAccount()
    fun saveMessagingToken(token: String)
}
