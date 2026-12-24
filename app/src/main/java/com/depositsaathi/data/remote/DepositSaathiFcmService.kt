package com.depositsaathi.data.remote

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class DepositSaathiFcmService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        // TODO: upload token to Firestore so the backend can target this device
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // All push notifications (move-out reminders, deposit-returned alerts) arrive here.
        // Show a local notification using NotificationCompat.
    }
}
