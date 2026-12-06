package com.example.matome.data.push

import com.example.matome.domain.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.koin.android.ext.android.inject

class PushService : FirebaseMessagingService() {

    private val authRepository: AuthRepository by inject()

    override fun onNewToken(token: String) {
        authRepository.saveMessagingToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        showNotification(this, title, body)
    }
}
