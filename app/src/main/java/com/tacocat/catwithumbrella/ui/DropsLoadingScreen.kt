package com.tacocat.catwithumbrella.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.tacocat.catwithumbrella.ui.theme.CatTheme

@Composable
fun DropsLoadingScreen(locationName: String? = null) {
    LocationLoadingScreen(
        isLoadingForecast = true,
        locationName = locationName,
    )
}

@PreviewLightDark
@Composable
private fun DropsLoadingScreenPreview() {
    CatTheme {
        DropsLoadingScreen(locationName = "CA 94043, USA")
    }
}

@PreviewLightDark
@Composable
private fun DropsLoadingWithoutCityPreview() {
    CatTheme { DropsLoadingScreen() }
}
