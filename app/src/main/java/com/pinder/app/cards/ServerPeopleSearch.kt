package com.pinder.app.cards

import com.google.firebase.functions.FirebaseFunctions
import com.pinder.app.tags.PREFERENCES_TAG
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Asks the function findPeople, which is in functions/people.js. Profiles and places of other people stay on the server.
 *
 * @param onlyTag the only tag which people have to share, or null when any of them is enough
 */
class ServerPeopleSearch(private val functions: FirebaseFunctions, private val onlyTag: String?) : PeopleSearch {
    /** Where the server should go on, in its own words. */
    private var next: Any? = null
    override var cards = emptyList<Card>()
        private set
    override var hasMore = true
        private set

    override suspend fun findMore() {
        val answer = ask() as? Map<*, *> ?: throw IOException("Wrong answer of the server")
        cards = cards + (answer["people"] as? List<*>).orEmpty().mapNotNull { (it as? Map<*, *>)?.toCard() }
        next = answer["next"]
        hasMore = next != null
    }

    private suspend fun ask(): Any? = suspendCancellableCoroutine { continuation ->
        functions.getHttpsCallable("findPeople").call(mapOf("tag" to onlyTag, "after" to next))
                .addOnSuccessListener { continuation.resume(it.data) }
                .addOnFailureListener { continuation.resumeWithException(IOException(it)) }
    }

    companion object {
        /** Returns null when something is missing. */
        internal fun Map<*, *>.toCard(): Card? {
            fun text(key: String) = this[key] as? String
            fun texts(key: String) = (this[key] as? List<*>).orEmpty().filterIsInstance<String>()
            val mutualTags = texts("mutualTags")
            return Card(
                    userId = text("userId") ?: return null,
                    name = text("name") ?: return null,
                    profileImageUrl = text("profileImageUrl") ?: "default",
                    images = texts("images"),
                    gender = text("gender").orEmpty(),
                    dateOfBirth = text("dateOfBirth") ?: return null,
                    tags = (mutualTags - PREFERENCES_TAG).joinToString("") { "#$it " },
                    mutualTagsMap = mutualTags.associateWith { true },
                    distance = (this["distance"] as? Number)?.toDouble() ?: return null,
                    location = text("location").orEmpty(),
                    likesMe = this["likesMe"] == true,
                    description = text("description").orEmpty())
        }
    }
}
