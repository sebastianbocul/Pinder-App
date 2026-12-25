package com.pinder.app.login

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.pinder.app.R
import java.util.concurrent.TimeUnit

/** Asks Facebook, Google or a text message who the user is. All of them need the activity, which a view model should not know. */
class SignInProviders(
        private val activity: Activity,
        private val results: ActivityResultRegistryOwner,
        private val onStarted: (SignInMethod) -> Unit,
        private val onSignedIn: (SignInMethod, AuthCredential) -> Unit,
        private val onCodeSent: (verificationId: String) -> Unit,
        private val onFailed: (LoginError) -> Unit) {
    private val facebook by lazy { CallbackManager.Factory.create() }
    var openGoogle: (Intent) -> Unit = {}

    fun signInWithFacebook() {
        val manager = LoginManager.getInstance()
        manager.registerCallback(facebook, object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) =
                    onSignedIn(SignInMethod.FACEBOOK, FacebookAuthProvider.getCredential(result.accessToken.token))

            override fun onCancel() {}

            override fun onError(error: FacebookException) = showFailure(error)
        })
        manager.logInWithReadPermissions(results, facebook, listOf("email"))
    }

    fun signInWithGoogle() {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(activity.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
        openGoogle(GoogleSignIn.getClient(activity, options).signInIntent)
    }

    fun onGoogleResult(data: Intent?) {
        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java)
            onSignedIn(SignInMethod.GOOGLE, GoogleAuthProvider.getCredential(account.idToken, null))
        } catch (e: ApiException) {
            if (e.statusCode != GoogleSignInStatusCodes.SIGN_IN_CANCELLED) showFailure(e)
        }
    }

    fun sendCode(phoneNumber: String) {
        onStarted(SignInMethod.PHONE)
        PhoneAuthProvider.verifyPhoneNumber(PhoneAuthOptions.newBuilder()
                .setPhoneNumber(phoneNumber)
                .setTimeout(60, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    /** The phone read the message itself. */
                    override fun onVerificationCompleted(credential: PhoneAuthCredential) = onSignedIn(SignInMethod.PHONE, credential)

                    override fun onVerificationFailed(error: FirebaseException) = showFailure(error, when (error) {
                        is FirebaseAuthInvalidCredentialsException -> LoginError.WRONG_PHONE
                        is FirebaseTooManyRequestsException -> LoginError.TOO_MANY_CODES
                        else -> LoginError.OTHER
                    })

                    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) = onCodeSent(id)
                })
                .build())
    }

    private fun showFailure(error: Exception, shown: LoginError = LoginError.OTHER) {
        Log.w("SignInProviders", "signing in: ", error)
        onFailed(shown)
    }
}

@Composable
fun rememberSignInProviders(onStarted: (SignInMethod) -> Unit, onSignedIn: (SignInMethod, AuthCredential) -> Unit,
                            onCodeSent: (verificationId: String) -> Unit, onFailed: (LoginError) -> Unit): SignInProviders {
    val activity = checkNotNull(LocalActivity.current)
    val results = checkNotNull(LocalActivityResultRegistryOwner.current)
    val providers = remember(activity) { SignInProviders(activity, results, onStarted, onSignedIn, onCodeSent, onFailed) }
    val google = rememberLauncherForActivityResult(StartActivityForResult()) { providers.onGoogleResult(it.data) }
    providers.openGoogle = google::launch
    return providers
}
