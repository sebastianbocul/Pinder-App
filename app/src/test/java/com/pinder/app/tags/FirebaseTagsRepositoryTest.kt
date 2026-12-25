package com.pinder.app.tags

import com.pinder.app.FakeFirebase
import com.pinder.app.common.Resource
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FirebaseTagsRepositoryTest {
    private val BIKE = TagsObject("bike", "Any", "20", "30", "100")
    private val firebase = FakeFirebase("me")

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/tags/bike", saved("Any", "20", "30", "100"))
        firebase.set("Tags/bike/me", true)
    }

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun savedTags_areLoaded() {
        assertEquals(listOf(BIKE), shown(FirebaseTagsRepository(firebase.auth, firebase.database)))
    }

    @Test
    fun addedTag_isSavedForMeAndInTheListOfTags() {
        val tags = FirebaseTagsRepository(firebase.auth, firebase.database)
        val music = TagsObject("music", "Male", "18", "99", "50")
        tags.addTag(music)

        assertEquals(saved("Male", "18", "99", "50"), firebase.get("Users/me/tags/music"))
        assertEquals(true, firebase.get("Tags/music/me"))
        assertEquals(listOf(BIKE, music), shown(tags))
    }

    @Test
    fun deletedTag_disappearsEverywhere_butOnlyForMe() {
        firebase.set("Tags/bike/adam", true)
        val tags = FirebaseTagsRepository(firebase.auth, firebase.database)
        tags.deleteTag(BIKE)

        assertFalse(firebase.exists("Users/me/tags/bike"))
        assertEquals(mapOf("adam" to true), firebase.get("Tags/bike"))
        assertEquals(emptyList<Any>(), shown(tags))
    }

    @Test
    fun tagChangedOnAnotherPhone_isUpdated() {
        val tags = FirebaseTagsRepository(firebase.auth, firebase.database)
        firebase.set("Users/me/tags/bike", saved("Female", "25", "35", "10"))

        assertEquals(listOf(TagsObject("bike", "Female", "25", "35", "10")), shown(tags))
    }

    @Test
    fun tagRemovedAndAddedOnAnotherPhone_isShownOnce() {
        val tags = FirebaseTagsRepository(firebase.auth, firebase.database)
        firebase.set("Users/me/tags/bike", null)
        assertEquals(emptyList<Any>(), shown(tags))

        firebase.set("Users/me/tags/bike", saved("Any", "20", "30", "100"))
        assertEquals(listOf(BIKE), shown(tags))
    }

    @Test
    fun withoutTags_theListIsEmpty_insteadOfLoadingForever() {
        firebase.set("Users/me/tags", null)
        assertEquals(emptyList<Any>(), shown(FirebaseTagsRepository(firebase.auth, firebase.database)))
    }

    @Test
    fun tagWithoutUsers_isNotPopularAnyMore() {
        val tags = FirebasePopularTagsRepository(firebase.database)
        firebase.set("Tags/bike", null)
        assertEquals(emptyMap<Any, Any>(), popularity(tags))
    }

    @Test
    fun popularTags_countTheirUsers_andFollowChanges() {
        firebase.set("Tags/music/adam", true)
        val tags = FirebasePopularTagsRepository(firebase.database)
        assertEquals(popularity(1, 1), popularity(tags))

        firebase.set("Tags/bike/adam", true)
        assertEquals(popularity(2, 1), popularity(tags))
    }

    private fun popularity(bike: Int, music: Int): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        result["bike"] = bike
        result["music"] = music
        return result
    }

    private fun popularity(tags: FirebasePopularTagsRepository): Map<String, Int> {
        return tags.allPopularTags.value!!.data!!.associate { it.tagName to it.tagPopularity }
    }

    private fun shown(tags: FirebaseTagsRepository): List<TagsObject> {
        val resource = tags.allTags.value!!
        assertEquals(Resource.Status.SUCCESS, resource.status)
        return resource.data!!
    }

    private fun saved(gender: String, minAge: String, maxAge: String, maxDistance: String): Map<String, Any?> {
        val tag = mutableMapOf<String, Any?>()
        tag["gender"] = gender
        tag["minAge"] = minAge
        tag["maxAge"] = maxAge
        tag["maxDistance"] = maxDistance
        return tag
    }
}
