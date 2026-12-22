package com.tacocat.catwithumbrella.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark

@Composable
fun CatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(background = Black, surface = Black, onBackground = SecondaryTextColor),
        content = content,
    )
}

@PreviewLightDark
@Composable
private fun CatThemePreview() {
    CatTheme { androidx.compose.material3.Text("CatWithUmbrella") }
}
