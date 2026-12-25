package com.pinder.app.persistance

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.messaging.FirebaseMessaging
import com.pinder.app.repository.NotificationsRepository
import com.pinder.app.ui.dialogs.SharedPreferencesHelper

class FirebaseNotificationsRepository(
        private val context: Context,
        private val auth: FirebaseAuth,
        private val database: DatabaseReference,
        private val messaging: FirebaseMessaging) : NotificationsRepository {
    override fun register() {
        val userId = auth.currentUser?.uid ?: return
        // The notification service checks it
        SharedPreferencesHelper.setCurrentUserID(context, userId)
        messaging.token
                .addOnSuccessListener { token -> database.child("Tokens").child(userId).child("token").setValue(token) }
                .addOnFailureListener { Log.w(TAG, "register: ", it) }
    }

    private companion object {
        const val TAG = "NotificationsRepository"
    }
}
