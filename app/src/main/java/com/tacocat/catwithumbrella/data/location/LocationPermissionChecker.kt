package com.tacocat.catwithumbrella.data.location

import android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class LocationPermissionChecker @Inject constructor(@ApplicationContext private val context: Context) {
    fun hasForeground() = granted(ACCESS_FINE_LOCATION) || granted(ACCESS_COARSE_LOCATION)

    fun hasBackground() = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || granted(ACCESS_BACKGROUND_LOCATION)

    private fun granted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
