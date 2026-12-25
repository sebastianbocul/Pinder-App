package com.pinder.app.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.pinder.app.BaseApplication
import com.pinder.app.R
import com.pinder.app.main.MainActivity
import com.pinder.app.main.Route
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Shows a new message or a new match when the app is closed.
 *
 * @param loadPicture waits for the picture, and gives null when there is none
 */
class Notifications(private val context: Context, private val loadPicture: (String) -> Bitmap? = context::loadBitmap) {
    private val manager = NotificationManagerCompat.from(context)

    /** @param data prepared in functions/notifications.js */
    fun received(data: Map<String, String>, myId: String?) {
        val sender = data["user"]
        // The phone can still get messages of somebody who used it before
        val isForMe = myId != null && data["sent"] == myId
        if (BaseApplication.inForeground || !isForMe || sender == null || sender == myId) return
        show(sender, data["title"].orEmpty(), data["body"], data["profileImageUrl"])
    }

    /** @param text null for a new match */
    private fun show(personId: String, name: String, text: String?, pictureUrl: String?) {
        if (!manager.areNotificationsEnabled()) return
        // Without a channel Android shows nothing. Creating the same one again only changes its name
        manager.createNotificationChannel(NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.notifications_channel))
                .setLightsEnabled(true)
                .setVibrationEnabled(true)
                .build())
        val content = text ?: context.getString(R.string.notifications_match)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.primary))
                .setLargeIcon(pictureUrl.takeIf { it != "default" }?.let(loadPicture))
                .setContentTitle(name.ifEmpty { context.getString(R.string.app_name) })
                .setContentText(content)
                .setStyle(NotificationCompat.BigTextStyle().bigText(content))
                .setContentIntent(openChat(personId, name, pictureUrl))
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                // What was written is not visible on a locked phone
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setAutoCancel(true)
                .build()
        try {
            // One for each person; ids can have no digits or more than fit in a number
            manager.notify(personId.hashCode(), notification)
        } catch (_: SecurityException) {
            // The permission was taken back a moment ago
        }
    }

    private fun openChat(personId: String, name: String, pictureUrl: String?): PendingIntent? {
        val intent = Intent(context, MainActivity::class.java)
        Route.Chat(personId, name, pictureUrl).putInto(intent)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(context, personId.hashCode(), intent, PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)
    }

    private companion object {
        // Changing it would reset the notification settings people have chosen
        const val CHANNEL_ID = "some id"
    }
}

/** Firebase gives about 10 seconds for showing a notification, so without the internet it has no picture. */
private fun Context.loadBitmap(url: String): Bitmap? = runBlocking {
    val request = ImageRequest.Builder(this@loadBitmap).data(url).size(PICTURE_SIZE).allowHardware(false).build()
    withTimeoutOrNull(5_000) { imageLoader.execute(request).image?.toBitmap() }
}

private const val PICTURE_SIZE = 256
