package com.pinder.app.login

import androidx.annotation.StringRes
import com.pinder.app.R

/** What happened after asking for a new password. */
enum class PasswordReset(@param:StringRes val message: Int) {
    /** Also when there is no such account, so that nobody can check who uses the app. */
    SENT(R.string.login_reset_sent),
    WRONG_EMAIL(R.string.login_reset_wrong_email),
    FAILED(R.string.login_reset_failed)
}
