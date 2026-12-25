package com.pinder.app.notifications

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.messaging.FirebaseMessaging

class FirebaseNotificationsRepository(
        private val auth: FirebaseAuth,
        private val database: DatabaseReference,
        private val messaging: FirebaseMessaging) : NotificationsRepository {
    override fun register() {
        val userId = auth.currentUser?.uid ?: return
        messaging.token
                .addOnSuccessListener { token -> database.child("Tokens").child(userId).child("token").setValue(token) }
                .addOnFailureListener { Log.w(TAG, "register: ", it) }
    }

    private companion object {
        const val TAG = "NotificationsRepository"
    }
}
