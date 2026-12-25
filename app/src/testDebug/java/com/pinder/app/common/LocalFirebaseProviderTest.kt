package com.pinder.app.common

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

class LocalFirebaseProviderTest {
    private val auth = mock(FirebaseAuth::class.java)
    private val storage = mock(FirebaseStorage::class.java)
    private val functions = mock(FirebaseFunctions::class.java)

    @Test
    fun placeholderProject_usesTheEmulators() {
        start("demo-pinder")
        verify(auth).useEmulator("10.0.2.2", 9099)
        verify(storage).useEmulator("10.0.2.2", 9199)
        verify(functions).useEmulator("10.0.2.2", 5001)
    }

    @Test
    fun realProject_isNeverRedirected() {
        start("pinder-1234")
        start(null)
        verify(auth, never()).useEmulator(any(), anyInt())
        verify(storage, never()).useEmulator(any(), anyInt())
        verify(functions, never()).useEmulator(anyString(), anyInt())
    }

    private fun start(projectId: String?) {
        val options = mock(FirebaseOptions::class.java)
        whenever(options.projectId).thenReturn(projectId)
        val app = mock(FirebaseApp::class.java)
        whenever(app.options).thenReturn(options)
        // FirebaseFunctions.getInstance() is not static in Kotlin. It asks the app for this hidden class
        val component = Class.forName("com.google.firebase.functions.FunctionsMultiResourceComponent")
        val componentMock: Any = mock(component) { functions }
        whenever(app.get(component)).thenReturn(componentMock)
        val appStatic = mockStatic(FirebaseApp::class.java)
        val authStatic = mockStatic(FirebaseAuth::class.java)
        val storageStatic = mockStatic(FirebaseStorage::class.java)
        try {
            appStatic.`when`<Any> { FirebaseApp.getInstance() }.thenReturn(app)
            authStatic.`when`<Any> { FirebaseAuth.getInstance() }.thenReturn(auth)
            storageStatic.`when`<Any> { FirebaseStorage.getInstance() }.thenReturn(storage)
            LocalFirebaseProvider().onCreate()
        } finally {
            listOf(appStatic, authStatic, storageStatic).forEach { it.close() }
        }
    }
}
