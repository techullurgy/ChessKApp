package com.techullurgy.chesskapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.theme.ChessKTheme

private const val GLOW_LAYERS = 10

/**
 * Translucent "frosted" surface with a soft highlight stroke.
 *
 * When [glow] is set, a soft halo is drawn *outside* the card only. (A regular drop shadow
 * would show through the translucent fill as a visible inner rectangle.)
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    glow: Color? = null,
    content: @Composable () -> Unit
) {
    val colors = ChessKTheme.colors
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .then(
                if (glow == null) Modifier else Modifier.drawBehind {
                    val radius = cornerRadius.toPx()
                    val step = 2.dp.toPx()
                    val card = Path().apply {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                0f, 0f, size.width, size.height, CornerRadius(radius)
                            )
                        )
                    }
                    clipPath(card, ClipOp.Difference) {
                        for (i in 1..GLOW_LAYERS) {
                            val grow = i * step
                            drawRoundRect(
                                color = glow.copy(alpha = 0.16f * (1f - i / (GLOW_LAYERS + 1f))),
                                topLeft = Offset(-grow, -grow),
                                size = Size(size.width + grow * 2, size.height + grow * 2),
                                cornerRadius = CornerRadius(radius + grow),
                                style = Stroke(step + 0.5f)
                            )
                        }
                    }
                }
            )
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(colors.surfaceStrong, colors.surface)),
                shape
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(colors.surfaceStroke, colors.surfaceStroke.copy(alpha = 0.06f))),
                shape
            )
    ) {
        content()
    }
}
