package com.pinder.app.location

import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.Task
import com.pinder.app.FakeFirebase
import java.io.IOException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyDouble
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockConstruction
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.`when` as whenever

class DeviceLocationTest {
    private val AREA = LatLng(52.22, 20.96)
    private val context = mock(Context::class.java)
    private val warsaw = mock(Address::class.java)
    private val exact = mock(Location::class.java)

    @BeforeEach
    fun setup() {
        whenever(context.checkPermission(any(), anyInt(), anyInt())).thenReturn(PackageManager.PERMISSION_GRANTED)
        whenever(exact.latitude).thenReturn(52.2224607)
        whenever(exact.longitude).thenReturn(20.9570382)
    }

    @Test
    fun location_isRoundedToTheArea() {
        assertEquals(listOf(AREA, warsaw), read(FakeFirebase.done(exact), listOf(warsaw)))
    }

    @Test
    fun placeWithoutAName_stillHasALocation() {
        assertEquals(listOf(AREA, null), read(FakeFirebase.done(exact), emptyList()))
        assertEquals(listOf(AREA, null), read(FakeFirebase.done(exact), null))
    }

    @Test
    fun unknownLocation_isNull() {
        assertEquals(listOf(null, null), read(FakeFirebase.done<Location?>(null), emptyList()))
        assertEquals(listOf(null, null), read(FakeFirebase.failed<Location?>(Exception()), emptyList()))
    }

    @Test
    fun withoutPermission_locationIsNotRead() {
        whenever(context.checkPermission(any(), anyInt(), anyInt())).thenReturn(PackageManager.PERMISSION_DENIED)
        assertEquals(listOf(null, null), read(FakeFirebase.done(exact), listOf(warsaw)))
    }

    /**
     * @param places null when looking for the name fails
     */
    private fun read(lastLocation: Task<Location?>, places: List<Address>?): List<Any?> {
        val client = mock(FusedLocationProviderClient::class.java)
        whenever(client.lastLocation).thenReturn(lastLocation)
        var result = emptyList<Any?>()
        val geocoders = mockConstruction(Geocoder::class.java) { geocoder, _ ->
            whenever(geocoder.getFromLocation(anyDouble(), anyDouble(), anyInt())).thenAnswer { places ?: throw IOException("offline") }
        }
        val services = mockStatic(LocationServices::class.java)
        try {
            services.`when`<Any> { LocationServices.getFusedLocationProviderClient(any(Context::class.java)) }.thenReturn(client)
            DeviceLocation(context).getLastLocation { area, place -> result = listOf(area, place) }
        } finally {
            services.close()
            geocoders.close()
        }
        return result
    }
}
