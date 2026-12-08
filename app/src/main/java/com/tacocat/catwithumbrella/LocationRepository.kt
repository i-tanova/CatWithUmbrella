package com.tacocat.catwithumbrella

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import timber.log.Timber

data class SavedLocation(
    val latitude: Double,
    val longitude: Double,
)

data class ResolvedLocation(
    val location: SavedLocation,
    val isFresh: Boolean,
)

private val Context.locationDataStore by preferencesDataStore(name = "last_location")

object LocationRepository {

    private val latitudeKey = doublePreferencesKey("latitude")
    private val longitudeKey = doublePreferencesKey("longitude")

    suspend fun lastLocation(context: Context): SavedLocation? {
        logDebug("Reading saved location")
        val preferences = context.applicationContext.locationDataStore.data.first()
        val latitude = preferences[latitudeKey]
        val longitude = preferences[longitudeKey]
        val location = if (latitude != null && longitude != null) {
            SavedLocation(latitude, longitude)
        } else {
            null
        }
        logDebug(if (location == null) "No complete saved location found" else "Saved location found")
        return location
    }

    suspend fun saveLastLocation(context: Context, location: SavedLocation) {
        logDebug("Saving location")
        context.applicationContext.locationDataStore.edit { preferences ->
            preferences[latitudeKey] = location.latitude
            preferences[longitudeKey] = location.longitude
        }
        logDebug("Location saved")
    }

    suspend fun clearLastLocation(context: Context) {
        logDebug("Clearing saved location")
        context.applicationContext.locationDataStore.edit { preferences ->
            preferences.remove(latitudeKey)
            preferences.remove(longitudeKey)
        }
        logDebug("Saved location cleared")
    }

    @SuppressLint("MissingPermission")
    suspend fun currentLocation(
        context: Context,
        requireBackgroundPermission: Boolean = false,
    ): ResolvedLocation? {
        logDebug("Requesting current location; background permission required=$requireBackgroundPermission")
        if (!hasLocationPermission(context)) {
            logDebug("Location request skipped: foreground permission not granted")
            return null
        }
        if (requireBackgroundPermission && !hasBackgroundLocationPermission(context)) {
            logDebug("Location request skipped: background permission not granted")
            return null
        }

        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(TimeUnit.MINUTES.toMillis(1))
            .setDurationMillis(30_000)
            .build()
        val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)
        val freshLocation = try {
            client.getCurrentLocation(request, null).await()
        } catch (e: CancellationException) {
            logDebug("Current location request cancelled")
            throw e
        } catch (e: Exception) {
            logDebug("Fresh location request failed: ${e.javaClass.simpleName}")
            throw e
        }
        if (freshLocation != null) {
            logDebug("Fresh location fix received")
            return resolveLocation(freshLocation, null)
        }

        logDebug("No fresh fix; checking fused last-known location")
        val lastKnownLocation = try {
            client.lastLocation.await()
        } catch (e: CancellationException) {
            logDebug("Last-known location request cancelled")
            throw e
        } catch (e: Exception) {
            logDebug("Last-known location request failed: ${e.javaClass.simpleName}")
            throw e
        } ?: run {
            logDebug("No fresh or last-known location available")
            return null
        }
        logDebug("Using fused last-known location")
        return resolveLocation(null, lastKnownLocation)
    }

    internal fun resolveLocation(
        freshLocation: android.location.Location?,
        lastKnownLocation: android.location.Location?,
    ): ResolvedLocation? {
        val location = freshLocation ?: lastKnownLocation ?: return null
        return ResolvedLocation(
            location = SavedLocation(location.latitude, location.longitude),
            isFresh = freshLocation != null,
        )
    }

    fun hasLocationPermission(context: Context): Boolean {
        val granted = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        logDebug("Foreground location permission granted=$granted")
        return granted
    }

    fun hasBackgroundLocationPermission(context: Context): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
        logDebug("Background location permission granted=$granted")
        return granted
    }

    private fun logDebug(message: String) {
        if (BuildConfig.DEBUG) {
            Timber.tag("LocationRepository").d("%s", message)
        }
    }
}
