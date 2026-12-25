package com.pinder.app.map

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import java.util.TreeSet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class FirebaseMapRepositoryTest {
    private val listeners = mutableMapOf<String, ValueEventListener>()
    private lateinit var mapFirebase: FirebaseMapRepository

    @BeforeEach
    fun setup() {
        mapFirebase = FirebaseMapRepository(reference("Users"), "me")
        mapFirebase.start()
        send("Users/me/name", "Ania")
        send("Users/me/location/latitude", 52.0)
        send("Users/me/location/longitude", 21.0)
    }

    @Test
    fun onlyNeededFieldsAreRead() {
        sendMatches("adam")
        send("Users/adam/showMyLocation", true)

        val expected: TreeSet<String> = TreeSet()
        for (user in arrayOf<String>("me", "adam")) {
            for (field in arrayOf<String>("showMyLocation", "name", "profileImageUrl", "location/latitude", "location/longitude")) {
                expected.add("Users/$user/" + field)
            }
        }
        expected.add("Users/me/connections/matches")
        assertEquals(expected, TreeSet(listeners.keys))
    }

    @Test
    fun locationOfHiddenMatch_isNeverRead() {
        sendMatches("adam")
        send("Users/adam/showMyLocation", false)

        assertTrue(listeners.containsKey("Users/adam/showMyLocation"))
        assertTrue(listeners.keys.none { path -> path.startsWith("Users/adam/location") })
        assertTrue(mapFirebase.matches.value!!.isEmpty())
    }

    @Test
    fun visibleMatch_isShown_evenWithoutPicture() {
        showAdam()

        val matches = mapFirebase.matches.value!!
        assertEquals(1, matches.size)
        assertEquals("Adam", matches[0].name)
        assertEquals("default", matches[0].profileImageUrl)
        assertEquals(52.5, matches[0].latitude)
        assertEquals(21.5, matches[0].longitude)
    }

    @Test
    fun matchWhoHidesLocation_disappears() {
        showAdam()
        send("Users/adam/showMyLocation", false)

        assertTrue(mapFirebase.matches.value!!.isEmpty())
        assertTrue(listeners.keys.none { path -> path.startsWith("Users/adam/location") })
    }

    @Test
    fun removedMatch_disappears() {
        showAdam()
        sendMatches()

        assertTrue(mapFirebase.matches.value!!.isEmpty())
        assertTrue(listeners.keys.none { path -> path.startsWith("Users/adam") })
    }

    @Test
    fun currentUser_isShown_evenWhenHidden() {
        send("Users/me/showMyLocation", false)

        val me = mapFirebase.currentUser.value
        assertEquals("Ania", me!!.name)
        assertEquals(52.0, me!!.latitude)
        assertEquals(21.0, me!!.longitude)
    }

    @Test
    fun stop_removesEveryListener() {
        showAdam()
        mapFirebase.stop()

        assertTrue(listeners.isEmpty())
    }

    private fun showAdam() {
        sendMatches("adam")
        send("Users/adam/showMyLocation", true)
        send("Users/adam/name", "Adam")
        send("Users/adam/location/latitude", 52.5)
        send("Users/adam/location/longitude", 21.5)
    }

    private fun sendMatches(vararg ids: String) {
        val children = mutableListOf<DataSnapshot>()
        for (id in ids) {
            val child = mock(DataSnapshot::class.java)
            whenever(child.key).thenReturn(id)
            children.add(child)
        }
        val snapshot = mock(DataSnapshot::class.java)
        whenever(snapshot.children).thenReturn(children)
        listeners.get("Users/me/connections/matches")!!.onDataChange(snapshot)
    }

    private fun send(path: String, value: Any) {
        val snapshot = mock(DataSnapshot::class.java)
        whenever(snapshot.value).thenReturn(value)
        listeners.get(path)!!.onDataChange(snapshot)
    }

    private fun reference(path: String): DatabaseReference {
        val reference = mock(DatabaseReference::class.java)
        whenever(reference.child(anyString())).thenAnswer { reference(path + "/" + it.getArgument(0)) }
        whenever(reference.addValueEventListener(any())).thenAnswer {
            listeners[path] = it.getArgument(0)
            it.getArgument(0)
        }
        doAnswer { listeners.remove(path, it.getArgument<ValueEventListener>(0)) }
                .`when`(reference).removeEventListener(any(ValueEventListener::class.java))
        return reference
    }
}
