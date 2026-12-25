package com.pinder.app.notifications

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseMessaging : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseDatabase.getInstance().reference.child("Tokens").child(userId).child("token").setValue(token)
    }

    /** Called outside of the main thread. */
    override fun onMessageReceived(remoteMessage: RemoteMessage) =
            Notifications(this).received(remoteMessage.data, FirebaseAuth.getInstance().currentUser?.uid)
}
