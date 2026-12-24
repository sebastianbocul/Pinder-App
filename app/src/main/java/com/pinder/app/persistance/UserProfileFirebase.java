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
import com.pinder.app.models.UserProfile;
import com.pinder.app.util.CalculateDistance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads only the fields the profile screen shows, never the whole list of users.
 */
public class UserProfileFirebase {
    private static final String TAG = "UserProfileFirebase";
    private final DatabaseReference databaseReference;
    private final String currentUserId;

    public UserProfileFirebase(DatabaseReference databaseReference, String currentUserId) {
        this.databaseReference = databaseReference;
        this.currentUserId = currentUserId;
    }

    public String getCurrentUserId() {
        return currentUserId;
    }

    public LiveData<UserProfile> getProfile(String userId) {
        String user = "Users/" + userId + "/";
        String me = "Users/" + currentUserId + "/";
        String tags = userId.equals(currentUserId) ? me + "tags" : me + "connections/matches/" + userId + "/mutualTags";
        String[] paths = {user + "name", user + "sex", user + "dateOfBirth", user + "description", user + "images",
                user + "location/locality", user + "location/latitude", user + "location/longitude",
                me + "location/latitude", me + "location/longitude", tags};
        MutableLiveData<UserProfile> profile = new MutableLiveData<>();
        Map<String, DataSnapshot> values = new HashMap<>();
        for (String path : paths) {
            read(path, snapshot -> {
                values.put(path, snapshot);
                // Two paths are the same when I look at my own profile
                if (!values.keySet().containsAll(Arrays.asList(paths))) return;
                List<String> images = new ArrayList<>();
                List<String> tagNames = new ArrayList<>();
                if (values.get(user + "images") != null) {
                    for (DataSnapshot image : values.get(user + "images").getChildren()) {
                        images.add(text(image.child("uri")));
                    }
                }
                if (values.get(tags) != null) {
                    for (DataSnapshot tag : values.get(tags).getChildren()) {
                        tagNames.add(tag.getKey());
                    }
                }
                profile.setValue(new UserProfile(
                        text(values.get(user + "name")),
                        text(values.get(user + "sex")),
                        text(values.get(user + "dateOfBirth")),
                        text(values.get(user + "location/locality")),
                        text(values.get(user + "description")),
                        distance(number(values.get(me + "location/latitude")), number(values.get(me + "location/longitude")),
                                number(values.get(user + "location/latitude")), number(values.get(user + "location/longitude"))),
                        tagNames, images));
            });
        }
        return profile;
    }

    public LiveData<Boolean> isMatch(String userId) {
        MutableLiveData<Boolean> isMatch = new MutableLiveData<>();
        read("Users/" + currentUserId + "/connections/matches/" + userId, snapshot ->
                isMatch.setValue(snapshot != null && snapshot.exists()));
        return isMatch;
    }

    /**
     * Removes the match and its chat for both users, and keeps them from being shown to each other again.
     */
    public void unmatch(String userId) {
        read("Users/" + currentUserId + "/connections/matches/" + userId + "/ChatId", snapshot -> {
            String chatId = snapshot == null || snapshot.getValue() == null ? null : snapshot.getValue().toString();
            databaseReference.updateChildren(unmatchUpdates(currentUserId, userId, chatId), (error, reference) -> {
                if (error != null) {
                    Log.e(TAG, "unmatch: " + error);
                }
            });
        });
    }

    static Map<String, Object> unmatchUpdates(String currentUserId, String userId, @Nullable String chatId) {
        Map<String, Object> updates = new HashMap<>();
        if (chatId != null) {
            updates.put("Chat/" + chatId, null);
            updates.put("ChatMembers/" + chatId, null);
        }
        String mine = "Users/" + currentUserId + "/connections/";
        String theirs = "Users/" + userId + "/connections/";
        updates.put(mine + "matches/" + userId, null);
        updates.put(mine + "yes/" + userId, null);
        updates.put(mine + "nope/" + userId, true);
        updates.put(theirs + "matches/" + currentUserId, null);
        updates.put(theirs + "yes/" + currentUserId, null);
        updates.put(theirs + "nope/" + currentUserId, true);
        return updates;
    }

    @Nullable
    static Double distance(@Nullable Double myLatitude, @Nullable Double myLongitude, @Nullable Double latitude, @Nullable Double longitude) {
        if (myLatitude == null || myLongitude == null || latitude == null || longitude == null) {
            return null;
        }
        return CalculateDistance.distance(myLatitude, myLongitude, latitude, longitude);
    }

    private static String text(@Nullable DataSnapshot snapshot) {
        return snapshot == null || snapshot.getValue() == null ? "" : snapshot.getValue().toString();
    }

    @Nullable
    private static Double number(@Nullable DataSnapshot snapshot) {
        return snapshot != null && snapshot.getValue() instanceof Number ? ((Number) snapshot.getValue()).doubleValue() : null;
    }

    private interface OnRead {
        /**
         * The snapshot is null when the value could not be read.
         */
        void onRead(@Nullable DataSnapshot snapshot);
    }

    private void read(String path, OnRead onRead) {
        databaseReference.child(path).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                onRead.onRead(snapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "read " + path + ": " + error);
                onRead.onRead(null);
            }
        });
    }
}
