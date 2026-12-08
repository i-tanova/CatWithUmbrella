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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

data class SavedLocation(
    val latitude: Double,
    val longitude: Double,
)

private val Context.locationDataStore by preferencesDataStore(name = "last_location")

object LocationRepository {

    private val latitudeKey = doublePreferencesKey("latitude")
    private val longitudeKey = doublePreferencesKey("longitude")

    suspend fun lastLocation(context: Context): SavedLocation? {
        val preferences = context.applicationContext.locationDataStore.data.first()
        val latitude = preferences[latitudeKey] ?: return null
        val longitude = preferences[longitudeKey] ?: return null
        return SavedLocation(latitude, longitude)
    }

    suspend fun saveLastLocation(context: Context, location: SavedLocation) {
        context.applicationContext.locationDataStore.edit { preferences ->
            preferences[latitudeKey] = location.latitude
            preferences[longitudeKey] = location.longitude
        }
    }

    suspend fun clearLastLocation(context: Context) {
        context.applicationContext.locationDataStore.edit { preferences ->
            preferences.remove(latitudeKey)
            preferences.remove(longitudeKey)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun freshLocation(
        context: Context,
        requireBackgroundPermission: Boolean = false,
    ): SavedLocation? {
        if (!hasLocationPermission(context)) return null
        if (requireBackgroundPermission && !hasBackgroundLocationPermission(context)) return null

        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(0)
            .setDurationMillis(30_000)
            .build()
        val location = LocationServices.getFusedLocationProviderClient(context.applicationContext)
            .getCurrentLocation(request, null)
            .await() ?: return null
        return SavedLocation(location.latitude, location.longitude)
    }

    fun hasLocationPermission(context: Context): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    fun hasBackgroundLocationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
}
