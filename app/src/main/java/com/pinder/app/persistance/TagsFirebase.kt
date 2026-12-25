package com.pinder.app.persistance

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.pinder.app.models.TagsObject
import com.pinder.app.util.ChildListener
import com.pinder.app.util.Resource
import com.pinder.app.util.readOnce
import com.pinder.app.util.toTag

class TagsFirebase {
    private val tags = ArrayList<TagsObject>()
    private val tagsLD = MutableLiveData<Resource<List<TagsObject>>>()
    private val currentUserId get() = FirebaseAuth.getInstance().currentUser!!.uid
    private val myTagsReference get() = FirebaseDatabase.getInstance().reference.child("Users").child(currentUserId).child("tags")

    /** My tags. */
    val allTags: LiveData<Resource<List<TagsObject>>> get() = tagsLD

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

    fun deleteTag(tag: TagsObject) {
        myTagsReference.child(tag.tagName).removeValue()
        whoUses(tag).removeValue()
        tags.remove(tag)
        publish()
    }

    fun addTag(tag: TagsObject) {
        myTagsReference.child(tag.tagName).updateChildren(mapOf(
                "minAge" to tag.ageMin,
                "maxAge" to tag.ageMax,
                "maxDistance" to tag.distance,
                "gender" to tag.gender))
        whoUses(tag).setValue(true)
    }

    private fun whoUses(tag: TagsObject) =
            FirebaseDatabase.getInstance().reference.child("Tags").child(tag.tagName).child(currentUserId)

    private fun publish() = tagsLD.postValue(Resource.success(tags))
}
