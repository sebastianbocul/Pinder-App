package com.pinder.app.util;

import com.google.android.gms.maps.model.LatLng;

/**
 * Other users can read a saved location, so only the area is saved and never the exact place.
 */
public class ApproximateLocation {
    // Hundredths of a degree: a grid of about 1 km
    private static final double GRID = 100;
    private static final double MAX_MARKER_OFFSET = 0.004;

    public static LatLng round(double latitude, double longitude) {
        return new LatLng(Math.round(latitude * GRID) / GRID, Math.round(longitude * GRID) / GRID);
    }

    /**
     * People from one area have the same location. This moves their markers apart, always by the
     * same distance for the same user, so that each can be tapped.
     */
    public static LatLng getMarkerPosition(String userId, double latitude, double longitude) {
        int hash = userId.hashCode();
        return new LatLng(latitude + getOffset(hash & 0xFFFF), longitude + getOffset(hash >>> 16));
    }

    private static double getOffset(int value) {
        return (value / 65535.0 * 2 - 1) * MAX_MARKER_OFFSET;
    }
}
