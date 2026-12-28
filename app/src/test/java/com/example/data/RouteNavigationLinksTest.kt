package com.example.data

import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class RouteNavigationLinksTest {
    @Test
    fun directionsUrlTargetsCoordinatesAndStartsDrivingNavigation() {
        val url = RouteNavigationLinks.directionsUrl(21.4225, 39.8262, "Mekke (Varış)")

        assertTrue(url.startsWith("https://www.google.com/maps/dir/?api=1"))
        assertTrue(url.contains("destination=21.4225%2C39.8262"))
        assertTrue(url.contains("travelmode=driving"))
        assertTrue(url.contains("dir_action=navigate"))
    }

    @Test
    fun directionsUrlRejectsInvalidCoordinates() {
        assertThrows(IllegalArgumentException::class.java) {
            RouteNavigationLinks.directionsUrl(91.0, 39.0, "Geçersiz")
        }
        assertThrows(IllegalArgumentException::class.java) {
            RouteNavigationLinks.directionsUrl(21.0, 181.0, "Geçersiz")
        }
    }
}
