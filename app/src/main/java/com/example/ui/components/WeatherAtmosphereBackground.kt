package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.model.WeatherCategory
import com.example.data.model.WeatherCondition
import kotlin.random.Random

@Composable
fun WeatherAtmosphereBackground(
    condition: WeatherCondition?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val gradientColors = condition?.backgroundGradient ?: listOf(
        Color(0xFF0F1E36),
        Color(0xFF1B2E4B),
        Color(0xFF243B5A)
    )

    val color1 by animateColorAsState(gradientColors[0], tween(800, easing = FastOutSlowInEasing), label = "c1")
    val color2 by animateColorAsState(gradientColors[1], tween(800, easing = FastOutSlowInEasing), label = "c2")
    val color3 by animateColorAsState(gradientColors.getOrElse(2) { gradientColors.last() }, tween(800, easing = FastOutSlowInEasing), label = "c3")

    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "animProgress"
    )

    val isNight = condition?.isDay == false
    val category = condition?.category ?: WeatherCategory.CLEAR

    // Fixed particle seeds
    val stars = remember {
        List(40) {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2f + 1f)
        }
    }

    val raindrops = remember {
        List(35) {
            Pair(Random.nextFloat(), Random.nextFloat())
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(color1, color2, color3)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Night Stars
            if (isNight) {
                for (star in stars) {
                    val x = star.first * width
                    val y = star.second * (height * 0.6f)
                    val starAlpha = (0.3f + 0.7f * ((star.third + animProgress) % 1f))
                    drawCircle(
                        color = Color.White.copy(alpha = starAlpha),
                        radius = star.third,
                        center = Offset(x, y)
                    )
                }
            }

            // Day Sun Glow
            if (!isNight && (category == WeatherCategory.CLEAR || category == WeatherCategory.PARTLY_CLOUDY)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x33FFD54F),
                            Color(0x10FFA000),
                            Color.Transparent
                        ),
                        center = Offset(width * 0.85f, height * 0.15f),
                        radius = width * 0.75f
                    ),
                    center = Offset(width * 0.85f, height * 0.15f),
                    radius = width * 0.75f
                )
            }

            // Rain streaks
            if (category == WeatherCategory.RAIN || category == WeatherCategory.DRIZZLE || category == WeatherCategory.THUNDERSTORM) {
                val dropSpeed = 1.8f
                for ((index, drop) in raindrops.withIndex()) {
                    val x = drop.first * width
                    val initialY = drop.second * height
                    val currentY = (initialY + animProgress * height * dropSpeed) % height
                    val streakLength = if (category == WeatherCategory.DRIZZLE) 16f else 28f

                    drawLine(
                        color = Color(0x66B0BEC5),
                        start = Offset(x, currentY),
                        end = Offset(x - 3f, currentY + streakLength),
                        strokeWidth = if (category == WeatherCategory.DRIZZLE) 1.2f else 2f
                    )
                }
            }

            // Snowflakes
            if (category == WeatherCategory.SNOW) {
                for ((index, flake) in raindrops.withIndex()) {
                    val x = (flake.first * width + (animProgress * 30f * (if (index % 2 == 0) 1 else -1))) % width
                    val initialY = flake.second * height
                    val currentY = (initialY + animProgress * height * 0.6f) % height
                    drawCircle(
                        color = Color.White.copy(alpha = 0.75f),
                        radius = if (index % 3 == 0) 3.5f else 2f,
                        center = Offset(x, currentY)
                    )
                }
            }
        }

        content()
    }
}
