package com.pinder.app.settings

import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    /** Loading while the account is being deleted, success when it is gone. Null when nothing happens. */
    val deletion: StateFlow<Resource<Boolean>?>

    /** Whether the account was created with an email and a password, and not e.g. with Google. */
    val hasPassword: Boolean

    /**
     * Deletes the account together with all its data.
     *
     * @param password null when the account has none. Then deleting works only shortly after signing in
     */
    fun delete(password: String?)

    fun closeDeletionError()

    fun signOut()
}
