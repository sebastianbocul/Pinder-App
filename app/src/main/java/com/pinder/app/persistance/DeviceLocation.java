package com.pinder.app.persistance;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.util.Log;

import androidx.annotation.Nullable;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.pinder.app.util.ApproximateLocation;
import com.pinder.app.util.LocationPermission;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Where the phone is, already rounded to the area.
 */
public class DeviceLocation {
    private static final String TAG = "DeviceLocation";
    private final Context context;

    public DeviceLocation(Context context) {
        this.context = context;
    }

    public interface OnLocation {
        /**
         * @param area  null when the location is unknown or not allowed
         * @param place null when the name of the place could not be found
         */
        void onLocation(@Nullable LatLng area, @Nullable Address place);
    }

    public void getLastLocation(OnLocation onLocation) {
        if (!LocationPermission.isGranted(context)) {
            onLocation.onLocation(null, null);
            return;
        }
        LocationServices.getFusedLocationProviderClient(context).getLastLocation().addOnCompleteListener(task -> {
            Location location = task.isSuccessful() ? task.getResult() : null;
            if (location == null) {
                onLocation.onLocation(null, null);
            } else {
                onLocation.onLocation(ApproximateLocation.round(location.getLatitude(), location.getLongitude()), findPlace(location));
            }
        });
    }

    @Nullable
    private Address findPlace(Location location) {
        try {
            List<Address> places = new Geocoder(context, Locale.getDefault()).getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            return places == null || places.isEmpty() ? null : places.get(0);
        } catch (IOException e) {
            Log.w(TAG, "findPlace: ", e);
            return null;
        }
    }
}
