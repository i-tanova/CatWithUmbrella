package com.tacocat.catwithumbrella.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.tacocat.catwithumbrella.ui.theme.CatTheme
import com.tacocat.catwithumbrella.ui.weather.WeatherRoute

private data object WeatherDestination

@Composable
fun CatNavHost(weatherContent: @Composable () -> Unit = { WeatherRoute() }) {
    NavDisplay(
        backStack = listOf(WeatherDestination),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = { key -> NavEntry(key) { weatherContent() } },
    )
}

@PreviewLightDark
@Composable
private fun CatNavHostPreview() {
    CatTheme { CatNavHost { LocationLoadingScreen() } }
}
