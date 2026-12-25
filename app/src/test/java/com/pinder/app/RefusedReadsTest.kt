package com.pinder.app

import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.common.SharedPreferencesHelper
import com.pinder.app.matches.FirebaseMatchesRepository
import com.pinder.app.profile.FirebaseProfileRepository
import com.pinder.app.settings.FirebaseSettingsRepository
import com.pinder.app.tags.FirebasePopularTagsRepository
import com.pinder.app.tags.FirebaseTagsRepository
import com.pinder.app.userprofile.FirebaseUserProfileRepository
import com.pinder.app.userprofile.UserProfile
import kotlinx.coroutines.flow.StateFlow
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock

/**
 * When Firebase refuses to read something, the app keeps working and saved data is not changed.
 */
class RefusedReadsTest {
    private val firebase = FakeFirebase("me")
    private val phone = FakePreferences()
    private var saved: Any? = null

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/name", "Ania")
        firebase.set("Users/me/dateOfBirth", "14/05/1997")
        firebase.set("Users/me/images/0/uri", "uri-a")
        firebase.set("Users/me/images/0/name", "a")
        firebase.set("Users/me/tags/bike/gender", "Any")
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1")
        firebase.set("Users/adam/name", "Adam")
        firebase.set("Tags/bike/me", true)
        firebase.set("Geofire/adam/g", "u5")
        saved = firebase.get("")
    }

    @AfterEach
    fun tearDown() {
        assertEquals(saved, firebase.get(""))
        firebase.close()
    }

    @Test
    fun settings_stayEmpty_andAreNotReplacedWithDefaults() {
        firebase.denyReading("Users/me")
        val settings = FirebaseSettingsRepository(firebase.auth, firebase.database, FakePreferences().preferences)

        assertNull(settings.date.value)
    }

    @Test
    fun restartingMatches_changesNothing() {
        val settings = FirebaseSettingsRepository(firebase.auth, firebase.database, FakePreferences().preferences)
        saved = firebase.get("")
        firebase.denyReading("Geofire")
        settings.restartMatches()
        firebase.denyReading("Users")
        settings.addMissingGeofireLocations()
    }

    @Test
    fun profile_staysEmpty_andImagesAreNotLost() {
        firebase.denyReading("Users/me")
        val profile = FirebaseProfileRepository(phone.context, firebase.auth, firebase.database, mock(FirebaseStorage::class.java))
        profile.loadImages()
        profile.setDefault()

        assertNull(profile.name.value)
        assertNull(profile.images.value)
        assertNull(profile.message.value)
    }

    @Test
    fun tags_stayEmpty() {
        firebase.denyReading("Users/me/tags")
        firebase.denyReading("Tags")

        assertNull(FirebaseTagsRepository(firebase.auth, firebase.database).allTags.value)
        assertNull(FirebasePopularTagsRepository(firebase.database).allPopularTags.value)
    }

    @Test
    fun matches_stayEmpty() {
        firebase.denyReading("Users/me")
        val matches = FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database)

        assertNull(matches.matches.value)
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(phone.context))
    }

    @Test
    fun matchWhoCannotBeRead_isNotShown() {
        firebase.denyReading("Users/adam")
        val matches = FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database)

        assertEquals(emptyList<Any>(), matches.matches.value)
    }

    @Test
    fun matchWithoutAName_isShownWithoutIt() {
        firebase.set("Users/adam", mapOf("sex" to "Male"))
        saved = firebase.get("")
        val matches = FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database)

        assertEquals("", matches.matches.value!![0].name)
        assertEquals("", matches.matches.value!![0].profileImageUrl)
    }

    @Test
    fun otherUsersProfile_isShownWithWhatCouldBeRead() {
        firebase.denyReading("Users/adam/images")
        firebase.denyReading("Users/me/connections/matches/adam/mutualTags")
        firebase.denyReading("Users/adam/location")
        val profiles = FirebaseUserProfileRepository(firebase.database, "me")
        val profile: StateFlow<UserProfile?> = profiles.getProfile("adam")

        assertEquals("Adam", profile.value!!.name)
        assertEquals(emptyList<Any>(), profile.value!!.images)
        assertEquals(emptyList<Any>(), profile.value!!.tags)
        assertNull(profile.value!!.distance)
    }

    @Test
    fun matchThatCannotBeRead_countsAsNone() {
        firebase.denyReading("Users/me/connections")
        val profiles = FirebaseUserProfileRepository(firebase.database, "me")
        assertEquals(false, profiles.isMatch("adam").value)
    }
}
