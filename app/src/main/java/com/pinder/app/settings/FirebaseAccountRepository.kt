package com.pinder.app.settings

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.chat.LAST_READ
import com.pinder.app.common.Resource
import com.pinder.app.common.readOnce
import com.pinder.app.common.text
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebaseAccountRepository(
        private val auth: FirebaseAuth,
        private val database: DatabaseReference,
        private val storage: FirebaseStorage) : AccountRepository {
    private val _deletion = MutableStateFlow<Resource<Boolean>?>(null)

    override val deletion: StateFlow<Resource<Boolean>?> get() = _deletion

    override val hasPassword get() = auth.currentUser?.providerData.orEmpty().any { it.providerId == EmailAuthProvider.PROVIDER_ID }

    /**
     * Deletes the user's data and then the account. Once the account is gone the app has no access
     * to the data any more, so the order matters.
     */
    override fun delete(password: String?) {
        _deletion.value = Resource.loading(null)
        val user = auth.currentUser!!
        // Firebase deletes only accounts that signed in recently. Check it before any data is removed
        val confirmed = if (password == null) checkSignIn(user) else user.reauthenticate(EmailAuthProvider.getCredential(user.email!!, password))
        confirmed
                .onSuccessTask { deleteImages(user.uid) }
                .onSuccessTask { deleteDatabaseData(user.uid) }
                .onSuccessTask { user.delete() }
                .addOnSuccessListener { _deletion.value = Resource.success(true) }
                .addOnFailureListener {
                    Log.e(TAG, "delete: ", it)
                    _deletion.value = Resource.error(when (it) {
                        is FirebaseAuthRecentLoginRequiredException -> "Due to safety reasons please re-login and try again"
                        is FirebaseAuthInvalidCredentialsException -> "Wrong password"
                        else -> "Account could not be deleted. Check your internet connection and try again"
                    }, null)
                }
    }

    private fun checkSignIn(user: FirebaseUser): Task<Void> = user.getIdToken(true).onSuccessTask { token ->
        if (!isSignInRecent(token.authTimestamp, token.issuedAtTimestamp)) {
            throw FirebaseAuthRecentLoginRequiredException("ERROR_REQUIRES_RECENT_LOGIN", "Sign in again")
        }
        Tasks.forResult(null)
    }

    private fun deleteImages(userId: String): Task<Void> =
            storage.reference.child("images").child(userId).listAll()
                    .onSuccessTask { images -> Tasks.whenAll(images.items.map { it.delete() }) }

    private fun deleteDatabaseData(userId: String): Task<Void> {
        val result = TaskCompletionSource<Void>()
        database.child("Users").child(userId).readOnce(onRefused = { result.setException(it.toException()) }) { user ->
            val tags = user.child("tags").children.mapNotNull { it.key }
            val chatIds = user.child("connections").child("matches").children.associate { it.key!! to it.text("ChatId") }
            database.updateChildren(deletionUpdates(userId, tags, chatIds)) { error, _ ->
                if (error == null) result.setResult(null) else result.setException(error.toException())
            }
        }
        return result.task
    }

    override fun closeDeletionError() {
        _deletion.value = null
    }

    override fun signOut() {
        // While it is still allowed, so that this phone gets no more messages of this user
        auth.currentUser?.let { database.child("Tokens").child(it.uid).removeValue() }
        auth.signOut()
    }

    companion object {
        private const val TAG = "AccountRepository"

        /** Firebase allows 5 minutes. One is left for deleting the data. */
        @JvmStatic
        fun isSignInRecent(signInSeconds: Long, nowSeconds: Long) = nowSeconds - signInSeconds < 4 * 60

        /** @param chatIds chat id, which may be null, for the id of each match */
        @JvmStatic
        fun deletionUpdates(userId: String, tags: List<String>, chatIds: Map<String, String?>): Map<String, Any?> {
            val deleted = mutableListOf("Users/$userId", "Geofire/$userId", "Tokens/$userId", "$LAST_READ/$userId")
            tags.mapTo(deleted) { "Tags/$it/$userId" }
            for ((matchId, chatId) in chatIds) {
                deleted += "Users/$matchId/connections/matches/$userId"
                deleted += "Users/$matchId/connections/yes/$userId"
                if (chatId != null) {
                    deleted += "Chat/$chatId"
                    deleted += "ChatMembers/$chatId"
                }
            }
            return deleted.associateWith { null }
        }
    }
}
