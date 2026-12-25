package com.pinder.app.util

import android.util.Log
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import com.pinder.app.models.TagsObject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

private const val TAG = "Database"

/** The value saved under the key as text, or null when there is none. */
internal fun DataSnapshot.text(key: String): String? = child(key).value?.toString()

/** Null when some of the tag's preferences are missing. */
internal fun DataSnapshot.toTag(): TagsObject? {
    return TagsObject(
            tagName = key ?: return null,
            gender = text("gender") ?: return null,
            ageMin = text("minAge") ?: return null,
            ageMax = text("maxAge") ?: return null,
            distance = text("maxDistance") ?: return null)
}

/**
 * Asks the server, because the phone may remember an older value. Without a connection gives what the
 * phone remembers, and when it remembers nothing, waits for the connection.
 */
internal fun Query.readOnce(onRefused: (DatabaseError) -> Unit = {}, onRead: (DataSnapshot) -> Unit) {
    get().addOnSuccessListener { onRead(it) }.addOnFailureListener { readFromPhone(onRefused, onRead) }
}

private fun Query.readFromPhone(onRefused: (DatabaseError) -> Unit, onRead: (DataSnapshot) -> Unit) {
    addListenerForSingleValueEvent(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) = onRead(snapshot)

        override fun onCancelled(error: DatabaseError) {
            Log.w(TAG, "readOnce: $error")
            onRefused(error)
        }
    })
}

/** Waits for the value. Returns null when the database refuses to give it. */
internal suspend fun Query.read(): DataSnapshot? = suspendCancellableCoroutine { continuation ->
    readOnce(onRefused = { continuation.resume(null) }) { continuation.resume(it) }
}

/** Does nothing by default, so that a listener contains only the changes it cares about. */
internal open class ChildListener : ChildEventListener {
    override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {}
    override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
    override fun onChildRemoved(snapshot: DataSnapshot) {}
    override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
    override fun onCancelled(error: DatabaseError) {
        Log.w(TAG, "listener: $error")
    }
}
