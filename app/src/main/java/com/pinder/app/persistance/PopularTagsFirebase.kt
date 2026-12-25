package com.pinder.app.persistance

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.pinder.app.models.PopularTagsObject
import com.pinder.app.util.ChildListener
import com.pinder.app.util.Resource

class PopularTagsFirebase {
    private val tags = ArrayList<PopularTagsObject>()
    private val tagsLD = MutableLiveData<Resource<List<PopularTagsObject>>>()

    /** All tags with the number of people who use them. */
    val allPopularTags: LiveData<Resource<List<PopularTagsObject>>> get() = tagsLD

    init {
        FirebaseDatabase.getInstance().reference.child("Tags").addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) = update(snapshot)

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) = update(snapshot)

            override fun onChildRemoved(snapshot: DataSnapshot) {
                if (tags.removeAll { it.tagName == snapshot.key }) tagsLD.postValue(Resource.success(tags))
            }
        })
    }

    private fun update(tag: DataSnapshot) {
        val name = tag.key ?: return
        tags.removeAll { it.tagName == name }
        tags += PopularTagsObject(name, tag.childrenCount.toInt())
        tagsLD.postValue(Resource.success(tags))
    }
}
