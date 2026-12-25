package com.pinder.app.settings

/** @param name null when the account does not exist any more */
data class BlockedPerson(val id: String, val name: String?, val imageUrl: String?)

/** People I blocked. Blocking is in UserProfileRepository. */
interface BlockedRepository {
    /** Null when they could not be read. */
    suspend fun load(): List<BlockedPerson>?

    /** Both can find each other again. Returns false when it did not work. */
    suspend fun unblock(userId: String): Boolean
}
