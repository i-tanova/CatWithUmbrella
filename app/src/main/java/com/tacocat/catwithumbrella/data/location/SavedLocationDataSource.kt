package com.tacocat.catwithumbrella.data.location

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import com.tacocat.catwithumbrella.domain.model.Location
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber

class SavedLocationDataSource @Inject constructor(private val store: DataStore<Preferences>) {
    private val latitudeKey = doublePreferencesKey("latitude")
    private val longitudeKey = doublePreferencesKey("longitude")

    val location: Flow<Location?> = store.data.map { preferences ->
        val latitude = preferences[latitudeKey]
        val longitude = preferences[longitudeKey]
        if (latitude != null && longitude != null) Location(latitude, longitude) else null
    }

    suspend fun save(location: Location) {
        store.edit {
            it[latitudeKey] = location.latitude
            it[longitudeKey] = location.longitude
        }
        Timber.d("Location saved")
    }
}
