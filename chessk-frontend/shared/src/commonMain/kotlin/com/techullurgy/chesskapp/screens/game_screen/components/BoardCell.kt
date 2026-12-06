package com.techullurgy.chesskapp.screens.game_screen.components

import com.techullurgy.chesskapp.screens.game_screen.models.label
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.zIndex
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.screens.game_screen.models.UiPiece
import org.jetbrains.compose.resources.painterResource

internal enum class CellState {
    Normal, Selected, InCheck, AvailableMove, LastMove
}

/**
 * A single square. Highlights cross-fade, available moves pop in as dots (or capture
 * rings when the square is occupied), a king in check pulses red and pieces spring in.
 */
@Composable
internal fun BoardCell(
    cellColor: Color,
    piece: UiPiece?,
    cellState: CellState,
    modifier: Modifier = Modifier,
    /** When this square is the destination of the latest move: (dx, dy) in squares from where the piece came. */
    slideFrom: Pair<Int, Int>? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = ChessKTheme.colors

    // 0 = piece still at its origin square, 1 = arrived. Re-runs for every new move that lands here.
    val slide = remember { Animatable(1f) }
    val inspecting = LocalInspectionMode.current
    LaunchedEffect(slideFrom, piece) {
        if (slideFrom != null && !inspecting) {
            slide.snapTo(0f)
            slide.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
        } else {
            slide.snapTo(1f)
        }
    }
    val sliding = slideFrom != null && slide.value < 1f

    val overlay by animateColorAsState(
        targetValue = when (cellState) {
            CellState.Selected -> colors.cellSelectedColor.copy(alpha = 0.75f)
            CellState.LastMove -> colors.cellLastMoveColor.copy(alpha = 0.45f)
            CellState.InCheck -> Color.Transparent
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "cellOverlay"
    )

    // Pulsing red radial glow while in check
    val pulse by rememberInfiniteTransition(label = "checkPulse").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "checkAlpha"
    )

    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            // Keep the travelling piece above its neighbours while it slides.
            .zIndex(if (sliding) 1f else 0f)
            // Exposes the cell's highlight (Selected, AvailableMove, InCheck, LastMove) to accessibility and tests.
            .semantics { stateDescription = cellState.name }
            .background(cellColor)
            .background(overlay)
            .then(
                if (cellState == CellState.InCheck) Modifier.drawBehind {
                    drawRect(
                        Brush.radialGradient(
                            listOf(colors.cellInCheckColor.copy(alpha = pulse), Color.Transparent),
                            center = center,
                            radius = size.maxDimension * 0.75f
                        )
                    )
                } else Modifier
            )
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                ) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // Piece: springs in whenever the piece on this square changes
        AnimatedContent(
            targetState = piece,
            transitionSpec = {
                if (slideFrom != null) return@AnimatedContent EnterTransition.None togetherWith ExitTransition.None
                (fadeIn(tween(160)) + scaleIn(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), initialScale = 0.4f)) togetherWith
                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.6f))
            },
            modifier = Modifier.fillMaxSize().graphicsLayer {
                if (slideFrom != null) {
                    val remaining = 1f - slide.value
                    translationX = slideFrom.first * size.width * remaining
                    translationY = slideFrom.second * size.height * remaining
                }
            },
            contentAlignment = Alignment.Center,
            label = "piece"
        ) { current ->
            if (current != null) {
                Image(
                    painter = painterResource(current.icon),
                    contentDescription = current.label,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            } else {
                Box(Modifier.fillMaxSize())
            }
        }

        // Available-move marker: dot on empty squares, ring on capturable pieces
        val showMarker = cellState == CellState.AvailableMove
        val markerScale by animateFloatAsState(
            targetValue = if (showMarker) 1f else 0f,
            animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
            label = "markerScale"
        )
        if (markerScale > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = markerScale; scaleY = markerScale; alpha = markerScale.coerceIn(0f, 1f) }
                    .drawBehind {
                        if (piece == null) {
                            drawCircle(colors.cellAvailableColor.copy(alpha = 0.85f), radius = size.minDimension * 0.17f, center = Offset(size.width / 2, size.height / 2))
                        } else {
                            drawCircle(
                                colors.cellAvailableColor.copy(alpha = 0.9f),
                                radius = size.minDimension * 0.46f,
                                style = Stroke(size.minDimension * 0.08f)
                            )
                        }
                    }
            )
        }
    }
}
