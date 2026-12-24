package com.pinder.app.repository;

import androidx.lifecycle.LiveData;

import com.pinder.app.models.Card;
import com.pinder.app.persistance.MainFirebase;
import com.pinder.app.util.Event;
import com.pinder.app.util.Resource;

import java.util.ArrayList;

public class MainRepository {
    public MainFirebase mainFirebase;
    private static final String TAG = "MainRepository";
    public MainRepository(MainFirebase mainFirebase) {
        this.mainFirebase = mainFirebase;
    }

    public LiveData<Resource<ArrayList<Card>>> getCardsArrayLD() {
        return mainFirebase.getCardsArrayLD();
    }

    public void fetchDataOrUpdateLocationAndFetchData() {
        mainFirebase.fetchDataOrUpdateLocationAndFetchData();
    }

    public void like(Card card) {
        mainFirebase.like(card);
    }

    public LiveData<Event<Card>> getNewMatch() {
        return mainFirebase.getNewMatch();
    }

    public void updateToken() {
        mainFirebase.updateToken();
    }

    public void checkUserStatus() {
        mainFirebase.checkUserStatus();
    }

    public void dislike(Card card) {
        mainFirebase.dislike(card);
    }

    public String getSortByDistanceString(){
        return mainFirebase.getSortByDistance();
    }
}
