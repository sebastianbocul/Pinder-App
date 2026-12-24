package com.pinder.app.persistance;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.pinder.app.models.MapUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads only what the map shows: a few fields of the current user and of their matches.
 * The location of a match who hides it is never downloaded.
 */
public class MapFirebase {
    private static final String TAG = "MapFirebase";
    private static final String NAME = "name";
    private static final String IMAGE = "profileImageUrl";
    private static final String LATITUDE = "location/latitude";
    private static final String LONGITUDE = "location/longitude";
    private static final String[] SHOWN_FIELDS = {NAME, IMAGE, LATITUDE, LONGITUDE};

    private final DatabaseReference usersReference;
    private final String currentUserId;
    private final MutableLiveData<MapUser> currentUserLD = new MutableLiveData<>();
    private final MutableLiveData<List<MapUser>> matchesLD = new MutableLiveData<>();
    private final Map<String, WatchedUser> matches = new LinkedHashMap<>();
    private WatchedUser currentUser;
    private FieldListener matchesListener;

    public MapFirebase(DatabaseReference usersReference, String currentUserId) {
        this.usersReference = usersReference;
        this.currentUserId = currentUserId;
    }

    public void start() {
        if (currentUser != null) return;
        currentUser = new WatchedUser(currentUserId, true);
        currentUser.start();
        matchesListener = new FieldListener(usersReference.child(currentUserId).child("connections/matches"), this::updateMatches);
    }

    public void stop() {
        if (currentUser == null) return;
        currentUser.stop();
        matchesListener.stop();
        for (WatchedUser match : matches.values()) {
            match.stop();
        }
        matches.clear();
    }

    public LiveData<MapUser> getCurrentUser() {
        return currentUserLD;
    }

    /**
     * Matches who show their location.
     */
    public LiveData<List<MapUser>> getMatches() {
        return matchesLD;
    }

    private void updateMatches(DataSnapshot snapshot) {
        Set<String> ids = new HashSet<>();
        for (DataSnapshot match : snapshot.getChildren()) {
            ids.add(match.getKey());
        }
        for (String id : new ArrayList<>(matches.keySet())) {
            if (!ids.contains(id)) {
                matches.remove(id).stop();
            }
        }
        for (String id : ids) {
            if (!matches.containsKey(id)) {
                WatchedUser match = new WatchedUser(id, false);
                matches.put(id, match);
                match.start();
            }
        }
        publish();
    }

    private void publish() {
        MapUser me = currentUser.toMapUser();
        if (me != null) {
            currentUserLD.setValue(me);
        }
        List<MapUser> visible = new ArrayList<>();
        for (WatchedUser match : matches.values()) {
            MapUser user = match.toMapUser();
            if (user != null) {
                visible.add(user);
            }
        }
        matchesLD.setValue(visible);
    }

    private class WatchedUser {
        private final String userId;
        private final boolean isCurrentUser;
        private final DatabaseReference reference;
        private final Map<String, Object> values = new HashMap<>();
        private final List<FieldListener> fieldListeners = new ArrayList<>();
        private FieldListener visibilityListener;
        private boolean showsLocation = false;

        WatchedUser(String userId, boolean isCurrentUser) {
            this.userId = userId;
            this.isCurrentUser = isCurrentUser;
            this.reference = usersReference.child(userId);
        }

        void start() {
            if (isCurrentUser) {
                listenToFields();
            }
            visibilityListener = new FieldListener(reference.child("showMyLocation"), snapshot -> {
                showsLocation = snapshot.getValue() != null && "true".equals(snapshot.getValue().toString());
                if (!isCurrentUser) {
                    if (showsLocation) {
                        listenToFields();
                    } else {
                        stopFields();
                    }
                }
                publish();
            });
        }

        void stop() {
            visibilityListener.stop();
            stopFields();
        }

        private void listenToFields() {
            if (!fieldListeners.isEmpty()) return;
            for (String field : SHOWN_FIELDS) {
                fieldListeners.add(new FieldListener(reference.child(field), snapshot -> {
                    values.put(field, snapshot.getValue());
                    publish();
                }));
            }
        }

        private void stopFields() {
            for (FieldListener listener : fieldListeners) {
                listener.stop();
            }
            fieldListeners.clear();
            values.clear();
        }

        /**
         * Returns null until everything needed for a marker is loaded.
         */
        @Nullable
        MapUser toMapUser() {
            Object latitude = values.get(LATITUDE);
            Object longitude = values.get(LONGITUDE);
            Object name = values.get(NAME);
            Object image = values.get(IMAGE);
            if (!(latitude instanceof Number) || !(longitude instanceof Number) || name == null) {
                return null;
            }
            return new MapUser(userId, name.toString(), image == null ? "default" : image.toString(),
                    ((Number) latitude).doubleValue(), ((Number) longitude).doubleValue(), showsLocation);
        }
    }

    private interface OnValue {
        void onValue(DataSnapshot snapshot);
    }

    private static class FieldListener implements ValueEventListener {
        private final DatabaseReference reference;
        private final OnValue onValue;

        FieldListener(DatabaseReference reference, OnValue onValue) {
            this.reference = reference;
            this.onValue = onValue;
            reference.addValueEventListener(this);
        }

        void stop() {
            reference.removeEventListener(this);
        }

        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            onValue.onValue(snapshot);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            Log.d(TAG, "onCancelled: " + error);
        }
    }
}
