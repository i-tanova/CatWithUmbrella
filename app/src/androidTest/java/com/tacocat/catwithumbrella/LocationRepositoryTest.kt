package com.tacocat.catwithumbrella

import android.location.Location
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocationRepositoryTest {

    @Test
    fun savesAndReadsLastLocation() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val previousLocation = LocationRepository.lastLocation(context)
        val expectedLocation = SavedLocation(37.7749, -122.4194)

        try {
            LocationRepository.saveLastLocation(context, expectedLocation)
            assertEquals(expectedLocation, LocationRepository.lastLocation(context))
        } finally {
            if (previousLocation == null) {
                LocationRepository.clearLastLocation(context)
            } else {
                LocationRepository.saveLastLocation(context, previousLocation)
            }
        }
    }

    @Test
    fun usesLastKnownLocationWhenFreshFixIsUnavailable() {
        val lastKnownLocation = Location("test").apply {
            latitude = 37.7749
            longitude = -122.4194
        }

        val result = LocationRepository.resolveLocation(null, lastKnownLocation)

        assertEquals(SavedLocation(37.7749, -122.4194), result?.location)
        assertFalse(result?.isFresh ?: true)
    }

    @Test
    fun returnsNullWhenNoLocationFixIsAvailable() {
        assertNull(LocationRepository.resolveLocation(null, null))
    }
}
