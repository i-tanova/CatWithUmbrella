package com.tacocat.catwithumbrella.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.ui.components.LocationRefreshButton
import com.tacocat.catwithumbrella.ui.theme.CatTheme
import com.tacocat.catwithumbrella.ui.theme.DividerColor
import com.tacocat.catwithumbrella.ui.theme.MainTextColor
import com.tacocat.catwithumbrella.ui.theme.ScreenBackground
import com.tacocat.catwithumbrella.ui.theme.SecondaryTextColor
import com.tacocat.catwithumbrella.ui.weather.LocationRefreshError

@Composable
fun LocationLoadingScreen(
    isLoadingForecast: Boolean = false,
    locationName: String? = null,
    locationRefreshError: LocationRefreshError? = null,
    onRefreshLocation: () -> Unit = {},
) {
    val message = when (locationRefreshError) {
        LocationRefreshError.PermissionDenied -> R.string.location_permission_denied
        LocationRefreshError.Unavailable -> R.string.location_unavailable
        null -> if (isLoadingForecast) R.string.loading_forecast else R.string.loading_location
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScreenBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(4.dp),
                color = ScreenBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, DividerColor),
            ) {
                Image(
                    painter = painterResource(R.drawable.umbrella_app_icon),
                    contentDescription = stringResource(R.string.app_icon_description),
                    modifier = Modifier.size(36.dp),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.do_i_need_umbrella),
                color = SecondaryTextColor,
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(0.9f))
            if (locationRefreshError == null) {
                FallingRainAnimation()
            } else {
                Spacer(modifier = Modifier.size(width = 180.dp, height = 148.dp))
            }
            Spacer(modifier = Modifier.height(42.dp))
            Text(
                text = stringResource(message),
                color = MainTextColor,
                fontSize = if (locationRefreshError == null) 28.sp else 18.sp,
                textAlign = TextAlign.Center,
            )
            if (locationRefreshError == null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        if (isLoadingForecast) {
                            R.string.loading_forecast_subtitle
                        } else {
                            R.string.loading_location_subtitle
                        }
                    ),
                    color = SecondaryTextColor,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(1.1f))
            Text(
                text = locationName ?: stringResource(R.string.current_location),
                color = SecondaryTextColor,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (locationRefreshError == LocationRefreshError.Unavailable) {
                LocationRefreshButton(
                    contentDescription = stringResource(R.string.refresh_location_button),
                    isRefreshing = false,
                    onClick = onRefreshLocation,
                )
            }
        }
    }
}

@Composable
private fun FallingRainAnimation() {
    val transition = rememberInfiniteTransition(label = "falling-rain")
    val leftDrop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1200)),
        label = "left-drop",
    )
    val centerDrop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1200, delayMillis = 300)),
        label = "center-drop",
    )
    val rightDrop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1200, delayMillis = 600)),
        label = "right-drop",
    )

    Canvas(modifier = Modifier.size(width = 180.dp, height = 148.dp)) {
        val dropWidth = 22.dp.toPx()
        val dropHeight = 36.dp.toPx()
        val fallDistance = 70.dp.toPx()
        val strokeWidth = 1.5.dp.toPx()
        val dropCenters = listOf(38.dp.toPx(), 90.dp.toPx(), 142.dp.toPx())
        val progress = listOf(leftDrop, centerDrop, rightDrop)

        fun dropPath(centerX: Float, top: Float): Path =
            Path().apply {
                moveTo(centerX, top)
                cubicTo(
                    centerX - dropWidth * 0.16f,
                    top + dropHeight * 0.28f,
                    centerX - dropWidth * 0.5f,
                    top + dropHeight * 0.55f,
                    centerX - dropWidth * 0.5f,
                    top + dropHeight * 0.72f,
                )
                cubicTo(
                    centerX - dropWidth * 0.5f,
                    top + dropHeight * 0.92f,
                    centerX - dropWidth * 0.25f,
                    top + dropHeight,
                    centerX,
                    top + dropHeight,
                )
                cubicTo(
                    centerX + dropWidth * 0.25f,
                    top + dropHeight,
                    centerX + dropWidth * 0.5f,
                    top + dropHeight * 0.92f,
                    centerX + dropWidth * 0.5f,
                    top + dropHeight * 0.72f,
                )
                cubicTo(
                    centerX + dropWidth * 0.5f,
                    top + dropHeight * 0.55f,
                    centerX + dropWidth * 0.16f,
                    top + dropHeight * 0.28f,
                    centerX,
                    top,
                )
                close()
            }

        progress.forEachIndexed { index, value ->
            val top = value * fallDistance
            val alpha = (1f - ((value - 0.78f) / 0.22f).coerceIn(0f, 1f))
            val drop = dropPath(dropCenters[index], top)
            if (index == 1) {
                drawPath(
                    path = drop,
                    color = SecondaryTextColor.copy(alpha = alpha),
                )
            } else {
                drawPath(
                    path = drop,
                    color = SecondaryTextColor.copy(alpha = alpha),
                    style = Stroke(width = strokeWidth),
                )
            }
        }

        progress.forEachIndexed { index, value ->
            val impact = ((value - 0.78f) / 0.22f).coerceIn(0f, 1f)
            val widths = listOf(30.dp.toPx(), 40.dp.toPx(), 30.dp.toPx())
            val heights = 8.dp.toPx()
            val centerX = dropCenters[index]
            drawOval(
                color = SecondaryTextColor.copy(alpha = 0.35f + impact * 0.65f),
                topLeft = Offset(centerX - widths[index] / 2f, 126.dp.toPx() - heights / 2f),
                size = Size(widths[index], heights),
                style = Stroke(width = strokeWidth),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LocationLoadingScreenPreview() {
    CatTheme {
        LocationLoadingScreen()
    }
}

@PreviewLightDark
@Composable
private fun LocationUnavailablePreview() {
    CatTheme { LocationLoadingScreen(locationRefreshError = LocationRefreshError.Unavailable) }
}

@PreviewLightDark
@Composable
private fun LocationDeniedPreview() {
    CatTheme { LocationLoadingScreen(locationRefreshError = LocationRefreshError.PermissionDenied) }
}

@PreviewLightDark
@Composable
private fun FallingRainPreview() {
    CatTheme { FallingRainAnimation() }
}
