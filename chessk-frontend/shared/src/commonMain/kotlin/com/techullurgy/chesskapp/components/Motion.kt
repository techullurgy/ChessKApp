package com.techullurgy.chesskapp.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.delay

/** Fades + slides its content in after `index * stepMillis`, giving lists a cascading entrance. */
@Composable
fun Staggered(
    index: Int,
    modifier: Modifier = Modifier,
    stepMillis: Int = 80,
    content: @Composable () -> Unit
) {
    // In previews / screenshot rendering there is no time to play the entrance, so show it at once.
    val inspecting = LocalInspectionMode.current
    var visible by remember { mutableStateOf(inspecting) }
    LaunchedEffect(Unit) {
        if (!visible) {
            delay(index * stepMillis.toLong())
            visible = true
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(500)) + slideInVertically(tween(500, easing = FastOutSlowInEasing)) { it / 3 }
    ) {
        content()
    }
}

/** Gentle endless vertical bob + tilt, read in the graphics layer (no recomposition). */
@Composable
fun Modifier.floating(
    amplitudePx: Float = 14f,
    tiltDegrees: Float = 4f,
    periodMillis: Int = 4200,
    phaseOffsetMillis: Int = 0,
): Modifier {
    val transition = rememberInfiniteTransition(label = "floating")
    val t by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMillis, easing = androidx.compose.animation.core.CubicBezierEasing(0.45f, 0f, 0.55f, 1f)),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = androidx.compose.animation.core.StartOffset(phaseOffsetMillis)
        ),
        label = "floatingT"
    )
    return graphicsLayer {
        translationY = t * amplitudePx
        rotationZ = t * tiltDegrees
    }
}

/** Endless 0..1 progress, handy for shimmer / sweep effects drawn in the draw phase. */
@Composable
fun rememberLoopProgress(periodMillis: Int, label: String = "loop"): androidx.compose.runtime.State<Float> {
    val transition = rememberInfiniteTransition(label = label)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing), RepeatMode.Restart),
        label = "${label}T"
    )
}
