package com.tacocat.catwithumbrella.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DropsLoadingScreen(locationName: String? = null) {
    LocationLoadingScreen(
        isLoadingForecast = true,
        locationName = locationName,
    )
}

@Preview
@Composable
private fun DropsLoadingScreenPreview() {
    CatTheme {
        DropsLoadingScreen(locationName = "CA 94043, USA")
    }
}
