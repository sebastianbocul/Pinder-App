package com.pinder.app.persistance

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.models.TagsObject
import com.pinder.app.repository.TagsRepository
import com.pinder.app.util.ChildListener
import com.pinder.app.util.Resource
import com.pinder.app.util.readOnce
import com.pinder.app.util.toTag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebaseTagsRepository(private val auth: FirebaseAuth, private val database: DatabaseReference) : TagsRepository {
    private val tags = ArrayList<TagsObject>()
    private val _allTags = MutableStateFlow<Resource<List<TagsObject>>?>(null)
    private val currentUserId get() = auth.currentUser!!.uid
    private val myTagsReference get() = database.child("Users").child(currentUserId).child("tags")

    override val allTags: StateFlow<Resource<List<TagsObject>>?> get() = _allTags

    init {
        myTagsReference.addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val added = snapshot.toTag() ?: return
                tags.removeAll { it.tagName == added.tagName }
                tags += added
                publish()
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                val changed = snapshot.toTag() ?: return
                tags.replaceAll { if (it.tagName == changed.tagName) changed else it }
                publish()
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                if (tags.removeAll { it.tagName == snapshot.key }) publish()
            }
        })
        // Comes after the tags above; without any tags it is the only sign that they are loaded
        myTagsReference.readOnce { publish() }
    }

    override fun deleteTag(tag: TagsObject) {
        myTagsReference.child(tag.tagName).removeValue()
        whoUses(tag).removeValue()
        tags.remove(tag)
        publish()
    }

    override fun addTag(tag: TagsObject) {
        myTagsReference.child(tag.tagName).updateChildren(mapOf(
                "minAge" to tag.ageMin,
                "maxAge" to tag.ageMax,
                "maxDistance" to tag.distance,
                "gender" to tag.gender))
        whoUses(tag).setValue(true)
    }

    private fun whoUses(tag: TagsObject) =
            database.child("Tags").child(tag.tagName).child(currentUserId)

    private fun publish() {
        _allTags.value = Resource.success(tags)
    }
}
