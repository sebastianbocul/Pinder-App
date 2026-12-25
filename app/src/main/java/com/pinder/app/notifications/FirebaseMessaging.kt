package com.pinder.app.notifications

import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.pinder.app.BaseApplication
import com.pinder.app.R
import com.pinder.app.ui.dialogs.SharedPreferencesHelper

class FirebaseMessaging : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseDatabase.getInstance().reference.child("Tokens").child(userId).child("token").setValue(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val isForMe = userId != null && data["sent"] == userId
        val isFromMe = data["user"] == SharedPreferencesHelper.getCurrentUserID(this)
        if (BaseApplication.inForeground || !isForMe || isFromMe) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            OreoAndAboveNotification(this).sendOAndAboveNotification(remoteMessage)
        } else {
            sendNormalNotification(remoteMessage)
        }
    }

    @Suppress("DEPRECATION") // Channels exist since Android 8
    private fun sendNormalNotification(remoteMessage: RemoteMessage) {
        val message = ChatMessage.from(remoteMessage.data) ?: return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        message.loadPicture(this) { picture ->
            val notification = NotificationCompat.Builder(applicationContext)
                    .setSmallIcon(R.drawable.ic_logovector)
                    .setColor(ChatMessage.randomColor())
                    .setLargeIcon(picture)
                    .setContentIntent(message.openChat(this))
                    .setContentTitle(message.senderName)
                    .setContentText(message.text)
                    .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                    .setAutoCancel(true)
            manager.notify(message.notificationId, notification.build())
        }
    }
}
