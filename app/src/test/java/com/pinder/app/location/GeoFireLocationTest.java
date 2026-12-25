package com.pinder.app.location;

import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.DataSnapshot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GeoFireLocationTest {
    @Test
    void toLatLng_readsLatitudeFirst() {
        DataSnapshot latitude = mock(DataSnapshot.class);
        when(latitude.getValue()).thenReturn(52.2224607);
        DataSnapshot longitude = mock(DataSnapshot.class);
        when(longitude.getValue()).thenReturn(20.9570382);
        DataSnapshot location = mock(DataSnapshot.class);
        when(location.child("0")).thenReturn(latitude);
        when(location.child("1")).thenReturn(longitude);

        LatLng result = GeoFireLocation.toLatLng(location);

        assertEquals(52.2224607, result.latitude);
        assertEquals(20.9570382, result.longitude);
    }
}
