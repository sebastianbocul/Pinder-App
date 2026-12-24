package com.pinder.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pinder.app.adapters.ChatAdapter;
import com.pinder.app.models.ChatObject;
import com.pinder.app.ui.dialogs.SharedPreferencesHelper;
import com.pinder.app.utils.BuildVariantsHelper;
import com.pinder.app.viewmodels.ChatViewModel;
import com.pinder.app.viewmodels.ChatViewModel.SendResult;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ChatActivity extends AppCompatActivity {
    @Inject
    ChatViewModel chatViewModel;
    private RecyclerView myRecyclerView;
    private ChatAdapter mChatAdapter;
    private RecyclerView.LayoutManager mChatLayoutManager;
    private EditText mSendEditText;
    private Button mSendButton;
    private ImageView profileImage;
    private TextView userNameTextView;
    private String matchId;
    private String profileImageUrl, myProfileImageUrl;
    private String fromActivity = "";
    private final List<ChatObject> messages = new ArrayList<>();
    private ImageView backArrowImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        profileImage = findViewById(R.id.profileImage);
        userNameTextView = findViewById(R.id.userName);
        mSendEditText = findViewById(R.id.message);
        mSendButton = findViewById(R.id.button_send);
        matchId = getIntent().getExtras().getString("matchId");
        fillImagesAndName();
        if (getIntent().getExtras().getString("fromActivity") != null) {
            fromActivity = getIntent().getExtras().getString("fromActivity");
        }
        setRecyclerViewAndAdapter();
        observeMessages();
        handleBackArrow();
        userNameTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToUsersProfile();
            }
        });
        profileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToUsersProfile();
            }
        });
        //this functions helps fix recyclerView while opening keyboards
        mSendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage();
            }
        });
    }

    private void setRecyclerViewAndAdapter() {
        myRecyclerView = findViewById(R.id.recyclerView);
        mChatLayoutManager = new LinearLayoutManager(ChatActivity.this);
        myRecyclerView.setLayoutManager(mChatLayoutManager);
        mChatAdapter = new ChatAdapter(messages, ChatActivity.this);
        myRecyclerView.setAdapter(mChatAdapter);
        myRecyclerView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (bottom < oldBottom) {
                    myRecyclerView.scrollBy(0, oldBottom - bottom);
                }
            }
        });
        mChatAdapter.setOnItemClickListener(new ChatAdapter.OnItemClickListener() {
            @Override
            public void onProfileClick(int position) {

            }

            @Override
            public void onMessageClick(int position) {
            }
        });
    }

    private void goToUsersProfile() {
        Intent intent = new Intent(ChatActivity.this, UsersProfilesActivity.class);
        intent.putExtra("userId", matchId);
        intent.putExtra("fromActivity", "ChatActivity");
        startActivity(intent);
    }

    private void fillImagesAndName() {
        String matchName = "";
        String matchImageUrl = "default";
        myProfileImageUrl = SharedPreferencesHelper.getCurrentProfilePicture(this);
        if (getIntent().getExtras() != null) {
            matchName = getIntent().getExtras().getString("matchName");
            matchImageUrl = getIntent().getExtras().getString("matchImageUrl");
        } else myProfileImageUrl = "default";
        profileImageUrl = matchImageUrl;
        userNameTextView.setText(matchName);
        switch (matchImageUrl) {
            case "default":
                Glide.with(getApplication()).load(R.drawable.ic_profile_hq).into(profileImage);
                break;
            default:
                Glide.with(profileImage).clear(profileImage);
                Glide.with(getApplication()).load(matchImageUrl).into(profileImage);
                break;
        }
    }

    private void observeMessages() {
        chatViewModel.getMessages(matchId, profileImageUrl, myProfileImageUrl).observe(this, resource -> {
            // Messages can only be sent once the conversation is loaded
            boolean ready = chatViewModel.isReady();
            mSendButton.setEnabled(ready);
            mSendButton.setAlpha(ready ? 1f : 0.4f);
            if (resource.data != null && resource.data.size() != messages.size()) {
                messages.clear();
                messages.addAll(resource.data);
                mChatAdapter.notifyDataSetChanged();
                myRecyclerView.scrollToPosition(mChatAdapter.getItemCount() - 1);
            }
        });
    }

    private void sendMessage() {
        SendResult result = chatViewModel.sendMessage(mSendEditText.getText().toString());
        if (result == SendResult.NOT_READY) {
            return;
        }
        if (result == SendResult.NOT_A_MATCH) {
            Toast.makeText(this, "Looks like you are not a match anymore :(", Toast.LENGTH_SHORT).show();
        }
        mSendEditText.setText(null);
    }

    public void handleBackArrow() {
        // Opened from a notification there is no screen to go back to
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(fromActivity.equals("notification")) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(ChatActivity.this, MainFragmentManager.class);
                intent.putExtra("fromActivity", "chatActivity");
                startActivity(intent);
                finish();
            }
        });
        backArrowImage = findViewById(R.id.back_arrow);
        BuildVariantsHelper.disableButton(backArrowImage);
        backArrowImage.setOnClickListener(v -> {
            getOnBackPressedDispatcher().onBackPressed();
        });
    }
}
