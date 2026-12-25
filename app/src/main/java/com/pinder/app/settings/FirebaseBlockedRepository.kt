package com.pinder.app.settings

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.common.read
import kotlin.coroutines.resume
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine

class FirebaseBlockedRepository(private val auth: FirebaseAuth, private val database: DatabaseReference) : BlockedRepository {
    private val currentUserId get() = auth.currentUser!!.uid

    override suspend fun load(): List<BlockedPerson>? = coroutineScope {
        val blocked = database.child("Users/$currentUserId/connections/blocked").read() ?: return@coroutineScope null
        blocked.children.mapNotNull { it.key }.map { id -> async { readPerson(id) } }.awaitAll().sortedBy { it.name?.lowercase() }
    }

    private suspend fun readPerson(id: String): BlockedPerson = coroutineScope {
        val image = async { readText("Users/$id/profileImageUrl") }
        BlockedPerson(id, readText("Users/$id/name"), image.await())
    }

    private suspend fun readText(path: String) = database.child(path).read()?.value?.toString()

    /** Also takes back my dislike, which is saved when somebody is blocked on a card. */
    override suspend fun unblock(userId: String): Boolean = suspendCancellableCoroutine { continuation ->
        val changes = mapOf("Users/$currentUserId/connections/blocked/$userId" to null, "Users/$userId/connections/nope/$currentUserId" to null)
        database.updateChildren(changes) { error, _ ->
            if (error != null) Log.e(TAG, "unblock: $error")
            continuation.resume(error == null)
        }
    }

    private companion object {
        const val TAG = "BlockedRepository"
    }
}
