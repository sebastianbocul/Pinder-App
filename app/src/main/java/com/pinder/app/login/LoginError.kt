package com.pinder.app.login

import androidx.annotation.StringRes
import com.pinder.app.R

enum class LoginError(@param:StringRes val message: Int) {
    WRONG_PHONE(R.string.login_wrong_phone),
    TOO_MANY_CODES(R.string.login_too_many_codes),
    OTHER(R.string.login_failed)
}
