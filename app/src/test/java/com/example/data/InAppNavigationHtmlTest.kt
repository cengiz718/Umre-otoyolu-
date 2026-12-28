package com.example.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InAppNavigationHtmlTest {
    @Test
    fun embedsRouteCoordinatesAndLoadsMapInsideTheApp() {
        val html = InAppNavigationHtml.build(
            listOf(
                NavigationPoint("Gaziantep", 37.0662, 37.3833),
                NavigationPoint("Mekke", 21.4225, 39.8262)
            )
        )

        assertTrue(html.contains("37.0662"))
        assertTrue(html.contains("39.8262"))
        assertTrue(html.contains("leaflet"))
        assertTrue(html.contains("router.project-osrm.org"))
        assertTrue(html.contains("navigator.geolocation"))
        assertFalse(html.contains("google.com/maps"))
        assertFalse(html.contains("intent://"))
    }

    @Test
    fun rejectsInvalidCoordinatesAndEmptyRoutes() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            InAppNavigationHtml.build(emptyList())
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            InAppNavigationHtml.build(listOf(NavigationPoint("Hatalı", 91.0, 10.0)))
        }
    }
}
