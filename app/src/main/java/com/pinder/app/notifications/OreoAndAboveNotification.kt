package com.pinder.app.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.annotation.RequiresApi
import com.google.firebase.messaging.RemoteMessage
import com.pinder.app.R

@RequiresApi(Build.VERSION_CODES.O)
class OreoAndAboveNotification(base: Context) : ContextWrapper(base) {
    fun sendOAndAboveNotification(remoteMessage: RemoteMessage) {
        val message = ChatMessage.from(remoteMessage.data) ?: return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Without a channel Android shows nothing. Creating the same one again changes nothing
        manager.createNotificationChannel(createChannel())
        message.loadPicture(this) { picture ->
            val notification = Notification.Builder(applicationContext, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_logovector)
                    .setColor(ChatMessage.randomColor())
                    .setLargeIcon(picture)
                    .setContentIntent(message.openChat(this))
                    .setContentTitle(message.senderName)
                    .setContentText(message.text)
                    .setGroup(message.senderName)
                    .setAutoCancel(true)
            manager.notify(message.notificationId, notification.build())
        }
    }

    private fun createChannel(): NotificationChannel {
        val channel = NotificationChannel(CHANNEL_ID, "FirebaseAPP", NotificationManager.IMPORTANCE_DEFAULT)
        channel.enableLights(true)
        channel.enableVibration(true)
        channel.lockscreenVisibility = Notification.VISIBILITY_PRIVATE
        return channel
    }

    private companion object {
        // Changing it would reset the notification settings people have chosen
        const val CHANNEL_ID = "some id"
    }
}
