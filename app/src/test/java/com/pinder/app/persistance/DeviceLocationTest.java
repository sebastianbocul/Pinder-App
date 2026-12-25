package com.pinder.app.persistance;

import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.Task;
import com.pinder.app.FakeFirebase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class DeviceLocationTest {
    private static final LatLng AREA = new LatLng(52.22, 20.96);
    private final Context context = mock(Context.class);
    private final Address warsaw = mock(Address.class);
    private final Location exact = mock(Location.class);

    @BeforeEach
    void setup() {
        when(context.checkPermission(any(), anyInt(), anyInt())).thenReturn(PackageManager.PERMISSION_GRANTED);
        when(exact.getLatitude()).thenReturn(52.2224607);
        when(exact.getLongitude()).thenReturn(20.9570382);
    }

    @Test
    void location_isRoundedToTheArea() {
        assertEquals(Arrays.asList(AREA, warsaw), read(FakeFirebase.done(exact), Collections.singletonList(warsaw)));
    }

    @Test
    void placeWithoutAName_stillHasALocation() {
        assertEquals(Arrays.asList(AREA, null), read(FakeFirebase.done(exact), Collections.emptyList()));
        assertEquals(Arrays.asList(AREA, null), read(FakeFirebase.done(exact), null));
    }

    @Test
    void unknownLocation_isNull() {
        assertEquals(Arrays.asList(null, null), read(FakeFirebase.done(null), Collections.emptyList()));
        assertEquals(Arrays.asList(null, null), read(FakeFirebase.failed(new Exception()), Collections.emptyList()));
    }

    @Test
    void withoutPermission_locationIsNotRead() {
        when(context.checkPermission(any(), anyInt(), anyInt())).thenReturn(PackageManager.PERMISSION_DENIED);
        assertEquals(Arrays.asList(null, null), read(FakeFirebase.done(exact), Collections.singletonList(warsaw)));
    }

    /**
     * @param places null when looking for the name fails
     */
    private List<Object> read(Task<Location> lastLocation, List<Address> places) {
        FusedLocationProviderClient client = mock(FusedLocationProviderClient.class);
        when(client.getLastLocation()).thenReturn(lastLocation);
        AtomicReference<List<Object>> result = new AtomicReference<>();
        try (MockedStatic<LocationServices> services = mockStatic(LocationServices.class);
             MockedConstruction<Geocoder> ignored = mockConstruction(Geocoder.class, (geocoder, call) ->
                     when(geocoder.getFromLocation(anyDouble(), anyDouble(), anyInt())).thenAnswer(it -> {
                         if (places == null) throw new IOException("offline");
                         return places;
                     }))) {
            services.when(() -> LocationServices.getFusedLocationProviderClient(any(Context.class))).thenReturn(client);
            new DeviceLocation(context).getLastLocation((area, place) -> result.set(Arrays.asList(area, place)));
        }
        return result.get();
    }
}
