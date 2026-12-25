package com.pinder.app.settings

import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    /** Loading while the account is being deleted, success when it is gone. Null when nothing happens. */
    val deletion: StateFlow<Resource<Boolean>?>

    /** Deletes the account together with all its data. */
    fun delete()

    fun closeDeletionError()

    fun signOut()
}
