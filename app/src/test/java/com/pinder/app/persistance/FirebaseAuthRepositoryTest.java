package com.pinder.app.persistance;

import com.pinder.app.models.NewUser;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FirebaseAuthRepositoryTest {
    @Test
    void newUser_canBeFoundByTheDefaultTag() {
        Map<String, Object> updates = FirebaseAuthRepository.newUserUpdates("me", new NewUser("Ania", "Female", "14/05/1997"));

        assertEquals("Ania", updates.get("Users/me/name"));
        assertEquals("Female", updates.get("Users/me/sex"));
        assertEquals("14/05/1997", updates.get("Users/me/dateOfBirth"));
        assertEquals(true, updates.get("Tags/default/me"));
        assertEquals("Male", defaultTag(updates).get("gender"));
    }

    @Test
    void defaultTag_looksForTheOtherGender() {
        assertEquals("Female", defaultTag(FirebaseAuthRepository.newUserUpdates("me", new NewUser("Adam", "Male", "14/05/1997"))).get("gender"));
    }

    private static Map<?, ?> defaultTag(Map<String, Object> updates) {
        return (Map<?, ?>) ((Map<?, ?>) updates.get("Users/me/tags")).get("default");
    }
}
