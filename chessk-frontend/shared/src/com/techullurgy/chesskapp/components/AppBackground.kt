package com.techullurgy.chesskapp.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen backdrop: a deep gradient with three slowly drifting "aurora" glows
 * and a faint checkerboard texture. All animation state is read in the draw phase,
 * so nothing recomposes while it runs.
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = ChessKTheme.colors

    val transition = rememberInfiniteTransition(label = "aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(36_000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(colors.backgroundTop, colors.backgroundBottom)))

                val w = size.width
                val h = size.height
                val r = maxOf(w, h) * 0.55f

                fun glow(color: Color, cx: Float, cy: Float, radius: Float) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(color.copy(alpha = 0.38f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = radius
                        ),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                }

                glow(colors.auroraA, w * (0.25f + 0.12f * sin(phase)), h * (0.20f + 0.10f * cos(phase)), r)
                glow(colors.auroraB, w * (0.80f + 0.10f * cos(phase * 1f + 1f)), h * (0.35f + 0.12f * sin(phase + 2f)), r * 0.8f)
                glow(colors.auroraC, w * (0.55f + 0.14f * sin(phase + 4f)), h * (0.90f + 0.06f * cos(phase + 3f)), r * 0.9f)

                // Faint checkerboard texture for brand feel
                val cell = 56.dp.toPx()
                val tint = colors.textPrimary.copy(alpha = 0.025f)
                var y = 0f
                var row = 0
                while (y < h) {
                    var x = if (row % 2 == 0) 0f else cell
                    while (x < w) {
                        drawRect(tint, Offset(x, y), Size(cell, cell))
                        x += cell * 2
                    }
                    y += cell
                    row++
                }
            }
    ) {
        content()
    }
}
