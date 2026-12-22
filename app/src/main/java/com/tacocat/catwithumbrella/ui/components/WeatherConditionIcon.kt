package com.tacocat.catwithumbrella.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.domain.model.WeatherCondition
import com.tacocat.catwithumbrella.ui.theme.CatTheme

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

class WeatherConditionProvider : PreviewParameterProvider<WeatherCondition> {
    override val values = WeatherCondition.entries.asSequence()
}

@PreviewLightDark
@Composable
private fun WeatherConditionIconPreview(@PreviewParameter(WeatherConditionProvider::class) condition: WeatherCondition) {
    CatTheme { WeatherConditionIcon(condition) }
}
