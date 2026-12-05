package com.techullurgy.chesskapp.screens.game_screen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.components.BrandMark
import com.techullurgy.chesskapp.components.GlassCard
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.screens.game_screen.models.GameState
import com.techullurgy.chesskapp.screens.game_screen.models.UiPiece
import org.jetbrains.compose.resources.painterResource

/** Brand on the left, pulsing "Live" badge on the right. */
@Composable
internal fun GameTopBar(modifier: Modifier = Modifier, compact: Boolean = false) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandMark(iconSize = if (compact) 28.dp else 36.dp, textSizeSp = if (compact) 18 else 22)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LocalGameAction.current?.let { GameActionPill(it) }
            LiveBadge()
        }
    }
}

@Composable
private fun LiveBadge() {
    val colors = ChessKTheme.colors
    val pulse by rememberInfiniteTransition(label = "live").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "livePulse"
    )
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(colors.surface, shape)
            .border(1.dp, colors.surfaceStroke, shape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).alpha(pulse).background(colors.success, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text("Live", style = ChessKTheme.typography.captionSemiBold, color = colors.textPrimary)
    }
}

/** Animated status pill: Check! > your move > opponent thinking. */
@Composable
internal fun TurnBanner(state: GameState.Data, modifier: Modifier = Modifier) {
    val colors = ChessKTheme.colors

    val mode = when {
        state.result != null -> BannerMode.Over
        state.kingCheckIndices.isNotEmpty() -> BannerMode.Check
        state.isYourTurn -> BannerMode.YourMove
        else -> BannerMode.Waiting
    }

    val bg by animateColorAsState(
        when (mode) {
            BannerMode.Check -> colors.danger
            BannerMode.Over -> colors.accentAlt
            BannerMode.YourMove -> colors.accent
            BannerMode.Waiting -> colors.surface
        },
        tween(350),
        label = "bannerBg"
    )
    val fg by animateColorAsState(
        when (mode) {
            BannerMode.Waiting, BannerMode.Over -> colors.textPrimary
            BannerMode.Check -> androidx.compose.ui.graphics.Color.White
            BannerMode.YourMove -> colors.textOnAccent
        },
        tween(350),
        label = "bannerFg"
    )

    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, colors.surfaceStroke, shape)
            .padding(horizontal = 20.dp, vertical = 11.dp)
            .animateContentSize(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                (slideInVertically(tween(280)) { it } + fadeIn(tween(280)) + scaleIn(initialScale = 0.9f)) togetherWith
                        (slideOutVertically(tween(200)) { -it } + fadeOut(tween(160)) + scaleOut(targetScale = 0.9f))
            },
            label = "bannerText"
        ) { m ->
            when (m) {
                BannerMode.Check -> Text("Check! Protect your king", style = ChessKTheme.typography.bodyBold, color = fg, fontSize = 15.sp)
                BannerMode.Over -> Text(state.result.orEmpty(), style = ChessKTheme.typography.bodyBold, color = fg, fontSize = 15.sp)
                BannerMode.YourMove -> Text("Your move", style = ChessKTheme.typography.bodyBold, color = fg, fontSize = 15.sp)
                BannerMode.Waiting -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Opponent is thinking", style = ChessKTheme.typography.bodyBold, color = fg, fontSize = 15.sp)
                    Spacer(Modifier.width(6.dp))
                    ThinkingDots(fg)
                }
            }
        }
    }
}

private enum class BannerMode { Check, YourMove, Waiting, Over }

@Composable
private fun ThinkingDots(color: androidx.compose.ui.graphics.Color) {
    val transition = rememberInfiniteTransition(label = "dots")
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(3) { i ->
            val a by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(600),
                    RepeatMode.Reverse,
                    initialStartOffset = androidx.compose.animation.core.StartOffset(i * 160)
                ),
                label = "dot$i"
            )
            Box(Modifier.size(5.dp).alpha(a).background(color, CircleShape))
        }
    }
}

/** Overlapping tray of captured pieces; new captures pop in. */
@Composable
internal fun CapturedPieces(pieces: List<UiPiece>, modifier: Modifier = Modifier) {
    val colors = ChessKTheme.colors
    GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 20.dp) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp).animateContentSize()) {
            Text("Captured", style = ChessKTheme.typography.captionSemiBold, color = colors.textSecondary)
            Spacer(Modifier.size(8.dp))
            if (pieces.isEmpty()) {
                Text("No captures yet", style = ChessKTheme.typography.caption, color = colors.textSecondary.copy(alpha = 0.6f))
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                    itemsIndexed(pieces) { _, piece ->
                        Image(
                            painter = painterResource(piece.icon),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}


/** What the top-bar pill does: resign while the game is running, leave once it is over. */
internal class GameAction(val label: String, val confirm: Boolean, val onClick: () -> Unit)

internal val LocalGameAction = androidx.compose.runtime.staticCompositionLocalOf<GameAction?> { null }

@Composable
private fun GameActionPill(action: GameAction) {
    val colors = ChessKTheme.colors
    var armed by androidx.compose.runtime.remember(action.label) { androidx.compose.runtime.mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    androidx.compose.material3.Text(
        text = if (armed) "Tap again to ${action.label.lowercase()}" else action.label,
        style = ChessKTheme.typography.captionBold,
        color = if (armed) androidx.compose.ui.graphics.Color.White else colors.textPrimary,
        modifier = Modifier
            .clip(shape)
            .background(if (armed) colors.danger else colors.surface, shape)
            .border(1.dp, colors.surfaceStroke, shape)
            .clickable {
                if (action.confirm && !armed) armed = true else action.onClick()
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
