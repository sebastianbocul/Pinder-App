package com.pinder.app.settings

import android.content.Context
import com.pinder.app.common.SharedPreferencesHelper
import com.pinder.app.ui.look.Look
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What belongs to this phone and not to the account. */
@Singleton
class PhoneSettings @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val _appearance = MutableStateFlow(Appearance.saved(context))
    val appearance: StateFlow<Appearance> = _appearance.asStateFlow()

    private val _look = MutableStateFlow(Look.named(SharedPreferencesHelper.getLook(context)))
    val look: StateFlow<Look> = _look.asStateFlow()

    /** Known at once, without asking the database. "default" when there is no picture. */
    val myPicture: String get() = SharedPreferencesHelper.getCurrentProfilePicture(context)

    fun setLook(look: Look) {
        SharedPreferencesHelper.setLook(context, look.name)
        _look.value = look
    }

    /** Also changes screens which are already open. */
    fun setAppearance(appearance: Appearance) {
        SharedPreferencesHelper.setAppearance(context, appearance.name)
        _appearance.value = appearance
        appearance.show(context)
    }
}
