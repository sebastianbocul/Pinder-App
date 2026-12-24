package com.pinder.app.models;

import androidx.annotation.Nullable;

import java.util.List;

public class UserProfile {
    private final String name;
    private final String gender;
    private final String dateOfBirth;
    private final String locality;
    private final String description;
    private final Double distance;
    private final List<String> tags;
    private final List<String> images;

    public UserProfile(String name, String gender, String dateOfBirth, String locality, String description,
                       @Nullable Double distance, List<String> tags, List<String> images) {
        this.name = name;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.locality = locality;
        this.description = description;
        this.distance = distance;
        this.tags = tags;
        this.images = images;
    }

    public String getName() {
        return name;
    }

    public String getGender() {
        return gender;
    }

    /**
     * Empty when unknown.
     */
    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getLocality() {
        return locality;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Kilometers from the current user, or null when one of the locations is unknown.
     */
    @Nullable
    public Double getDistance() {
        return distance;
    }

    public List<String> getTags() {
        return tags;
    }

    public List<String> getImages() {
        return images;
    }
}
