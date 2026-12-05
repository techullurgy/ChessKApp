package com.techullurgy.chesskapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.theme.ChessKTheme

/** Translucent "frosted" surface with a soft highlight stroke. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    elevation: Dp = 24.dp,
    glow: Color? = null,
    content: @Composable () -> Unit
) {
    val colors = ChessKTheme.colors
    Box(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = glow ?: Color.Black, spotColor = glow ?: Color.Black)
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
