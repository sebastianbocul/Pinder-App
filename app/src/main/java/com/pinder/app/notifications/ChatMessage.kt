package com.pinder.app.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.Drawable
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.pinder.app.R
import com.pinder.app.chat.ChatActivity
import kotlin.random.Random

/** What a notification about a new message shows. */
internal class ChatMessage(private val senderId: String, val senderName: String?, val text: String?, private val senderPicture: String?) {
    /** One notification for each sender; ids can have no digits or more than fit in a number. */
    val notificationId = senderId.hashCode()

    fun openChat(context: Context): PendingIntent? {
        val intent = Intent(context, ChatActivity::class.java)
        intent.putExtra("matchId", senderId)
        intent.putExtra("matchName", senderName)
        intent.putExtra("matchImageUrl", senderPicture)
        intent.putExtra("fromActivity", "notification")
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(context, notificationId, intent, PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun loadPicture(context: Context, onLoaded: (Bitmap?) -> Unit) {
        if (senderPicture == null || senderPicture == "default") {
            onLoaded(BitmapFactory.decodeResource(context.applicationContext.resources, R.drawable.ic_logo_256))
            return
        }
        Glide.with(context).asBitmap().load(senderPicture).into(object : CustomTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) = onLoaded(resource)

            override fun onLoadCleared(placeholder: Drawable?) {}
        })
    }

    companion object {
        /** Returns null when it is not known who sent it. */
        fun from(data: Map<String, String>): ChatMessage? =
                ChatMessage(data["user"] ?: return null, data["title"], data["body"], data["profileImageUrl"])

        fun randomColor() = Color.argb(255, Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))
    }
}
