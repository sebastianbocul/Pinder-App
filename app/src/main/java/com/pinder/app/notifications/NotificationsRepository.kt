package com.pinder.app.notifications

interface NotificationsRepository {
    /** From now on notifications for the signed-in user come to this phone. */
    fun register()
}
