package com.pinder.app.persistance

import android.content.Context
import android.location.Address
import android.preference.PreferenceManager
import android.util.Log
import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.firebase.geofire.GeoQueryEventListener
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import com.pinder.app.models.Card
import com.pinder.app.models.TagsObject
import com.pinder.app.ui.dialogs.SharedPreferencesHelper
import com.pinder.app.util.Event
import com.pinder.app.util.GeoFireLocation
import com.pinder.app.util.MultiTaskHandler
import com.pinder.app.util.Resource
import com.pinder.app.util.SortingFunctions
import com.pinder.app.util.StringDateToAge
import com.pinder.app.util.ValidateUserByPreferences
import com.pinder.app.util.readOnce
import com.pinder.app.util.text
import com.pinder.app.util.toTag
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Finds people to show on the cards: first those who like me, then others who are near. */
class MainFirebase(private val context: Context, private val deviceLocation: DeviceLocation) {
    private val cards = ArrayList<Card>()
    private val _foundCards = MutableStateFlow<Resource<ArrayList<Card>>?>(null)
    private val _newMatch = MutableStateFlow<Event<Card>?>(null)
    private val myInfo = HashMap<String, String>()
    private val usersWhoLikeMe = HashSet<String>()

    /** The tags people were last searched with, and the ones just loaded. */
    private var myTags = ArrayList<TagsObject>()
    private val loadedTags = ArrayList<TagsObject>()
    private var myLocation: LatLng? = null
    private var signedInUserId: String? = null
    private val database get() = FirebaseDatabase.getInstance().reference
    private val users get() = database.child("Users")
    private val currentUserId get() = FirebaseAuth.getInstance().currentUser!!.uid

    val foundCards: StateFlow<Resource<ArrayList<Card>>?> get() = _foundCards
    val newMatch: StateFlow<Event<Card>?> get() = _newMatch

    /** "true", "false", or "notFound" when the user has not chosen yet. */
    var sortByDistance = "false"
        private set

    fun fetchDataOrUpdateLocationAndFetchData() {
        if (myLocation == null) updateLocation() else updateMyTagsAndPreferences()
    }

    private fun updateMyTagsAndPreferences() {
        Completable.mergeArray(loadMyTags(), loadSortByDistance())
                .subscribeOn(Schedulers.computation())
                .subscribe({
                    if (myTags != loadedTags) {
                        myTags = ArrayList(loadedTags)
                        loadedTags.clear()
                        findUsers()
                    }
                }, { Log.e(TAG, "updateMyTagsAndPreferences: ", it) })
    }

    /** Never completes when there are no tags, because then there is nobody to look for. */
    private fun loadMyTags() = Completable.create { emitter ->
        loadedTags.clear()
        users.child(currentUserId).child("tags").readOnce { tags ->
            if (tags.exists()) {
                tags.children.mapNotNullTo(loadedTags) { tag -> tag.toTag()?.let { it.copy(tagName = it.tagName.lowercase()) } }
                emitter.onComplete()
            } else {
                myTags.clear()
                cards.clear()
                _foundCards.value = Resource.emptydata(cards)
            }
        }
    }

    private fun loadSortByDistance() = Completable.create { emitter ->
        sortByDistance = PreferenceManager.getDefaultSharedPreferences(context).getString("sortByDistance", null) ?: "notFound"
        if (sortByDistance == "true" || sortByDistance == "false") {
            emitter.onComplete()
        } else {
            users.child(currentUserId).child("sortByDistance").readOnce {
                if (it.exists()) sortByDistance = it.value.toString()
                emitter.onComplete()
            }
        }
    }

    private fun findUsers() {
        cards.clear()
        _foundCards.value = Resource.loading(cards)
        Completable.concatArray(loadMyInfo(), loadUsersWhoLikeMe(), loadUsersInRange())
                .subscribeOn(Schedulers.io())
                .subscribe({ _foundCards.value = Resource.success(cards) }, {
                    Log.e(TAG, "findUsers: ", it)
                    _foundCards.value = Resource.error(it.toString(), cards)
                })
    }

    private fun loadMyInfo() = Completable.create { emitter ->
        users.child(currentUserId).readOnce(onRefused = { emitter.onComplete() }) { me ->
            me.text("sex")?.let { myInfo["sex"] = it }
            me.text("dateOfBirth")?.let { myInfo["age"] = StringDateToAge().stringDateToAge(it).toString() }
            emitter.onComplete()
        }
    }

    private fun loadUsersWhoLikeMe() = Completable.create { emitter ->
        val myId = currentUserId
        users.child(myId).child("connections").readOnce(onRefused = { emitter.onComplete() }) { connections ->
            val ids = connections.child("yes").children.mapNotNull { it.key }
            if (ids.isEmpty()) emitter.onComplete()
            val tasks = object : MultiTaskHandler(ids.size) {
                override fun onAllTasksCompleted() = emitter.onComplete()
            }
            val skip = { _: DatabaseError -> tasks.taskComplete() }
            for (id in ids) {
                if (connections.child("matches").hasChild(id)) {
                    tasks.taskComplete()
                    continue
                }
                users.child(id).child("connections").child("nope").child(myId).readOnce(skip) { rejected ->
                    if (rejected.exists()) {
                        tasks.taskComplete()
                        return@readOnce
                    }
                    users.child(id).readOnce(skip) { user ->
                        usersWhoLikeMe += id
                        addCard(user, likesMe = true)
                        tasks.taskComplete()
                    }
                }
            }
        }
    }

    private fun loadUsersInRange() = Completable.create { emitter ->
        val location = myLocation!!
        myTags = SortingFunctions.sortTagsCollectionByDistance(myTags)
        val range = myTags.last().distance.toDouble()
        val ids = ArrayList<String>()
        GeoFire(database.child("Geofire")).queryAtLocation(GeoLocation(location.latitude, location.longitude), range)
                .addGeoQueryEventListener(object : GeoQueryEventListener {
                    override fun onKeyEntered(key: String, location: GeoLocation) {
                        ids += key
                    }

                    override fun onKeyExited(key: String) {}

                    override fun onKeyMoved(key: String, location: GeoLocation) {}

                    override fun onGeoQueryReady() {
                        val tasks = object : MultiTaskHandler(ids.size) {
                            override fun onAllTasksCompleted() = emitter.onComplete()
                        }
                        for (id in ids.toList()) {
                            users.child(id).readOnce(onRefused = { tasks.taskComplete() }) { user ->
                                if (isNew(user)) addCard(user, likesMe = false)
                                tasks.taskComplete()
                            }
                        }
                    }

                    override fun onGeoQueryError(error: DatabaseError) {
                        emitter.onError(Throwable("onGeoQueryError"))
                    }
                })
    }

    /** Whether it is somebody else, whom I have not answered yet and who is not among those who like me. */
    private fun isNew(user: DataSnapshot): Boolean {
        val myId = currentUserId
        val connections = user.child("connections")
        return user.key != myId && user.key !in usersWhoLikeMe &&
                !connections.child("nope").hasChild(myId) && !connections.child("yes").hasChild(myId)
    }

    private fun addCard(user: DataSnapshot, likesMe: Boolean) {
        cards += ValidateUserByPreferences.validateUserByPreferences(user, likesMe, myLocation!!, myTags, myInfo) ?: return
    }

    fun like(card: Card) {
        val myId = currentUserId
        users.child(card.userId).child("connections").child("yes").child(myId).setValue(true)
        users.child(myId).child("connections").child("yes").child(card.userId).readOnce { likesMe ->
            if (!likesMe.exists()) return@readOnce
            val chatId = database.child("Chat").push().key!!
            database.updateChildren(matchUpdates(myId, card.userId, chatId, card.mutualTagsMap)) { error, _ ->
                if (error != null) Log.e(TAG, "like: $error")
            }
            _newMatch.value = Event(card)
        }
    }

    fun dislike(card: Card) {
        users.child(card.userId).child("connections").child("nope").child(currentUserId).setValue(true)
    }

    /** Remembers who is signed in, also on the phone, where notifications check it. */
    fun checkUserStatus() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        signedInUserId = userId
        SharedPreferencesHelper.setCurrentUserID(context, userId)
    }

    fun updateToken() {
        FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    signedInUserId?.let { database.child("Tokens").child(it).child("token").setValue(token) }
                }
                .addOnFailureListener { Log.w(TAG, "updateToken: ", it) }
    }

    private fun updateLocation() {
        val myId = currentUserId
        val locations = database.child("Geofire")
        deviceLocation.getLastLocation { area, place ->
            if (area == null) {
                locations.child(myId).child("l").readOnce { saved ->
                    if (saved.exists()) onLocation(GeoFireLocation.toLatLng(saved))
                }
            } else {
                GeoFire(locations).setLocation(myId, GeoLocation(area.latitude, area.longitude)) { _, _ -> }
                users.child(myId).child("location").updateChildren(locationUpdates(area, place))
                onLocation(area)
            }
        }
    }

    private fun onLocation(location: LatLng) {
        myLocation = location
        updateMyTagsAndPreferences()
    }

    companion object {
        private const val TAG = "MainFirebase"

        /** ChatMembers lets the database rules open the chat only to these two users. */
        @JvmStatic
        fun matchUpdates(currentUserId: String, userId: String, chatId: String, mutualTags: Map<String, Boolean>): Map<String, Any?> {
            val match = mapOf("ChatId" to chatId, "mutualTags" to mutualTags)
            return mapOf(
                    "ChatMembers/$chatId" to mapOf(currentUserId to true, userId to true),
                    "Users/$currentUserId/connections/matches/$userId" to match,
                    "Users/$userId/connections/matches/$currentUserId" to match)
        }

        @JvmStatic
        fun locationUpdates(area: LatLng, place: Address?): Map<String, Any?> = mapOf(
                "latitude" to area.latitude,
                "longitude" to area.longitude,
                "countryName" to (place?.countryName ?: "Not found"),
                "locality" to (place?.locality ?: "Not found"),
                // Earlier versions saved the street address, which every user could read
                "address" to null)
    }
}
