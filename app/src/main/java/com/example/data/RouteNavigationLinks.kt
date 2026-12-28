package com.example.data

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Builds a Google Maps turn-by-turn driving navigation URL.
 * Google Maps uses the device's current location as the origin when origin is omitted.
 */
object RouteNavigationLinks {
    fun directionsUrl(latitude: Double, longitude: Double, destinationName: String): String {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90." }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180." }
        val destination = "$latitude,$longitude ($destinationName)"
        val encodedDestination = URLEncoder.encode(destination, StandardCharsets.UTF_8.name())
        return "https://www.google.com/maps/dir/?api=1&destination=$encodedDestination&travelmode=driving&dir_action=navigate"
    }
}
