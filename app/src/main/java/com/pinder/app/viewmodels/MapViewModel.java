package com.pinder.app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.pinder.app.models.MapUser;
import com.pinder.app.repository.MapRepository;

import java.util.List;

public class MapViewModel extends ViewModel {
    private final MapRepository mapRepository;

    public MapViewModel(MapRepository mapRepository) {
        this.mapRepository = mapRepository;
        mapRepository.start();
    }

    public LiveData<MapUser> getCurrentUser() {
        return mapRepository.getCurrentUser();
    }

    public LiveData<List<MapUser>> getMatches() {
        return mapRepository.getMatches();
    }
}
