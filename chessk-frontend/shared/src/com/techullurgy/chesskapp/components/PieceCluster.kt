package com.techullurgy.chesskapp.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private data class Floater(val x: Float, val y: Float, val size: Dp, val alpha: Float, val period: Int, val phase: Int)

private val floaters = listOf(
    Floater(-0.95f, -0.8f, 190.dp, 0.10f, 6200, 0),
    Floater(1.0f, 0.15f, 230.dp, 0.07f, 7400, 900),
    Floater(-0.8f, 0.95f, 160.dp, 0.07f, 5600, 1700),
)

/** Decorative, softly drifting brand pieces (the app-icon piece) in the background. */
@Composable
fun PieceCluster(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        floaters.forEach { f ->
            Canvas(
                Modifier
                    .align(BiasAlignment(f.x, f.y))
                    .size(f.size)
                    .floating(amplitudePx = 14f, tiltDegrees = 3f, periodMillis = f.period, phaseOffsetMillis = f.phase)
            ) { drawBrandPiece(fraction = 1f, alpha = f.alpha) }
        }
    }
}
