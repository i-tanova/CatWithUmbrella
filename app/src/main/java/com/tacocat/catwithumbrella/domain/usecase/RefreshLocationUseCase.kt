package com.tacocat.catwithumbrella.domain.usecase

import com.tacocat.catwithumbrella.data.location.LocationRepository
import com.tacocat.catwithumbrella.domain.model.Location
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class RefreshLocationUseCase @Inject constructor(private val locations: LocationRepository) {
    suspend operator fun invoke(background: Boolean = false): Location? {
        val resolved = locations.currentLocation(requireBackground = background)
        if (resolved == null) return if (background) locations.savedLocation.first() else null
        if (!background || resolved.isFresh) locations.save(resolved.location)
        return resolved.location
    }
}
