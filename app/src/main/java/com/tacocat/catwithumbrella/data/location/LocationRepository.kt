package com.tacocat.catwithumbrella.data.location

import com.tacocat.catwithumbrella.domain.model.Location
import com.tacocat.catwithumbrella.domain.model.ResolvedLocation
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import timber.log.Timber

interface LocationRepository {
    val savedLocation: Flow<Location?>
    fun hasForegroundPermission(): Boolean
    fun hasBackgroundPermission(): Boolean
    suspend fun currentLocation(requireBackground: Boolean): ResolvedLocation?
    suspend fun save(location: Location)
}

class DefaultLocationRepository @Inject constructor(
    private val saved: SavedLocationDataSource,
    private val device: DeviceLocationDataSource,
    private val permissions: LocationPermissionChecker,
) : LocationRepository {
    override val savedLocation = saved.location.onEach { Timber.d("Saved location available=%s", it != null) }
    override fun hasForegroundPermission() = permissions.hasForeground()
    override fun hasBackgroundPermission() = permissions.hasBackground()
    override suspend fun currentLocation(requireBackground: Boolean) = device.current(requireBackground)
    override suspend fun save(location: Location) = saved.save(location)
}
