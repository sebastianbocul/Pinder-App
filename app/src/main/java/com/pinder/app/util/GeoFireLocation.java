package com.pinder.app.util;

import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.DataSnapshot;

public class GeoFireLocation {
    /**
     * Reads the "l" node written by GeoFire, which stores latitude at index 0 and longitude at index 1.
     */
    public static LatLng toLatLng(DataSnapshot location) {
        double latitude = Double.parseDouble(location.child("0").getValue().toString());
        double longitude = Double.parseDouble(location.child("1").getValue().toString());
        return new LatLng(latitude, longitude);
    }
}
