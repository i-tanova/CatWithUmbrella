package com.tacocat.catwithumbrella.data.weather

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.tacocat.catwithumbrella.domain.model.Location
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import timber.log.Timber

class GeocoderDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun cityName(location: Location): String? = withContext(ioDispatcher) {
        if (!Geocoder.isPresent()) return@withContext null
        val geocoder = Geocoder(context)
        val (lat, lng) = location
        val address = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine<Address?> { continuation ->
                    geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            continuation.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            Timber.w("Geocoding failed")
                            continuation.resume(null)
                        }
                    })
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
            }
        } catch (e: IOException) {
            Timber.w("Geocoding unavailable")
            null
        }
        address?.let { it.locality ?: it.subAdminArea ?: it.adminArea }?.takeIf(String::isNotBlank)
    }
}
