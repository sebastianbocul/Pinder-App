package com.pinder.app.viewmodels;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.pinder.app.persistance.ProfileFirebase;
import com.pinder.app.repository.ProfileRepository;
import com.pinder.app.models.ProfileMessage;
import com.pinder.app.util.Event;
import com.pinder.app.util.Resource;

import java.util.ArrayList;

public class ProfileViewModel extends ViewModel {
    private ProfileRepository profileRepository;

    public ProfileViewModel(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public LiveData<Resource<String>> getName() {
        return profileRepository.getName();
    }

    public LiveData<Resource<String>> getDescription() {
        return profileRepository.getDescription();
    }
    public LiveData<Resource<ArrayList<String>>> getImages() {
        return profileRepository.getImages();
    }

    /**
     * Saves the profile if it was edited. Before the profile is loaded there is nothing to compare
     * with, and saving would replace it with empty fields.
     */
    public void saveUserInformation(String nameEdt, String descriptionEdt) {
        String savedName = getData(getName());
        String savedDescription = getData(getDescription());
        if (savedName == null) return;
        if (nameEdt.equals(savedName) && descriptionEdt.equals(savedDescription == null ? "" : savedDescription)) return;
        profileRepository.saveUserInformation(nameEdt, descriptionEdt);
    }

    private static String getData(LiveData<Resource<String>> liveData) {
        Resource<String> resource = liveData.getValue();
        return resource == null ? null : resource.data;
    }

    public void deleteImage() {
        profileRepository.deleteImage();
    }

    public void setImagePosition(int position) {
        profileRepository.setImagePosition(position);
    }

    public void loadImages() {
        profileRepository.loadImages();
    }

    public void setDefault() {
        profileRepository.setDefault();
    }

    public void addImage(Uri resultUri) {
        profileRepository.addImage(resultUri);
    }

    public LiveData<Event<ProfileMessage>> getMessage() {
        return profileRepository.getMessage();
    }

    public MutableLiveData<Boolean> getShowProgressBar() {
        return profileRepository.getShowProgressBar();
    }
}
