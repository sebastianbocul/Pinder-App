package com.pinder.app;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.pinder.app.models.MapUser;
import com.pinder.app.util.ApproximateLocation;
import com.pinder.app.util.CalculateDistance;
import com.pinder.app.utils.BuildVariantsHelper;
import com.pinder.app.viewmodels.MapViewModel;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LocationActivity extends FragmentActivity implements OnMapReadyCallback {
    private static final int MARKER_SIZE = 100;
    @Inject
    MapViewModel mapViewModel;
    private TextView name;
    private LinearLayout linearLayout;
    private GoogleMap myGoogleMap;
    private ImageView profileImage, goToChat;
    private final List<Marker> matchMarkers = new ArrayList<>();
    private final List<CustomTarget<Bitmap>> loadingImages = new ArrayList<>();
    private Marker myMarker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);
        linearLayout = findViewById(R.id.userLayout);
        name = findViewById(R.id.MatchName);
        profileImage = findViewById(R.id.profileImage);
        goToChat = findViewById(R.id.goToChat);
        SupportMapFragment supportMapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.google_map);
        supportMapFragment.getMapAsync(LocationActivity.this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        findViewById(R.id.back_arrow).setVisibility(View.VISIBLE);
        handleBackArrow();
        myGoogleMap = googleMap;
        myGoogleMap.setOnMapClickListener(latLng -> linearLayout.setVisibility(View.INVISIBLE));
        myGoogleMap.setOnMarkerClickListener(marker -> {
            showUser((MapUser) marker.getTag());
            return false;
        });
        mapViewModel.getCurrentUser().observe(this, me -> {
            showMyMarker(me);
            // The distances in the markers depend on where I am
            showMatches(mapViewModel.getMatches().getValue());
        });
        mapViewModel.getMatches().observe(this, this::showMatches);
    }

    private void showMyMarker(MapUser me) {
        LatLng position = new LatLng(me.getLatitude(), me.getLongitude());
        if (myMarker == null) {
            myGoogleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 13));
            myMarker = myGoogleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title("I'm here")
                    .icon(BitmapDescriptorFactory.defaultMarker(300)));
        } else {
            myMarker.setPosition(position);
        }
        myMarker.setTag(me);
    }

    private void showMatches(@Nullable List<MapUser> matches) {
        for (CustomTarget<Bitmap> image : loadingImages) {
            Glide.with(this).clear(image);
        }
        loadingImages.clear();
        for (Marker marker : matchMarkers) {
            marker.remove();
        }
        matchMarkers.clear();
        MapUser me = mapViewModel.getCurrentUser().getValue();
        if (matches == null || me == null) return;
        for (MapUser match : matches) {
            addMatchMarker(me, match);
        }
    }

    private void addMatchMarker(MapUser me, MapUser match) {
        double distance = CalculateDistance.distance(me.getLatitude(), me.getLongitude(), match.getLatitude(), match.getLongitude());
        CustomTarget<Bitmap> target = new CustomTarget<Bitmap>(MARKER_SIZE, MARKER_SIZE) {
            @Override
            public void onResourceReady(@NonNull Bitmap picture, @Nullable Transition<? super Bitmap> transition) {
                Marker marker = myGoogleMap.addMarker(new MarkerOptions()
                        .position(ApproximateLocation.getMarkerPosition(match.getUserId(), match.getLatitude(), match.getLongitude()))
                        .title(match.getName() + "\r" + Math.round(distance) + "km")
                        .icon(BitmapDescriptorFactory.fromBitmap(picture)));
                marker.setTag(match);
                matchMarkers.add(marker);
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        };
        loadingImages.add(target);
        Glide.with(this).asBitmap().load(getPicture(match)).circleCrop().into(target);
    }

    private void showUser(MapUser user) {
        linearLayout.setVisibility(View.VISIBLE);
        name.setText(user.getName());
        Glide.with(this).load(getPicture(user)).into(profileImage);
        MapUser me = mapViewModel.getCurrentUser().getValue();
        if (me != null && me.getUserId().equals(user.getUserId())) {
            goToChat.setVisibility(user.getShowsLocation() ? View.VISIBLE : View.INVISIBLE);
            goToChat.setEnabled(false);
            Glide.with(this).load(R.drawable.ghost_mode).into(goToChat);
        } else {
            goToChat.setVisibility(View.VISIBLE);
            goToChat.setEnabled(true);
            Glide.with(this).load(R.drawable.ic_chat).into(goToChat);
        }
        profileImage.setOnClickListener(v -> goToUsersProfile(user));
        goToChat.setOnClickListener(v -> goToUserChat(user));
    }

    private static Object getPicture(MapUser user) {
        if (user.getProfileImageUrl().equals("default")) {
            return R.drawable.ic_profile_hq;
        }
        return user.getProfileImageUrl();
    }

    private void goToUsersProfile(MapUser user) {
        Intent intent = new Intent(LocationActivity.this, UsersProfilesActivity.class);
        intent.putExtra("userId", user.getUserId());
        intent.putExtra("fromActivity", "LocationActivity");
        startActivity(intent);
    }

    private void goToUserChat(MapUser user) {
        Intent intent = new Intent(LocationActivity.this, ChatActivity.class);
        intent.putExtra("matchId", user.getUserId());
        intent.putExtra("matchName", user.getName());
        intent.putExtra("matchImageUrl", user.getProfileImageUrl());
        intent.putExtra("fromActivity", "LocationActivity");
        startActivity(intent);
    }

    public void handleBackArrow() {
        ImageView backArrowImage = findViewById(R.id.back_arrow);
        BuildVariantsHelper.disableButton(backArrowImage);
        backArrowImage.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }
}
