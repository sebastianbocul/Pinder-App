package com.pinder.app;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.pinder.app.adapters.ImageAdapter;
import com.pinder.app.models.Card;
import com.pinder.app.models.UserProfile;
import com.pinder.app.ui.dialogs.ReportUserDialog;
import com.pinder.app.util.StringDateToAge;
import com.pinder.app.utils.BuildVariantsHelper;
import com.pinder.app.viewmodels.UserProfileViewModel;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class UsersProfilesActivity extends AppCompatActivity {
    /** The answer returned to the cards. */
    public static final String USER_ID = "userId";
    public static final String IS_LIKED = "isLiked";
    @Inject
    UserProfileViewModel userProfileViewModel;
    private String userId;
    private ViewPager viewPager;
    private TextView nameTextView, tagsTextView, genderTextView, distanceTextView, locationTextView, descriptionTextView;
    private ImageView dislikeButton, likeButton, reportUserButton, defaultImage;
    private Button unmatchButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users_profiles);
        nameTextView = findViewById(R.id.nameTextView);
        tagsTextView = findViewById(R.id.tagsTextView);
        genderTextView = findViewById(R.id.genderTextView);
        distanceTextView = findViewById(R.id.distanceTextView);
        locationTextView = findViewById(R.id.locationTextView);
        descriptionTextView = findViewById(R.id.descriptionTextView);
        unmatchButton = findViewById(R.id.unmatchButton);
        dislikeButton = findViewById(R.id.dislikeButton);
        reportUserButton = findViewById(R.id.reportUserImage);
        likeButton = findViewById(R.id.likeButton);
        progressBar = findViewById(R.id.user_progress_bar);
        defaultImage = findViewById(R.id.default_image);
        viewPager = findViewById(R.id.viewPager);
        ImageView backArrowImage = findViewById(R.id.back_arrow);
        BuildVariantsHelper.disableButton(backArrowImage);
        backArrowImage.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // The main screen already has the whole card, other screens pass only the id
        Card card = getIntent().getParcelableExtra("user");
        userId = getIntent().hasExtra("userId") ? getIntent().getStringExtra("userId") : card.getUserId();
        setButtons();
        if (card != null) {
            showCard(card);
        } else {
            progressBar.setVisibility(View.VISIBLE);
            defaultImage.setVisibility(View.GONE);
            userProfileViewModel.getProfile(userId).observe(this, this::showProfile);
        }
    }

    private void setButtons() {
        dislikeButton.setOnClickListener(v -> answer(false));
        likeButton.setOnClickListener(v -> answer(true));
        reportUserButton.setOnClickListener(v -> openReportDialog());
        unmatchButton.setOnClickListener(v -> {
            userProfileViewModel.unmatch(userId);
            // Also closes the chat or map this screen was opened from
            Intent intent = new Intent(this, MainFragmentManager.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
        // Only the cards wait for an answer; a chat or the map does not
        int answerVisibility = getIntent().hasExtra("user") ? View.VISIBLE : View.INVISIBLE;
        dislikeButton.setVisibility(answerVisibility);
        likeButton.setVisibility(answerVisibility);
        boolean isMe = userId.equals(userProfileViewModel.getCurrentUserId());
        reportUserButton.setEnabled(!isMe);
        if (!isMe) {
            userProfileViewModel.isMatch(userId).observe(this, isMatch -> {
                unmatchButton.setVisibility(isMatch ? View.VISIBLE : View.INVISIBLE);
                dislikeButton.setVisibility(isMatch ? View.INVISIBLE : answerVisibility);
                likeButton.setVisibility(isMatch ? View.INVISIBLE : answerVisibility);
            });
        }
    }

    private void answer(boolean isLiked) {
        setResult(RESULT_OK, new Intent().putExtra(USER_ID, userId).putExtra(IS_LIKED, isLiked));
        finish();
    }

    private void showCard(Card card) {
        showNameAndAge(card.getName(), card.getDateOfBirth());
        genderTextView.setText(card.getGender());
        locationTextView.setText(card.getLocation());
        distanceTextView.setText(formatDistance(card.getDistance()));
        tagsTextView.setText(card.getTags());
        descriptionTextView.setText(card.getDescription());
        showImages(card.getImages());
    }

    private void showProfile(UserProfile profile) {
        progressBar.setVisibility(View.GONE);
        showNameAndAge(profile.getName(), profile.getDateOfBirth());
        genderTextView.setText(profile.getGender());
        locationTextView.setText(profile.getLocality());
        distanceTextView.setText(profile.getDistance() == null ? "" : formatDistance(profile.getDistance()));
        StringBuilder tags = new StringBuilder();
        for (String tag : profile.getTags()) {
            tags.append("#").append(tag).append(" ");
        }
        tagsTextView.setText(tags);
        descriptionTextView.setText(profile.getDescription());
        showImages(profile.getImages());
    }

    private void showNameAndAge(String name, String dateOfBirth) {
        String age = dateOfBirth.isEmpty() ? "" : String.valueOf(new StringDateToAge().stringDateToAge(dateOfBirth));
        nameTextView.setText(name + "  " + age);
    }

    private static String formatDistance(double distance) {
        return ", " + Math.round(distance) + " km away";
    }

    private void showImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            defaultImage.setVisibility(View.VISIBLE);
            viewPager.setBackgroundColor(Color.TRANSPARENT);
        } else {
            defaultImage.setVisibility(View.GONE);
            viewPager.setAdapter(new ImageAdapter(this, new ArrayList<>(images)));
        }
    }

    private void openReportDialog() {
        ReportUserDialog reportUserDialog = ReportUserDialog.newInstance(userId);
        reportUserDialog.show(getSupportFragmentManager(), "Report User Dialog");
    }
}
