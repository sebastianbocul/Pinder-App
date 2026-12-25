package com.pinder.app.repository

interface NotificationsRepository {
    /** From now on notifications for the signed-in user come to this phone. */
    fun register()
}
