package com.pinder.app

import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.appevents.AppEventsLogger
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.pinder.app.ui.dialogs.PrivacyDialog
import com.pinder.app.ui.dialogs.TermsDialog
import com.pinder.app.ui.login.LoginActions
import com.pinder.app.ui.login.LoginScreen
import com.pinder.app.ui.login.SignInMethod
import com.pinder.app.ui.login.SplashScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Resource
import com.pinder.app.util.Resource.Status
import com.pinder.app.util.StartScreen
import com.pinder.app.util.collectWhenStarted
import com.pinder.app.utils.BuildVariantsHelper
import com.pinder.app.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/** Signs the user in. Who is signed in already goes on to the app, or to the registration when they have no profile. */
@AndroidEntryPoint
class StartActivity : AppCompatActivity() {
    @Inject
    lateinit var authViewModel: AuthViewModel
    private val facebook by lazy { CallbackManager.Factory.create() }
    private val google = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { onGoogleResult(it.data) }
    private var isCheckingProfile by mutableStateOf(false)
    private var inProgress by mutableStateOf<SignInMethod?>(null)
    /** Which message with a code was sent to the phone. */
    private var verificationId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        verificationId = savedInstanceState?.getString(VERIFICATION_ID)
        isCheckingProfile = authViewModel.isSignedIn()
        if (!isCheckingProfile) {
            AppEventsLogger.activateApp(application)
            getSystemService(NotificationManager::class.java).cancelAll()
        }
        onBackPressedDispatcher.addCallback(this) { moveTaskToBack(true) }
        authViewModel.signInResult.collectWhenStarted(this) { event -> event?.getContentIfNotHandled()?.let(::showResult) }
        val actions = LoginActions(
                onEmail = { email, password -> signIn(SignInMethod.EMAIL, EmailAuthProvider.getCredential(email, password)) },
                onRegister = { openRegistration(withEmail = true) },
                onFacebook = ::signInWithFacebook,
                onGoogle = ::signInWithGoogle,
                onSendCode = ::sendCode,
                onCode = { code -> verificationId?.let { signIn(SignInMethod.PHONE, PhoneAuthProvider.getCredential(it, code)) } },
                onTerms = { TermsDialog().show(supportFragmentManager, null) },
                onPrivacy = { PrivacyDialog().show(supportFragmentManager, null) })
        enableEdgeToEdge(lightSystemBar, lightSystemBar)
        setContent {
            PinderTheme {
                if (isCheckingProfile) {
                    SplashScreen()
                } else {
                    // The local Firebase has only accounts with email
                    LoginScreen(inProgress, verificationId != null, SignInMethod.EMAIL.takeIf { BuildVariantsHelper.IS_DEBUG }, actions)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Also after coming back from the registration, which signs out when it is cancelled
        isCheckingProfile = authViewModel.isSignedIn()
        if (isCheckingProfile) authViewModel.checkProfile()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(VERIFICATION_ID, verificationId)
    }

    private fun signIn(method: SignInMethod, credential: AuthCredential) {
        inProgress = method
        authViewModel.signIn(credential)
    }

    private fun showResult(result: Resource<Boolean>) {
        inProgress = null
        if (result.status == Status.ERROR) {
            isCheckingProfile = false
            Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
            LoginManager.getInstance().logOut()
        } else if (authViewModel.isSignedIn()) {
            if (result.data == true) StartScreen.open(this) else openRegistration(withEmail = false)
        }
    }

    private fun openRegistration(withEmail: Boolean) =
            startActivity(Intent(this, RegistrationActivity::class.java).putExtra(RegistrationActivity.WITH_EMAIL, withEmail))

    private fun signInWithFacebook() {
        val manager = LoginManager.getInstance()
        manager.registerCallback(facebook, object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) =
                    signIn(SignInMethod.FACEBOOK, FacebookAuthProvider.getCredential(result.accessToken.token))

            override fun onCancel() {}

            override fun onError(error: FacebookException) = showFailure(error)
        })
        manager.logInWithReadPermissions(this, facebook, listOf("email"))
    }

    private fun signInWithGoogle() {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
        google.launch(GoogleSignIn.getClient(this, options).signInIntent)
    }

    private fun onGoogleResult(data: Intent?) {
        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java)
            signIn(SignInMethod.GOOGLE, GoogleAuthProvider.getCredential(account.idToken, null))
        } catch (e: ApiException) {
            if (e.statusCode != GoogleSignInStatusCodes.SIGN_IN_CANCELLED) showFailure(e)
        }
    }

    private fun sendCode(phoneNumber: String) {
        inProgress = SignInMethod.PHONE
        PhoneAuthProvider.verifyPhoneNumber(PhoneAuthOptions.newBuilder()
                .setPhoneNumber(phoneNumber)
                .setTimeout(60, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    /** The phone read the message itself. */
                    override fun onVerificationCompleted(credential: PhoneAuthCredential) = signIn(SignInMethod.PHONE, credential)

                    override fun onVerificationFailed(error: FirebaseException) = showFailure(error, when (error) {
                        is FirebaseAuthInvalidCredentialsException -> R.string.login_wrong_phone
                        is FirebaseTooManyRequestsException -> R.string.login_too_many_codes
                        else -> R.string.login_failed
                    })

                    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                        inProgress = null
                        verificationId = id
                    }
                })
                .build())
    }

    private fun showFailure(error: Exception, message: Int = R.string.login_failed) {
        Log.w(TAG, "signing in: ", error)
        inProgress = null
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private companion object {
        const val TAG = "StartActivity"
        const val VERIFICATION_ID = "verificationId"
    }
}
