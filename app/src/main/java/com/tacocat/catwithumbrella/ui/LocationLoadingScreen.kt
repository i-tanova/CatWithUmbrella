package com.tacocat.catwithumbrella.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tacocat.catwithumbrella.LocationRefreshError
import com.tacocat.catwithumbrella.R

@Composable
fun LocationLoadingScreen(
    isLoadingSavedLocation: Boolean = false,
    isRefreshingLocation: Boolean = false,
    locationRefreshError: LocationRefreshError? = null,
    onRefreshLocation: () -> Unit = {},
) {
    val message = when (locationRefreshError) {
        LocationRefreshError.PermissionDenied -> R.string.location_permission_denied
        LocationRefreshError.Unavailable -> R.string.location_unavailable
        null -> if (isLoadingSavedLocation || isRefreshingLocation) {
            R.string.loading_location
        } else {
            R.string.tap_to_set_location
        }
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScreenBackground,
    ) {
        Column(
            modifier = Modifier.safeDrawingPadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.umbrella_app_icon),
                contentDescription = stringResource(R.string.app_icon_description),
                modifier = Modifier.size(220.dp),
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (isLoadingSavedLocation) {
                CircularProgressIndicator(
                    modifier = Modifier.size(40.dp),
                    color = SecondaryTextColor,
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
            Text(
                text = stringResource(message),
                color = SecondaryTextColor,
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LocationRefreshControl(
                label = stringResource(R.string.use_current_location),
                isRefreshing = isRefreshingLocation,
                enabled = !isLoadingSavedLocation,
                onClick = onRefreshLocation,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun LocationLoadingScreenPreview() {
    CatTheme {
        LocationLoadingScreen()
    }
}
