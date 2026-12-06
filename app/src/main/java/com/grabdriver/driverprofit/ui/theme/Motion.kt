package com.grabdriver.driverprofit.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

object AppMotion {
    val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    const val FastMs = 150
    const val MediumMs = 220
    const val NavigationMs = 280
    const val NumberMs = 360
}

/**
 * Tweens a [Double] value with [AppMotion.EaseOut]. When [startFromZero] is true,
 * the initial entry animates from 0 while subsequent updates tween from the prior value.
 */
@Composable
fun rememberAnimatedDouble(
    targetValue: Double,
    startFromZero: Boolean = true,
    durationMillis: Int = AppMotion.NumberMs
): Double {
    var entered by remember { mutableStateOf(!startFromZero) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val effectiveTarget = if (entered) targetValue.toFloat() else 0f
    val animated by animateFloatAsState(
        targetValue = effectiveTarget,
        animationSpec = tween(durationMillis = durationMillis, easing = AppMotion.EaseOut),
        label = "AnimatedDouble"
    )
    return if (entered && animated == effectiveTarget) targetValue else animated.toDouble()
}

/**
 * Tweens an [Int] counter with [AppMotion.EaseOut]. When [startFromZero] is true,
 * the initial entry animates from 0 while subsequent updates tween from the prior value.
 */
@Composable
fun rememberAnimatedInt(
    targetValue: Int,
    startFromZero: Boolean = true,
    durationMillis: Int = AppMotion.NumberMs
): Int {
    var entered by remember { mutableStateOf(!startFromZero) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val effectiveTarget = if (entered) targetValue else 0
    val animated by animateIntAsState(
        targetValue = effectiveTarget,
        animationSpec = tween(durationMillis = durationMillis, easing = AppMotion.EaseOut),
        label = "AnimatedInt"
    )
    return animated
}
