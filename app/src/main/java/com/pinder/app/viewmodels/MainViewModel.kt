package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.Card
import com.pinder.app.repository.MainRepository
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import com.pinder.app.util.SortingFunctions

class MainViewModel(private val mainRepository: MainRepository) : ViewModel() {
    @JvmField
    var mediatorLiveData = MediatorLiveData<Resource<ArrayList<Card>>>()

    val newMatch: LiveData<Event<Card>> get() = mainRepository.newMatch

    /** People who like me come first. Each call returns new LiveData with its own list of cards. */
    fun getCardsArrayLD(): LiveData<Resource<ArrayList<Card>>> {
        val sorted = MediatorLiveData<Resource<ArrayList<Card>>>()
        sorted.addSource(mainRepository.cardsArrayLD) {
            val cards = it.data.orEmpty()
            val sortedCards = if (mainRepository.sortByDistanceString == "true") {
                SortingFunctions.sortCollectionByLikesMeThenDistance(cards)
            } else {
                SortingFunctions.sortCollectionByLikesMe(cards)
            }
            sorted.postValue(Resource(it.status, sortedCards, it.message))
        }
        mediatorLiveData = sorted
        return sorted
    }

    fun removeFirstObjectInAdapter() {
        val cards = mediatorLiveData.value ?: return
        val list = cards.data ?: return
        if (list.isEmpty()) return
        list.removeAt(0)
        mediatorLiveData.postValue(if (list.isEmpty()) Resource.emptydata(list) else cards)
    }

    fun fetchDataOrUpdateLocationAndFetchData() = mainRepository.fetchDataOrUpdateLocationAndFetchData()

    fun like(card: Card) = mainRepository.like(card)

    fun dislike(card: Card) = mainRepository.dislike(card)

    fun updateToken() = mainRepository.updateToken()

    fun checkUserStatus() = mainRepository.checkUserStatus()
}
