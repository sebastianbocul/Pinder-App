package com.pinder.app.persistance;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.pinder.app.models.ChatObject;
import com.pinder.app.util.Resource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatFirebase {
    private static final String TAG = "ChatFirebase";
    private final List<ChatObject> messages = new ArrayList<>();
    private final MutableLiveData<Resource<List<ChatObject>>> messagesLD = new MutableLiveData<>();
    private DatabaseReference chatReference;
    private ChildEventListener messagesListener;
    private boolean stopped = false;

    /**
     * LOADING until the conversation is found, then SUCCESS with every message so far.
     * EMPTY means the users are not (or no longer) a match.
     */
    public LiveData<Resource<List<ChatObject>>> getMessages(String matchId, String matchImageUrl, String myImageUrl) {
        messagesLD.setValue(Resource.loading(readOnlyMessages()));
        String currentUserId = getCurrentUserId();
        FirebaseDatabase.getInstance().getReference().child("Users").child(currentUserId)
                .child("connections").child("matches").child(matchId).child("ChatId")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (stopped) return;
                        if (snapshot.exists()) {
                            chatReference = FirebaseDatabase.getInstance().getReference().child("Chat").child(snapshot.getValue().toString());
                            messagesLD.setValue(Resource.success(readOnlyMessages()));
                            listenForMessages(currentUserId, matchImageUrl, myImageUrl);
                        } else {
                            messagesLD.setValue(Resource.emptydata(readOnlyMessages()));
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        messagesLD.setValue(Resource.error(error.getMessage(), readOnlyMessages()));
                    }
                });
        return messagesLD;
    }

    public void sendMessage(String text) {
        Map<String, Object> message = new HashMap<>();
        message.put("createdByUser", getCurrentUserId());
        message.put("text", text);
        chatReference.push().setValue(message);
    }

    public void stop() {
        stopped = true;
        if (messagesListener != null) {
            chatReference.removeEventListener(messagesListener);
            messagesListener = null;
        }
    }

    private void listenForMessages(String currentUserId, String matchImageUrl, String myImageUrl) {
        messagesListener = chatReference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                ChatObject message = toChatObject(snapshot, currentUserId, matchImageUrl, myImageUrl);
                if (message != null) {
                    messages.add(message);
                    messagesLD.setValue(Resource.success(readOnlyMessages()));
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                checkIfChatStillExists();
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                ChatFirebase.this.onCancelled(error);
            }
        });
    }

    private void onCancelled(DatabaseError error) {
        Log.d(TAG, "onCancelled: " + error);
        // After unmatching the database no longer lets anyone read the chat
        if (!stopped && error.getCode() == DatabaseError.PERMISSION_DENIED) {
            messagesLD.setValue(Resource.emptydata(readOnlyMessages()));
        }
    }

    private void checkIfChatStillExists() {
        chatReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!stopped && !snapshot.exists()) {
                    messagesLD.setValue(Resource.emptydata(readOnlyMessages()));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                ChatFirebase.this.onCancelled(error);
            }
        });
    }

    /**
     * Returns null when the message is incomplete.
     */
    @Nullable
    static ChatObject toChatObject(DataSnapshot snapshot, String currentUserId, String matchImageUrl, String myImageUrl) {
        Object text = snapshot.child("text").getValue();
        Object createdByUser = snapshot.child("createdByUser").getValue();
        if (text == null || createdByUser == null) {
            return null;
        }
        boolean isMine = createdByUser.toString().equals(currentUserId);
        return new ChatObject(text.toString(), isMine, isMine ? myImageUrl : matchImageUrl);
    }

    private List<ChatObject> readOnlyMessages() {
        return Collections.unmodifiableList(messages);
    }

    private String getCurrentUserId() {
        return FirebaseAuth.getInstance().getCurrentUser().getUid();
    }
}
