package com.tacocat.catwithumbrella.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.WeatherCondition

@Composable
fun WeatherConditionIcon(condition: WeatherCondition, modifier: Modifier = Modifier) {
    val (icon, description) = when (condition) {
        WeatherCondition.Sunny -> R.drawable.ic_weather_sunny to R.string.condition_clear_sky
        WeatherCondition.Cloudy -> R.drawable.ic_weather_cloudy to R.string.condition_overcast
        WeatherCondition.Rain -> R.drawable.ic_weather_rain to R.string.condition_rain_expected
        WeatherCondition.Snow -> R.drawable.ic_weather_snow to R.string.condition_snow_expected
        WeatherCondition.StrongWind -> R.drawable.ic_weather_wind to R.string.condition_gusts
    }

    Image(
        painter = painterResource(icon),
        contentDescription = stringResource(description),
        modifier = modifier.size(24.dp),
    )
}
