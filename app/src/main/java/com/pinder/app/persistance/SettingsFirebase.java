package com.pinder.app.persistance;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.pinder.app.models.SettingInfoObject;
import com.pinder.app.util.ApproximateLocation;
import com.pinder.app.util.Resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SettingsFirebase implements SettingsFirebaseDao {
    private static final String TAG = "SettingsFirebase";
    private SettingInfoObject bufferInfo = new SettingInfoObject();
    private MutableLiveData<Resource<String>> date = new MutableLiveData<>();
    private MutableLiveData<Resource<Boolean>> showMyLocation = new MutableLiveData<>();
    private MutableLiveData<Resource<Boolean>> sortByDistance = new MutableLiveData<>();
    private MutableLiveData<Resource<Integer>> logoutLiveData = new MutableLiveData<>();

    public SettingsFirebase() {
        loadDataFromDb();
    }

    private void loadDataFromDb() {
        Log.d(TAG, "loadDataFromDb:  ");
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        Log.d(TAG, "mAuth: " + mAuth);
        Log.d(TAG, "mAuth.getCurrentUser(): " + mAuth.getCurrentUser());
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference myDatabaseReference = FirebaseDatabase.getInstance().getReference().child("Users").child(userId);
        myDatabaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    if (dataSnapshot.child("dateOfBirth").exists()) {
                        String dateOfBirth = dataSnapshot.child("dateOfBirth").getValue().toString();
                        date.postValue(Resource.success(dateOfBirth));
                        bufferInfo.setDate(dateOfBirth);
                    } else {
                        date.postValue(Resource.success("01/01/2000"));
                        bufferInfo.setDate("01/01/2000");
                        myDatabaseReference.child("dateOfBirth").setValue("01/01/2000");
                    }
                    if (dataSnapshot.child("showMyLocation").exists()) {
                        Boolean showMyLocationBool = (Boolean) dataSnapshot.child("showMyLocation").getValue();
                        showMyLocation.postValue(Resource.success(showMyLocationBool));
                        bufferInfo.setShowMyLocation(showMyLocationBool);
                    } else {
                        showMyLocation.postValue(Resource.success(false));
                        bufferInfo.setShowMyLocation(false);
                        myDatabaseReference.child("showMyLocation").setValue(false);
                    }
                    if (dataSnapshot.child("sortByDistance").exists()) {
                        Boolean sortByDistanceBool = (Boolean) dataSnapshot.child("sortByDistance").getValue();
                        sortByDistance.postValue(Resource.success(sortByDistanceBool));
                        bufferInfo.setSortByDistance(sortByDistanceBool);
                    } else {
                        sortByDistance.postValue(Resource.success(false));
                        bufferInfo.setSortByDistance(false);
                        myDatabaseReference.child("sortByDistance").setValue(false);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });
    }

    @Override
    public void updateMyDb(Boolean dateValid, int logoutFlag) {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference myDatabaseReference = FirebaseDatabase.getInstance().getReference().child("Users").child(userId);
        if (showMyLocation.getValue() != null && showMyLocation.getValue().data != null) {
            Log.d(TAG, "updateMyDb: " + bufferInfo.getShowMyLocation());
            Log.d(TAG, "updateMyDb: " + showMyLocation.getValue().data);
            if (showMyLocation.getValue().data != bufferInfo.getShowMyLocation()) {
                myDatabaseReference.child("showMyLocation").setValue(showMyLocation.getValue().data);
                Boolean result = showMyLocation.getValue().data;
                bufferInfo.setShowMyLocation(result);
            }
        }
        if (sortByDistance.getValue() != null && sortByDistance.getValue().data != null) {
            if (sortByDistance.getValue().data != bufferInfo.getSortByDistance()) {
                myDatabaseReference.child("sortByDistance").setValue(sortByDistance.getValue().data);
                Boolean result = sortByDistance.getValue().data;
                bufferInfo.setSortByDistance(result);
            }
        }
        if (!dateValid) {
            // An unfinished date is not saved, but must not stop the user from signing out
            date.setValue(Resource.success(bufferInfo.getDate()));
        } else if (date.getValue() != null && !date.getValue().data.equals(bufferInfo.getDate())) {
            String dateOfBirth = date.getValue().data;
            myDatabaseReference.child("dateOfBirth").setValue(dateOfBirth);
            bufferInfo.setDate(dateOfBirth);
        }
        logoutLiveData.postValue(Resource.success(logoutFlag));
    }

    /**
     * Deletes the user's data and then the account. Once the account is gone the app has no access
     * to the data any more, so the order matters.
     */
    public void deleteAccount() {
        logoutLiveData.setValue(Resource.loading(0));
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String userId = user.getUid();
        user.getIdToken(true)
                .onSuccessTask(token -> {
                    // Firebase deletes only accounts that signed in recently. Check it before any data is removed
                    if (!isSignInRecent(token.getAuthTimestamp(), token.getIssuedAtTimestamp())) {
                        throw new FirebaseAuthRecentLoginRequiredException("ERROR_REQUIRES_RECENT_LOGIN", "Sign in again");
                    }
                    return deleteImages(userId);
                })
                .onSuccessTask(done -> deleteDatabaseData(userId))
                .onSuccessTask(done -> user.delete())
                .addOnSuccessListener(done -> logoutLiveData.setValue(Resource.success(1)))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "deleteAccount: ", e);
                    logoutLiveData.setValue(Resource.error(e instanceof FirebaseAuthRecentLoginRequiredException
                            ? "Due to safety reasons please re-login and try again"
                            : "Account could not be deleted. Check your internet connection and try again", 0));
                });
    }

    /**
     * Firebase allows 5 minutes. One is left for deleting the data.
     */
    static boolean isSignInRecent(long signInSeconds, long nowSeconds) {
        return nowSeconds - signInSeconds < 4 * 60;
    }

    private Task<Void> deleteImages(String userId) {
        return FirebaseStorage.getInstance().getReference().child("images").child(userId).listAll()
                .onSuccessTask(images -> {
                    List<Task<Void>> deletions = new ArrayList<>();
                    for (StorageReference image : images.getItems()) {
                        deletions.add(image.delete());
                    }
                    return Tasks.whenAll(deletions);
                });
    }

    private Task<Void> deleteDatabaseData(String userId) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();
        TaskCompletionSource<Void> result = new TaskCompletionSource<>();
        database.child("Users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot user) {
                List<String> tags = new ArrayList<>();
                for (DataSnapshot tag : user.child("tags").getChildren()) {
                    tags.add(tag.getKey());
                }
                Map<String, String> chatIds = new HashMap<>();
                for (DataSnapshot match : user.child("connections").child("matches").getChildren()) {
                    Object chatId = match.child("ChatId").getValue();
                    chatIds.put(match.getKey(), chatId == null ? null : chatId.toString());
                }
                database.updateChildren(accountDeletionUpdates(userId, tags, chatIds), (error, reference) -> {
                    if (error == null) {
                        result.setResult(null);
                    } else {
                        result.setException(error.toException());
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                result.setException(error.toException());
            }
        });
        return result.getTask();
    }

    /**
     * @param chatIds chat id, which may be null, for the id of each match
     */
    static Map<String, Object> accountDeletionUpdates(String userId, List<String> tags, Map<String, String> chatIds) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("Users/" + userId, null);
        updates.put("Geofire/" + userId, null);
        updates.put("Tokens/" + userId, null);
        for (String tag : tags) {
            updates.put("Tags/" + tag + "/" + userId, null);
        }
        for (Map.Entry<String, String> match : chatIds.entrySet()) {
            String theirs = "Users/" + match.getKey() + "/connections/";
            updates.put(theirs + "matches/" + userId, null);
            updates.put(theirs + "yes/" + userId, null);
            if (match.getValue() != null) {
                updates.put("Chat/" + match.getValue(), null);
                updates.put("ChatMembers/" + match.getValue(), null);
            }
        }
        return updates;
    }

    public void restartMatches() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();
        // Everyone who can be matched has a location. Locations can be read only as a search
        database.child("Geofire").orderByChild("g").startAt("").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Map<String, Object> updates = new HashMap<>();
                for (DataSnapshot ds : dataSnapshot.getChildren()) {
                    if (ds.getKey().equals(userId)) continue;
                    updates.put("Users/" + userId + "/connections/matches/" + ds.getKey(), null);
                    String theirs = "Users/" + ds.getKey() + "/connections/";
                    updates.put(theirs + "matches/" + userId, null);
                    updates.put(theirs + "yes/" + userId, null);
                    updates.put(theirs + "nope/" + userId, null);
                }
                database.updateChildren(updates);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "restartMatches: " + databaseError);
            }
        });
    }

    public void signOut() {
        FirebaseAuth.getInstance().signOut();
    }

    /**
     * Debug helper for accounts created before GeoFire was used. The draft database rules do not allow it.
     */
    public void addMissingGeofireLocations() {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();
        GeoFire geoFire = new GeoFire(database.child("Geofire"));
        database.child("Users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot users) {
                for (DataSnapshot user : users.getChildren()) {
                    Object latitude = user.child("location").child("latitude").getValue();
                    Object longitude = user.child("location").child("longitude").getValue();
                    if (latitude == null || longitude == null) continue;
                    LatLng area = ApproximateLocation.round(Double.parseDouble(latitude.toString()), Double.parseDouble(longitude.toString()));
                    database.child("Geofire").child(user.getKey()).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot saved) {
                            if (!saved.exists()) {
                                geoFire.setLocation(user.getKey(), new GeoLocation(area.latitude, area.longitude), (key, error) -> {
                                });
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.e(TAG, "addMissingGeofireLocations: " + error);
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "addMissingGeofireLocations: " + error);
            }
        });
    }

    @Override
    public LiveData<Resource<String>> getDate() {
        return date;
    }

    @Override
    public LiveData<Resource<Boolean>> getSortByDistance() {
        return sortByDistance;
    }

    @Override
    public LiveData<Resource<Boolean>> getShowMyLocation() {
        return showMyLocation;
    }

    @Override
    public void setDate(String date) {
        this.date.setValue(Resource.success(date));
    }

    @Override
    public void setSortByDistance(Boolean bool) {
        this.sortByDistance.postValue(Resource.success(bool));
    }

    @Override
    public void setShowMyLocation(Boolean bool) {
        this.showMyLocation.postValue(Resource.success(bool));
    }

    public MutableLiveData<Resource<Integer>> getLogoutLiveData() {
        return logoutLiveData;
    }
}
