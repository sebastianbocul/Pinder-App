package com.pinder.app.persistance

import android.util.Log
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.pinder.app.models.NewUser
import com.pinder.app.repository.AuthRepository
import com.pinder.app.util.Event
import com.pinder.app.util.RegistrationError
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebaseAuthRepository(private val auth: FirebaseAuth, private val database: DatabaseReference) : AuthRepository {
    private var checkingProfile = false

    private val _signInResult = MutableStateFlow<Event<Resource<Boolean>>?>(null)
    private val _registrationResult = MutableStateFlow<Event<Resource<Boolean>>?>(null)

    override val signInResult: StateFlow<Event<Resource<Boolean>>?> get() = _signInResult
    override val registrationResult: StateFlow<Event<Resource<Boolean>>?> get() = _registrationResult

    override fun isSignedIn(): Boolean = auth.currentUser != null

    override fun getDisplayName(): String? = auth.currentUser?.displayName

    override fun signIn(credential: AuthCredential) {
        auth.signInWithCredential(credential)
                .addOnSuccessListener { checkProfile() }
                .addOnFailureListener {
                    Log.w(TAG, "signIn: ", it)
                    _signInResult.value = Event(Resource.error("Authentication failed.", null))
                }
    }

    override fun checkProfile() {
        if (checkingProfile) return
        checkingProfile = true
        readProfileExists {
            checkingProfile = false
            _signInResult.value = Event(it)
        }
    }

    override fun register(email: String, password: String, user: NewUser) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { createProfile(user) }
                .addOnFailureListener { reportRegistrationError(it) }
    }

    override fun createProfile(user: NewUser) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            reportRegistrationError(null)
            return
        }
        database.updateChildren(newUserUpdates(userId, user))
                .addOnSuccessListener { _registrationResult.value = Event(Resource.success(true)) }
                .addOnFailureListener { reportRegistrationError(it) }
    }

    override fun cancelRegistration() {
        auth.currentUser?.delete()
        auth.signOut()
    }

    private fun reportRegistrationError(exception: Exception?) {
        Log.w(TAG, "registration: ", exception)
        _registrationResult.value = Event(Resource.error(RegistrationError.getMessage(exception), null))
    }

    private fun readProfileExists(onResult: (Resource<Boolean>) -> Unit) {
        val userId = auth.currentUser!!.uid
        database.child("Users").child(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                onResult(Resource.success(dataSnapshot.exists()))
            }

            override fun onCancelled(databaseError: DatabaseError) {
                Log.e(TAG, "readProfileExists: $databaseError")
                onResult(Resource.error("Something went wrong. Please try again", null))
            }
        })
    }

    companion object {
        private const val TAG = "AuthRepository"

        @JvmStatic
        fun newUserUpdates(userId: String, user: NewUser): Map<String, Any> {
            val profile = "Users/$userId/"
            val defaultTag = mapOf(
                    "minAge" to "18",
                    "maxAge" to "99",
                    "maxDistance" to "100000",
                    "gender" to if (user.sex == "Male") "Female" else "Male")
            return mapOf(
                    profile + "name" to user.name,
                    profile + "sex" to user.sex,
                    profile + "dateOfBirth" to user.dateOfBirth,
                    profile + "profileImageUrl" to "default",
                    profile + "showMyLocation" to true,
                    profile + "tags" to mapOf("default" to defaultTag),
                    "Tags/default/$userId" to true)
        }
    }
}
