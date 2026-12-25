package com.pinder.app.tags

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.common.ChildListener
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebasePopularTagsRepository(database: DatabaseReference) : PopularTagsRepository {
    private val tags = ArrayList<PopularTagsObject>()
    private val _allPopularTags = MutableStateFlow<Resource<List<PopularTagsObject>>?>(null)

    override val allPopularTags: StateFlow<Resource<List<PopularTagsObject>>?> get() = _allPopularTags

    init {
        database.child("Tags").addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) = update(snapshot)

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) = update(snapshot)

            override fun onChildRemoved(snapshot: DataSnapshot) {
                if (tags.removeAll { it.tagName == snapshot.key }) _allPopularTags.value = Resource.success(tags)
            }
        })
    }

    private fun update(tag: DataSnapshot) {
        val name = tag.key ?: return
        tags.removeAll { it.tagName == name }
        tags += PopularTagsObject(name, tag.childrenCount.toInt())
        _allPopularTags.value = Resource.success(tags)
    }
}
