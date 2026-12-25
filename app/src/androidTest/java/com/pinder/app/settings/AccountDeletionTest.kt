package com.pinder.app.settings

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.DeviceTest
import com.pinder.app.LocalFirebase
import com.pinder.app.common.Resource.Status
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The debug version has no button for it, so that nobody deletes the test account by accident. */
class AccountDeletionTest : DeviceTest() {
    @Test
    fun account_isDeletedOnlyWithTheRightPassword() {
        val adam = addMatch("Adam", messages = arrayOf(false to "Coffee on Saturday?"))
        openApp()
        openTab("Matches")
        see("Coffee on Saturday?")
        val account = FirebaseAccountRepository(FirebaseAuth.getInstance(), FirebaseDatabase.getInstance().reference, FirebaseStorage.getInstance())
        assertTrue(account.hasPassword)

        account.delete("something else")
        waitUntil("the wrong password is refused") { account.deletion.value?.status == Status.ERROR }
        assertEquals("Wrong password", account.deletion.value?.message)
        assertTrue(LocalFirebase.exists("Users/$myId/name"))

        account.delete(password)
        waitUntil("the account is deleted") { account.deletion.value?.status == Status.SUCCESS }
        assertNull(LocalFirebase.findAccount(myEmail))
        for (path in listOf("Users/$myId", "Users/$adam/connections/matches/$myId", "Chat/${chatWith(adam)}")) waitForData(path, null)
    }
}
