package com.pinder.app.viewmodels;

import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.pinder.app.repository.SettingsRepository;
import com.pinder.app.util.Resource;

public class SettingsViewModel extends ViewModel {
    private SettingsRepository settingsRepository;

    public SettingsViewModel(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    public void updateMyDb(Boolean dateValid, int logoutFlag) {
        settingsRepository.updateMyDb(dateValid,logoutFlag);
    }

    public LiveData<Resource<String>> getDate() {
        return settingsRepository.getDate();
    }

    public LiveData<Resource<Boolean>> getSortByDistance() {
       return settingsRepository.getSortByDistance();
    }

    public LiveData<Resource<Boolean>> getShowMyLocation() {
        return settingsRepository.getShowMyLocation();
    }

    public void setDate(String date) {
        settingsRepository.setDate(date);
    }

    public void setSortByDistance(Boolean bool, SharedPreferences prefs) {
        prefs.edit().putString("sortByDistance", bool.toString()).apply();
        settingsRepository.setSortByDistance(bool);
    }

    public void setShowMyLocation(Boolean bool) {
        settingsRepository.setShowMyLocation(bool);
    }

    public void deleteAccount() {
        settingsRepository.deleteAccount();
    }

    public void restartMatches() {
        settingsRepository.restartMatches();
    }

    public void signOut() {
        settingsRepository.signOut();
    }

    public void addMissingGeofireLocations() {
        settingsRepository.addMissingGeofireLocations();
    }

    public LiveData<Resource<Integer>> getLogoutLiveData() {
        return settingsRepository.getLogoutLiveData();
    }
}
