package com.pinder.app.login

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FirebaseAuthRepositoryTest {
    @Test
    fun newUser_canBeFoundByTheDefaultTag() {
        val updates: Map<String, Any?> = FirebaseAuthRepository.newUserUpdates("me", NewUser("Ania", "Female", "14/05/1997"))

        assertEquals("Ania", updates.get("Users/me/name"))
        assertEquals("Female", updates.get("Users/me/sex"))
        assertEquals("14/05/1997", updates.get("Users/me/dateOfBirth"))
        assertEquals(true, updates.get("Tags/default/me"))
        assertEquals("Male", defaultTag(updates).get("gender"))
    }

    @Test
    fun defaultTag_looksForTheOtherGender() {
        assertEquals("Female", defaultTag(FirebaseAuthRepository.newUserUpdates("me", NewUser("Adam", "Male", "14/05/1997"))).get("gender"))
    }

    private fun defaultTag(updates: Map<String, Any?>): Map<*, *> {
        return (updates["Users/me/tags"] as Map<*, *>)["default"] as Map<*, *>
    }
}
