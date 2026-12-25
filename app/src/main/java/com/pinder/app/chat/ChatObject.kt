package com.pinder.app.chat

/** @param sentAt in milliseconds, or null when it is not known */
data class ChatObject(val message: String, val currentUser: Boolean, val profileImageUrl: String?, val id: String, val sentAt: Long? = null)
