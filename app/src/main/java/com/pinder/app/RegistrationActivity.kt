package com.pinder.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.facebook.login.LoginManager
import com.pinder.app.models.NewUser
import com.pinder.app.ui.login.NewAccount
import com.pinder.app.ui.login.RegistrationScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Resource
import com.pinder.app.util.Resource.Status
import com.pinder.app.util.StartScreen
import com.pinder.app.util.collectWhenStarted
import com.pinder.app.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Creates a profile, and with email also an account. */
@AndroidEntryPoint
class RegistrationActivity : AppCompatActivity() {
    @Inject
    lateinit var authViewModel: AuthViewModel
    private var isSending by mutableStateOf(false)
    private var error by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val withEmail = intent.getBooleanExtra(WITH_EMAIL, false)
        onBackPressedDispatcher.addCallback(this) {
            // The account exists already, but without a profile
            if (!withEmail) cancelRegistration()
            finish()
        }
        authViewModel.registrationResult.collectWhenStarted(this) { event -> event?.getContentIfNotHandled()?.let(::showResult) }
        val suggestedName = if (withEmail) "" else authViewModel.getDisplayName().orEmpty().substringBefore(" ")
        enableEdgeToEdge(lightSystemBar, lightSystemBar)
        setContent {
            PinderTheme {
                RegistrationScreen(withEmail, suggestedName, isSending, error, ::register, onBack = { onBackPressedDispatcher.onBackPressed() })
            }
        }
    }

    private fun register(user: NewUser, account: NewAccount?) {
        isSending = true
        error = null
        if (account == null) authViewModel.createProfile(user) else authViewModel.register(account.email, account.password, user)
    }

    private fun showResult(result: Resource<Boolean>) {
        isSending = false
        if (result.status == Status.ERROR) {
            error = result.message
        } else if (authViewModel.isSignedIn()) {
            Toast.makeText(this, R.string.registration_done, Toast.LENGTH_SHORT).show()
            StartScreen.open(this)
        }
    }

    private fun cancelRegistration() {
        authViewModel.cancelRegistration()
        LoginManager.getInstance().logOut()
    }

    companion object {
        const val WITH_EMAIL = "withEmail"
    }
}
