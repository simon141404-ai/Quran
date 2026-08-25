package com.example.data

import kotlin.math.*

object QiblaCalculator {
    const val KAABA_LAT = 21.4225
    const val KAABA_LNG = 39.8262

    fun calculateQiblaAngle(userLat: Double = 23.8103, userLng: Double = 90.4125): Float {
        val lat1 = Math.toRadians(userLat)
        val lat2 = Math.toRadians(KAABA_LAT)
        val deltaLng = Math.toRadians(KAABA_LNG - userLng)

        val y = sin(deltaLng)
        val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(deltaLng)

        var qibla = Math.toDegrees(atan2(y, x))
        qibla = (qibla + 360) % 360
        return qibla.toFloat()
    }
}
