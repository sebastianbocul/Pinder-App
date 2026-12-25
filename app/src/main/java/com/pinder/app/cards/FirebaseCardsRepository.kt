package com.pinder.app.cards

import android.content.SharedPreferences
import android.util.Log
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.functions.FirebaseFunctions
import com.pinder.app.common.Resource
import com.pinder.app.common.read
import com.pinder.app.common.toTag
import com.pinder.app.location.LocationRepository
import com.pinder.app.tags.TagsObject
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * @param functions called only when people are searched for on the server
 * @param onlyTag the only tag which people have to share, or null when any of them is enough
 */
class FirebaseCardsRepository(
        private val auth: FirebaseAuth,
        private val database: DatabaseReference,
        private val functions: () -> FirebaseFunctions,
        private val locationRepository: LocationRepository,
        private val preferences: SharedPreferences,
        private val onlyTag: String? = null) : CardsRepository {
    private val _foundCards = MutableStateFlow<Resource<List<Card>>?>(null)
    private val _hasMore = MutableStateFlow(false)
    private val _nearestFirst = MutableStateFlow(false)
    private var myLocation: LatLng? = null

    /** Empty also after a failed search, so that the next one is not skipped. */
    private var searchedTags = emptyList<TagsObject>()
    private var search: PeopleSearch? = null
    private var running: Job? = null
    private val users get() = database.child("Users")
    private val currentUserId get() = auth.currentUser!!.uid

    override val foundCards: StateFlow<Resource<List<Card>>?> get() = _foundCards
    override val hasMore: StateFlow<Boolean> get() = _hasMore
    override val nearestFirst: StateFlow<Boolean> get() = _nearestFirst

    override suspend fun search(again: Boolean): Unit = coroutineScope {
        val location = myLocation ?: locationRepository.findMe() ?: return@coroutineScope
        myLocation = location
        val nearestFirst = async { readNearestFirst() }
        val tags = users.child(currentUserId).child("tags").read()?.children?.mapNotNull { it.toTag() }
                ?.map { it.copy(tagName = it.tagName.lowercase()) }
                ?.filter { onlyTag == null || it.tagName == onlyTag }
        val hadNearestFirst = _nearestFirst.value
        _nearestFirst.value = nearestFirst.await()
        // The order decides who is downloaded first
        val isSame = tags == searchedTags && _nearestFirst.value == hadNearestFirst
        if (tags == null || !again && tags.isNotEmpty() && isSame) return@coroutineScope
        running?.cancel()
        searchedTags = tags
        search = null
        _hasMore.value = false
        if (tags.isEmpty()) _foundCards.value = Resource.emptydata(emptyList())
        else running = launch { start(location, tags) }
    }

    override suspend fun loadMore(): Unit = coroutineScope {
        while (running?.isActive == true) running?.join()
        val search = search ?: return@coroutineScope
        if (_hasMore.value) running = launch { load(search) }
    }

    /** The settings save it on the phone too. */
    private suspend fun readNearestFirst(): Boolean {
        val saved = preferences.getString("sortByDistance", null) ?: users.child(currentUserId).child("sortByDistance").read()?.value
        return saved.toString() == "true"
    }

    private suspend fun start(location: LatLng, tags: List<TagsObject>) {
        _foundCards.value = Resource.loading(emptyList())
        val newSearch = if (isOnServer()) ServerPeopleSearch(functions(), onlyTag)
        else PhonePeopleSearch(database, currentUserId, location, tags, _nearestFirst.value)
        search = newSearch
        load(newSearch)
    }

    /** Set in the Firebase console once the functions are deployed, so that the app does not need an update. */
    private suspend fun isOnServer() = database.child("Settings").child("searchOnServer").read()?.value == true

    private suspend fun load(search: PeopleSearch) {
        try {
            search.findMore()
            _hasMore.value = search.hasMore
            _foundCards.value = Resource.success(search.cards)
        } catch (e: IOException) {
            Log.e(TAG, "load: ", e)
            searchedTags = emptyList()
            _hasMore.value = false
            _foundCards.value = Resource.error(e.toString(), search.cards)
        }
    }

    private companion object {
        const val TAG = "CardsRepository"
    }
}
