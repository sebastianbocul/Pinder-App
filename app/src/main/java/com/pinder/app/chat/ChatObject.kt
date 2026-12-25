package com.pinder.app.chat

/** The database refuses longer ones, see config/firebase/database.rules.json. */
const val MAX_MESSAGE_LENGTH = 2000

/** @param sentAt in milliseconds, or null when it is not known */
data class ChatObject(val message: String, val currentUser: Boolean, val profileImageUrl: String?, val id: String, val sentAt: Long? = null)
