package com.techullurgy.chesskapp.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import chesskapp.shared.generated.resources.Res
import chesskapp.shared.generated.resources.ic_black_bishop
import chesskapp.shared.generated.resources.ic_black_queen
import chesskapp.shared.generated.resources.ic_white_king
import chesskapp.shared.generated.resources.ic_white_rook
import chesskapp.shared.generated.resources.ic_white_sepoy
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private data class Floater(
    val icon: DrawableResource,
    val x: Float,
    val y: Float,
    val size: Dp,
    val tilt: Float,
    val alpha: Float,
    val blur: Dp,
    val period: Int,
    val phase: Int,
)

private val floaters = listOf(
    Floater(Res.drawable.ic_white_king, -0.85f, -0.75f, 120.dp, -12f, 0.55f, 0.dp, 5200, 0),
    Floater(Res.drawable.ic_black_queen, 0.9f, -0.35f, 150.dp, 10f, 0.45f, 1.dp, 6400, 900),
    Floater(Res.drawable.ic_white_rook, -0.9f, 0.55f, 90.dp, 8f, 0.35f, 3.dp, 4800, 1700),
    Floater(Res.drawable.ic_black_bishop, 0.75f, 0.85f, 110.dp, -9f, 0.4f, 2.dp, 5600, 400),
    Floater(Res.drawable.ic_white_sepoy, 0.1f, -0.95f, 70.dp, 14f, 0.3f, 4.dp, 4400, 1300),
)

/** Decorative, softly drifting chess pieces scattered across the screen. */
@Composable
fun PieceCluster(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        floaters.forEach { f ->
            Image(
                painter = painterResource(f.icon),
                contentDescription = null,
                modifier = Modifier
                    .align(BiasAlignment(f.x, f.y))
                    .size(f.size)
                    .rotate(f.tilt)
                    .floating(amplitudePx = 18f, tiltDegrees = 3f, periodMillis = f.period, phaseOffsetMillis = f.phase)
                    .blur(f.blur)
                    .alpha(f.alpha)
            )
        }
    }
}
