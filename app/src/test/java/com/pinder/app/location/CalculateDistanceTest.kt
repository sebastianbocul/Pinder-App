package com.pinder.app.location

import kotlin.math.roundToInt
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class CalculateDistanceTest {
    //gd-wwa || gd-szczecin ||  gd-kraków || gd-elb || gd--new york || gd - london || gd - gd || gd - gdynia || gd-rio ||gd-tokyo
    private var cities: ArrayList<String> = ArrayList(listOf("Warszawa", "Szczecin", "Kraków", "Elbląg", "New York", "London", "Gdansk", "Gdynia", "Rio", "Tokyo"))
    private var lat1: ArrayList<Double> = ArrayList(listOf(54.3517, 54.3517, 54.3517, 54.3517, 54.3517, 54.3517, 54.3517, 54.3517, 54.3517, 54.3517))
    private var lon1: ArrayList<Double> = ArrayList(listOf(18.6510, 18.6510, 18.6510, 18.6510, 18.6510, 18.6510, 18.6510, 18.6510, 18.6510, 18.6510))
    private var lat2: ArrayList<Double> = ArrayList(listOf(52.2243, 53.4316, 50.0717, 54.1597, 40.7169, 51.5235, 54.3517, 54.5064, -22.9385, 35.6829))
    private var lon2: ArrayList<Double> = ArrayList(listOf(21.0147, 14.5500, 19.9363, 19.4033, -74.0175, -0.1230, 18.6510, 18.5360, -43.1922, 139.7651))

    //https://gps-coordinates.org/distance-between-coordinates.php
    private var expectedDistance: ArrayList<Double> = ArrayList(listOf(284.40, 287.49, 484.25, 53.48, 6601.46, 1292.59, 0.0, 18.77, 10411.48, 8533.08))

    @ParameterizedTest
    @ValueSource(ints = [0, 1, 2, 3, 4, 5, 6, 7, 8, 9])
    fun calculatedDistance_expectedDistance_returnTrue(iterator: Int) {
        //Arrange
        val calculatedDistance = CalculateDistance.distance(lat1[iterator], lon1[iterator], lat2[iterator], lon2[iterator])
        val expectedRound = expectedDistance[iterator].roundToInt()
        val calculatedRound = calculatedDistance.roundToInt()
        //Assert
        Assertions.assertEquals(expectedRound, calculatedRound)
        println("Gdansk - " +cities[iterator])
        println("Expected: " + expectedDistance[iterator] + " : $calculatedDistance Calculated")
    }
}
