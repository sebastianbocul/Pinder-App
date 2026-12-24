package com.pinder.app.repository;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.pinder.app.persistance.ProfileFirebase;
import com.pinder.app.models.ProfileMessage;
import com.pinder.app.util.Event;
import com.pinder.app.util.Resource;
import java.util.ArrayList;

public class ProfileRepository {
    private ProfileFirebase profileFirebase;
    public ProfileRepository(ProfileFirebase profileFirebase) {
        this.profileFirebase = profileFirebase;
    }

    public LiveData<Resource<String>> getName() {
        return profileFirebase.getName();
    }

    public LiveData<Resource<String>> getDescription() {
        return profileFirebase.getDescription();
    }

    public LiveData<Resource<ArrayList<String>>> getImages() {
        return profileFirebase.getImages();
    }

    public void saveUserInformation(String nameEdt, String descriptionEdt) {
        profileFirebase.saveUserInformation(nameEdt, descriptionEdt);
    }

    public void deleteImage() {
        profileFirebase.deleteImage();
    }

    public void setImagePosition(int position) {
        profileFirebase.setImagePosition(position);
    }

    public void loadImages() {
        profileFirebase.loadImages();
    }

    public void setDefault() {
        profileFirebase.setDefault();
    }

    public void addImage(Uri resultUri) {
        profileFirebase.addImage(resultUri);
    }

    public LiveData<Event<ProfileMessage>> getMessage() {
        return profileFirebase.getMessage();
    }

    public MutableLiveData<Boolean> getShowProgressBar() {
        return profileFirebase.getShowProgressBar();
    }
}
