package com.tacocat.catwithumbrella.ui.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tacocat.catwithumbrella.BuildConfig
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.domain.model.DayForecast
import com.tacocat.catwithumbrella.domain.model.WeatherCondition
import com.tacocat.catwithumbrella.ui.DropsLoadingScreen
import com.tacocat.catwithumbrella.ui.LocationLoadingScreen
import com.tacocat.catwithumbrella.ui.components.LocationRefreshControl
import com.tacocat.catwithumbrella.ui.components.WeatherConditionIcon
import com.tacocat.catwithumbrella.ui.theme.CatTheme
import com.tacocat.catwithumbrella.ui.theme.DividerColor
import com.tacocat.catwithumbrella.ui.theme.MainTextColor
import com.tacocat.catwithumbrella.ui.theme.ScreenBackground
import com.tacocat.catwithumbrella.ui.theme.SecondaryTextColor
import com.tacocat.catwithumbrella.ui.theme.SelectedRowBackground
import kotlinx.coroutines.delay
import timber.log.Timber

private const val MIN_DROPS_LOADING_SCREEN_DURATION_NANOS = 2_000_000_000L
private const val SCREEN_TRANSITION_DURATION_MILLIS = 350

@Composable
fun WeatherScreen(
    state: WeatherUiState,
    onDaySelected: (Day) -> Unit,
    onLocationRefresh: () -> Unit,
) {
    val showDropsLoadingScreen = remember { mutableStateOf(false) }
    val dropsLoadingStartedAtNanos = remember { mutableLongStateOf(0L) }

    LaunchedEffect(state) {
        if (BuildConfig.DEBUG) {
            Timber.tag("WeatherScreen").d(
                "State changed: phase=%s, hasLocationName=%s, day=%s, permission=%s, refreshError=%s",
                state.phase.javaClass.simpleName,
                state.locationName != null,
                state.selectedDay,
                state.permission,
                state.locationRefreshError,
            )
        }
    }

    val isLoadingForecast = state.phase == WeatherPhase.LoadingForecast
    LaunchedEffect(isLoadingForecast) {
        if (isLoadingForecast) {
            showDropsLoadingScreen.value = true
            dropsLoadingStartedAtNanos.longValue = withFrameNanos { it }
        } else if (showDropsLoadingScreen.value) {
            val nowNanos = withFrameNanos { it }
            val elapsedNanos = nowNanos - dropsLoadingStartedAtNanos.longValue
            val remainingNanos = MIN_DROPS_LOADING_SCREEN_DURATION_NANOS - elapsedNanos
            if (remainingNanos > 0) {
                delay((remainingNanos + 999_999L) / 1_000_000L)
            }
            showDropsLoadingScreen.value = false
        }
    }

    AnimatedContent(
        targetState = if (showDropsLoadingScreen.value) state.copy(phase = WeatherPhase.LoadingForecast) else state,
        contentKey = { it.phase.screenMode },
        transitionSpec = {
            (
                fadeIn(tween(SCREEN_TRANSITION_DURATION_MILLIS)) +
                    slideInVertically(
                        animationSpec = tween(SCREEN_TRANSITION_DURATION_MILLIS),
                        initialOffsetY = { height -> height / 24 },
                    )
                ) togetherWith fadeOut(tween(SCREEN_TRANSITION_DURATION_MILLIS))
        },
        label = "weather screen transition",
    ) { target ->
        when (target.phase.screenMode) {
            WeatherScreenMode.ForecastLoading -> {
                DropsLoadingScreen(locationName = target.locationName)
            }

            WeatherScreenMode.LocationLoading -> {
                LocationLoadingScreen(
                    locationRefreshError = target.locationRefreshError,
                    onRefreshLocation = onLocationRefresh,
                )
            }

            WeatherScreenMode.Weather -> {
                WeatherContent(target, onDaySelected, onLocationRefresh)
            }
        }
    }
}

private enum class WeatherScreenMode {
    ForecastLoading,
    LocationLoading,
    Weather,
}

private val WeatherPhase.screenMode: WeatherScreenMode
    get() = when (this) {
        WeatherPhase.LoadingForecast -> WeatherScreenMode.ForecastLoading
        WeatherPhase.ForecastUnavailable, is WeatherPhase.Ready -> WeatherScreenMode.Weather
        WeatherPhase.LoadingSavedLocation, WeatherPhase.NeedsLocation, WeatherPhase.ResolvingLocation ->
            WeatherScreenMode.LocationLoading
    }

@Composable
private fun WeatherContent(
    state: WeatherUiState,
    onDaySelected: (Day) -> Unit,
    onLocationRefresh: () -> Unit,
) {
    val days = (state.phase as? WeatherPhase.Ready)?.days
    val selectedForecast = days?.get(state.selectedDay)
    val isRaining = selectedForecast?.rainExpected
    val selectedCondition = selectedForecast?.condition

    Surface(modifier = Modifier.fillMaxSize(), color = ScreenBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(6.dp),
                color = ScreenBackground,
                border = BorderStroke(1.dp, DividerColor),
            ) {
                Image(
                    painter = painterResource(R.drawable.umbrella_app_icon),
                    contentDescription = stringResource(R.string.app_icon_description),
                    modifier = Modifier.padding(8.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.do_i_need_umbrella),
                color = SecondaryTextColor,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(state.selectedDay.label),
                color = SecondaryTextColor,
                fontSize = 24.sp,
            )
            Text(
                text = stringResource(
                    when (isRaining) {
                        true -> R.string.answer_yes
                        false -> R.string.answer_no
                        null -> R.string.answer_not_sure
                    }
                ),
                color = MainTextColor,
                fontSize = 60.sp,
                lineHeight = 68.sp,
            )
            Text(
                text = stringResource(
                    when {
                        isRaining == true -> R.string.condition_rain_expected
                        selectedCondition == null -> R.string.forecast_unavailable
                        else -> selectedCondition.label
                    }
                ),
                color = SecondaryTextColor,
                fontSize = 14.sp,
            )

            Spacer(modifier = Modifier.height(40.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = DividerColor)
                Day.entries.forEach { day ->
                    DayForecastRow(
                        day = day,
                        forecast = days?.get(day),
                        selected = state.selectedDay == day,
                        onClick = { onDaySelected(day) },
                    )
                    HorizontalDivider(color = DividerColor)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            LocationRefreshControl(
                label = state.locationName ?: stringResource(R.string.current_location),
                isRefreshing = state.phase == WeatherPhase.ResolvingLocation,
                enabled = state.permission == PermissionStep.None,
                onClick = onLocationRefresh,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            state.locationRefreshError?.let { error ->
                Text(
                    text = stringResource(
                        when (error) {
                            LocationRefreshError.PermissionDenied -> R.string.location_permission_denied
                            LocationRefreshError.Unavailable -> R.string.location_unavailable
                        }
                    ),
                    color = SecondaryTextColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun DayForecastRow(
    day: Day,
    forecast: DayForecast?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val condition = forecast?.condition ?: WeatherCondition.Cloudy
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .background(if (selected) SelectedRowBackground else ScreenBackground)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(day.rowLabel),
            color = SecondaryTextColor,
            fontSize = 18.sp,
        )
        WeatherConditionIcon(condition = condition)
    }
}

class WeatherPreviewStates : PreviewParameterProvider<WeatherUiState> {
    override val values = sequence {
        val ready = WeatherUiState(
            phase = WeatherPhase.Ready(
                mapOf(
                    Day.Today to DayForecast(false, WeatherCondition.Sunny),
                    Day.Tomorrow to DayForecast(false, WeatherCondition.Cloudy),
                    Day.Weekend to DayForecast(true, WeatherCondition.Rain),
                ),
            ),
            locationName = "San Francisco",
            permission = PermissionStep.None,
        )
        yield(ready)
        yield(ready.copy(selectedDay = Day.Weekend))
        yield(ready.copy(phase = WeatherPhase.ForecastUnavailable))
        yield(ready.copy(locationRefreshError = LocationRefreshError.Unavailable))
        yield(ready.copy(locationRefreshError = LocationRefreshError.PermissionDenied))
        yield(ready.copy(phase = WeatherPhase.LoadingForecast))
        yield(WeatherUiState())
    }
}

@PreviewLightDark
@Composable
private fun WeatherScreenPreview(@PreviewParameter(WeatherPreviewStates::class) state: WeatherUiState) {
    CatTheme { WeatherScreen(state, onDaySelected = {}, onLocationRefresh = {}) }
}

@PreviewLightDark
@Composable
private fun WeatherContentPreview() {
    CatTheme { WeatherContent(WeatherPreviewStates().values.first(), {}, {}) }
}

@PreviewLightDark
@Composable
private fun SelectedDayForecastRowPreview() {
    CatTheme { DayForecastRow(Day.Today, DayForecast(true, WeatherCondition.Rain), selected = true) {} }
}

@PreviewLightDark
@Composable
private fun DayForecastRowPreview() {
    CatTheme { DayForecastRow(Day.Tomorrow, null, selected = false) {} }
}

private val Day.label: Int
    get() = when (this) {
        Day.Today -> R.string.day_today
        Day.Tomorrow -> R.string.day_tomorrow
        Day.Weekend -> R.string.day_weekend
    }

private val Day.rowLabel: Int
    get() = when (this) {
        Day.Today -> R.string.day_today_lowercase
        Day.Tomorrow -> R.string.day_tomorrow_lowercase
        Day.Weekend -> R.string.day_weekend_lowercase
    }

private val WeatherCondition.label: Int
    get() = when (this) {
        WeatherCondition.Sunny -> R.string.condition_clear_sky
        WeatherCondition.Cloudy -> R.string.condition_overcast
        WeatherCondition.Rain -> R.string.condition_rain_expected
        WeatherCondition.Snow -> R.string.condition_snow_expected
        WeatherCondition.StrongWind -> R.string.condition_gusts
    }
