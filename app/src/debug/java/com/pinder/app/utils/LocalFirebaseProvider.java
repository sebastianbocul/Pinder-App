package com.pinder.app.utils;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;

/**
 * Debug builds only: connects the app to the Firebase emulators on this computer when
 * google-services.json is the placeholder. A real Firebase project is never redirected.
 * <p>
 * The database address is in the placeholder's firebase_url instead. FirebaseDatabase.useEmulator
 * works only on the instance it was called on: the next getInstance() returns a new, unredirected one.
 */
public class LocalFirebaseProvider extends ContentProvider {
    private static final String TAG = "LocalFirebaseProvider";
    // Firebase reserves this prefix for projects that exist only in the emulators
    private static final String LOCAL_PROJECT_PREFIX = "demo-";
    private static final String HOST = "10.0.2.2";

    @Override
    public boolean onCreate() {
        String projectId = FirebaseApp.getInstance().getOptions().getProjectId();
        if (projectId != null && projectId.startsWith(LOCAL_PROJECT_PREFIX)) {
            Log.i(TAG, "Using local Firebase emulators for " + projectId);
            FirebaseAuth.getInstance().useEmulator(HOST, 9099);
            FirebaseStorage.getInstance().useEmulator(HOST, 9199);
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
