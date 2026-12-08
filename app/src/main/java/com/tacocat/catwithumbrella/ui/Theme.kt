package com.tacocat.catwithumbrella.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun CatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(background = Black, surface = Black, onBackground = SecondaryTextColor),
        content = content,
    )
}
