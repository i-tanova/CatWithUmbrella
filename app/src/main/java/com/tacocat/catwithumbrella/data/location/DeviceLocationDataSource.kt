package com.tacocat.catwithumbrella.data.location

import android.annotation.SuppressLint
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.tacocat.catwithumbrella.domain.model.Location
import com.tacocat.catwithumbrella.domain.model.ResolvedLocation
import javax.inject.Inject
import kotlinx.coroutines.tasks.await
import timber.log.Timber

class DeviceLocationDataSource @Inject constructor(
    private val client: FusedLocationProviderClient,
    private val permissions: LocationPermissionChecker,
) {
    @SuppressLint("MissingPermission")
    suspend fun current(requireBackground: Boolean): ResolvedLocation? {
        if (!permissions.hasForeground() || (requireBackground && !permissions.hasBackground())) {
            Timber.d("Location request skipped: missing permission")
            return null
        }
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(60_000)
            .setDurationMillis(30_000)
            .build()
        return try {
            val fresh = client.getCurrentLocation(request, null).await()
            val fix = fresh ?: client.lastLocation.await() ?: return null
            Timber.d("Location resolved; fresh=%s", fresh != null)
            ResolvedLocation(Location(fix.latitude, fix.longitude), isFresh = fresh != null)
        } catch (e: SecurityException) {
            Timber.w("Location permission revoked during request")
            null
        } catch (e: ApiException) {
            Timber.w("Device location unavailable: %d", e.statusCode)
            null
        }
    }
}
