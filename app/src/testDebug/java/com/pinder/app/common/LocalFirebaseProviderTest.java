package com.pinder.app.common;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LocalFirebaseProviderTest {
    private final FirebaseAuth auth = mock(FirebaseAuth.class);
    private final FirebaseStorage storage = mock(FirebaseStorage.class);

    @Test
    void placeholderProject_usesTheEmulators() {
        start("demo-pinder");
        verify(auth).useEmulator("10.0.2.2", 9099);
        verify(storage).useEmulator("10.0.2.2", 9199);
    }

    @Test
    void realProject_isNeverRedirected() {
        start("pinder-1234");
        start(null);
        verify(auth, never()).useEmulator(any(), anyInt());
        verify(storage, never()).useEmulator(any(), anyInt());
    }

    private void start(String projectId) {
        FirebaseOptions options = mock(FirebaseOptions.class);
        when(options.getProjectId()).thenReturn(projectId);
        FirebaseApp app = mock(FirebaseApp.class);
        when(app.getOptions()).thenReturn(options);
        try (MockedStatic<FirebaseApp> appStatic = mockStatic(FirebaseApp.class);
             MockedStatic<FirebaseAuth> authStatic = mockStatic(FirebaseAuth.class);
             MockedStatic<FirebaseStorage> storageStatic = mockStatic(FirebaseStorage.class)) {
            appStatic.when(() -> FirebaseApp.getInstance()).thenReturn(app);
            authStatic.when(() -> FirebaseAuth.getInstance()).thenReturn(auth);
            storageStatic.when(() -> FirebaseStorage.getInstance()).thenReturn(storage);
            new LocalFirebaseProvider().onCreate();
        }
    }
}
