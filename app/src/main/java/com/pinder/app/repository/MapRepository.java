package com.pinder.app.repository;

import androidx.lifecycle.LiveData;

import com.pinder.app.models.MapUser;
import com.pinder.app.persistance.MapFirebase;

import java.util.List;

public class MapRepository {
    private final MapFirebase mapFirebase;

    public MapRepository(MapFirebase mapFirebase) {
        this.mapFirebase = mapFirebase;
    }

    public void start() {
        mapFirebase.start();
    }

    public LiveData<MapUser> getCurrentUser() {
        return mapFirebase.getCurrentUser();
    }

    public LiveData<List<MapUser>> getMatches() {
        return mapFirebase.getMatches();
    }
}
