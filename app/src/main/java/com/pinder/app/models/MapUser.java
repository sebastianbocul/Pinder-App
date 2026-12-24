package com.pinder.app.models;

public class MapUser {
    private final String userId;
    private final String name;
    private final String profileImageUrl;
    private final double latitude;
    private final double longitude;
    private final boolean showsLocation;

    public MapUser(String userId, String name, String profileImageUrl, double latitude, double longitude, boolean showsLocation) {
        this.userId = userId;
        this.name = name;
        this.profileImageUrl = profileImageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
        this.showsLocation = showsLocation;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    /**
     * "default" when the user has no picture.
     */
    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    /**
     * Whether matches can see this user on their maps.
     */
    public boolean showsLocation() {
        return showsLocation;
    }
}
