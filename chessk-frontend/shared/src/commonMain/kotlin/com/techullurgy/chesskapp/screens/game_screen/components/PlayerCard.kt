package com.techullurgy.chesskapp.screens.game_screen.components

import com.techullurgy.chesskapp.screens.game_screen.models.label
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.techullurgy.chesskapp.screens.game_screen.models.UiPiece
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.components.GlassCard
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.screens.game_screen.models.UiParticipant
import com.techullurgy.chesskapp.screens.game_screen.models.UiPieceColor
import kotlin.time.Duration.Companion.milliseconds

private const val LOW_TIME_MILLIS = 30_000L

/** Avatar + name + running clock. Glows and pulses while it is this player's turn. */
@Composable
internal fun PlayerCard(
    participant: UiParticipant,
    timeMillis: Long,
    isActive: Boolean,
    isYou: Boolean,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 56.dp,
    /** Pieces this player has captured, shown under their name; updates as the game progresses. */
    captured: List<UiPiece> = emptyList(),
    /** This player's material lead in points; shown as "+N" when positive. */
    materialLead: Int = 0,
) {
    val colors = ChessKTheme.colors
    val glow by animateColorAsState(colors.accent, tween(400), label = "cardGlow")

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        glow = if (isActive) glow else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(participant, isActive, avatarSize)

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f).animateContentSize()) {
                Text(
                    text = participant.name,
                    style = ChessKTheme.typography.titleBold,
                    fontSize = 19.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    text = (if (isYou) "You" else "Opponent") + " · " +
                            if (participant.assignedColor == UiPieceColor.White) "White" else "Black",
                    style = ChessKTheme.typography.caption,
                    color = colors.textSecondary,
                    maxLines = 1
                )
                if (captured.isNotEmpty()) {
                    Spacer(Modifier.size(6.dp))
                    CapturedTray(captured, materialLead)
                }
            }

            Spacer(Modifier.width(10.dp))

            ClockChip(timeMillis, isActive)
        }
    }
}

@Composable
private fun Avatar(
    participant: UiParticipant,
    isActive: Boolean,
    size: Dp,
) {
    val colors = ChessKTheme.colors

    val pulse by rememberInfiniteTransition(label = "avatarPulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Restart),
        label = "avatarPulseT"
    )
    val activeAmount by animateFloatAsState(if (isActive) 1f else 0f, tween(300), label = "avatarActive")

    Box(
        modifier = Modifier
            .size(size)
            .drawBehind {
                if (activeAmount > 0.01f) {
                    // expanding ring
                    drawCircle(
                        color = colors.accent.copy(alpha = (1f - pulse) * 0.6f * activeAmount),
                        radius = this.size.minDimension / 2f * (1f + pulse * 0.45f),
                        style = Stroke(3.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(colors.accentAlt, colors.auroraC)))
                .border(2.dp, if (isActive) colors.accent else colors.surfaceStroke, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = participant.name.firstOrNull()?.uppercase() ?: "?",
                style = ChessKTheme.typography.outway,
                fontSize = (size.value * 0.42f).sp,
                color = Color.White
            )
        }

        // piece-colour badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(size * 0.34f)
                .clip(CircleShape)
                .background(if (participant.assignedColor == UiPieceColor.White) Color.White else Color(0xFF2A0A12))
                .border(2.dp, colors.backgroundBottom, CircleShape)
        )
    }
}

@Composable
private fun ClockChip(timeMillis: Long, isActive: Boolean) {
    val colors = ChessKTheme.colors
    val low = timeMillis < LOW_TIME_MILLIS

    val bg by animateColorAsState(
        when {
            isActive && low -> colors.danger
            isActive -> colors.accent
            else -> colors.surface
        },
        tween(350),
        label = "clockBg"
    )
    val fg by animateColorAsState(
        if (isActive) colors.textOnAccent else colors.textPrimary,
        tween(350),
        label = "clockFg"
    )

    val lowPulse by rememberInfiniteTransition(label = "lowTime").animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "lowTimeAlpha"
    )

    val text = timeMillis.milliseconds.toComponents { minutes, seconds, _ ->
        minutes.toString().padStart(2, '0') + ":" + seconds.toString().padStart(2, '0')
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg.copy(alpha = if (isActive && low) bg.alpha * lowPulse else bg.alpha))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        text.forEach { ch -> RollingChar(ch, fg) }
    }
}

/** A single clock character that rolls vertically when its value changes. */
@Composable
private fun RollingChar(ch: Char, color: Color) {
    AnimatedContent(
        targetState = ch,
        transitionSpec = {
            (slideInVertically(tween(260)) { -it } + fadeIn(tween(260))) togetherWith
                    (slideOutVertically(tween(260)) { it } + fadeOut(tween(160)))
        },
        label = "clockChar"
    ) { c ->
        Text(
            text = c.toString(),
            style = ChessKTheme.typography.titleBold.copy(fontFeatureSettings = "tnum"),
            fontSize = 22.sp,
            color = color
        )
    }
}


/** Overlapping row of captured pieces; each new capture pops in. */
@Composable
private fun CapturedTray(pieces: List<UiPiece>, lead: Int) {
    val colors = ChessKTheme.colors
    // Stable keys (type + nth occurrence) so only genuinely new captures animate.
    val seen = mutableMapOf<UiPiece, Int>()
    val keyed = pieces.map { piece -> piece to "${piece::class.simpleName}-${piece.color}-${(seen[piece] ?: 0).plus(1).also { seen[piece] = it }}" }

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clipToBounds()) {
        Row(horizontalArrangement = Arrangement.spacedBy((-9).dp)) {
            keyed.forEach { (piece, key) ->
                androidx.compose.runtime.key(key) { PoppingPiece(piece) }
            }
        }
        if (lead > 0) {
            Spacer(Modifier.width(8.dp))
            Text("+$lead", style = ChessKTheme.typography.captionBold, color = colors.success)
        }
    }
}

@Composable
private fun PoppingPiece(piece: UiPiece) {
    val inspecting = androidx.compose.ui.platform.LocalInspectionMode.current
    val scale = remember { androidx.compose.animation.core.Animatable(if (inspecting) 1f else 0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!inspecting) scale.animateTo(
            1f,
            androidx.compose.animation.core.spring(
                androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                androidx.compose.animation.core.Spring.StiffnessMedium
            )
        )
    }
    androidx.compose.foundation.Image(
        painter = org.jetbrains.compose.resources.painterResource(piece.icon),
        contentDescription = "Captured " + piece.label,
        modifier = Modifier
            .size(22.dp)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value; alpha = scale.value.coerceIn(0f, 1f) }
    )
}
