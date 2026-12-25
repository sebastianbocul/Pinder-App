package com.pinder.app.common

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage

/**
 * Debug builds only: connects the app to the Firebase emulators on this computer when
 * google-services.json is the placeholder. A real Firebase project is never redirected.
 *
 * The database address is in the placeholder's firebase_url instead. FirebaseDatabase.useEmulator
 * works only on the instance it was called on: the next getInstance() returns a new, unredirected one.
 */
class LocalFirebaseProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        val projectId = FirebaseApp.getInstance().options.projectId
        if (projectId != null && projectId.startsWith(LOCAL_PROJECT_PREFIX)) {
            Log.i(TAG, "Using local Firebase emulators for $projectId")
            FirebaseAuth.getInstance().useEmulator(HOST, 9099)
            FirebaseStorage.getInstance().useEmulator(HOST, 9199)
            FirebaseFunctions.getInstance().useEmulator(HOST, 5001)
        }
        return true
    }

    override fun query(uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?) = 0

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?) = 0

    companion object {
        private const val TAG = "LocalFirebaseProvider"
        // Firebase reserves this prefix for projects that exist only in the emulators
        private const val LOCAL_PROJECT_PREFIX = "demo-"
        private const val HOST = "10.0.2.2"
    }
}
