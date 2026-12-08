package com.techullurgy.chesskapp.screens.start_screen

import androidx.compose.ui.platform.testTag
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.components.AppButton
import com.techullurgy.chesskapp.components.AppButtonStyle
import com.techullurgy.chesskapp.components.AppTextField
import com.techullurgy.chesskapp.components.BrandMark
import com.techullurgy.chesskapp.components.GlassCard
import com.techullurgy.chesskapp.components.PieceCluster
import com.techullurgy.chesskapp.components.Staggered
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.LocalDeviceType

private val timeControls = listOf(3, 5, 10, 15)

@Composable
fun StartScreen(
    onCreateRoom: (minutes: Int) -> Unit = {},
    onJoinRoom: (code: String) -> Unit = {},
    onLoginClick: () -> Unit = {},
    userName: String? = null,
    onLogout: () -> Unit = {},
    isBusy: Boolean = false,
    error: String? = null,
) {
    val deviceType = LocalDeviceType.current
    val wide = deviceType == DeviceConfigurationType.PhoneLandscape ||
            deviceType == DeviceConfigurationType.TabletLandscape ||
            deviceType == DeviceConfigurationType.Desktop

    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val viewportHeight = maxHeight

        PieceCluster()

        if (wide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = 48.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Hero(centered = false, modifier = Modifier.weight(1f))
                PlayPanel(
                    onCreateRoom, onJoinRoom, onLoginClick, userName, onLogout, isBusy, error,
                    modifier = Modifier.weight(1f).widthIn(max = 480.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Hero(centered = true)
                Spacer(Modifier.height(32.dp))
                PlayPanel(
                    onCreateRoom, onJoinRoom, onLoginClick, userName, onLogout, isBusy, error,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
                )
            }
        }
    }
}

@Composable
private fun Hero(centered: Boolean, modifier: Modifier = Modifier) {
    val colors = ChessKTheme.colors
    val typography = ChessKTheme.typography
    val align = if (centered) Alignment.CenterHorizontally else Alignment.Start

    Column(modifier = modifier, horizontalAlignment = align) {
        Staggered(0) { BrandMark(iconSize = 48.dp, textSizeSp = 28) }

        Spacer(Modifier.height(28.dp))

        Staggered(1) {
            Text(
                text = "Checkmate,\nin real time.",
                style = typography.outway.copy(
                    brush = Brush.linearGradient(listOf(colors.textPrimary, colors.accent)),
                    lineHeight = 52.sp,
                    textAlign = if (centered) androidx.compose.ui.text.style.TextAlign.Center
                    else androidx.compose.ui.text.style.TextAlign.Start
                ),
                fontSize = 44.sp,
            )
        }

        Spacer(Modifier.height(16.dp))

        Staggered(2) {
            Text(
                text = "Spin up a private room, share the code, and play live — on any screen.",
                style = typography.body,
                color = colors.textSecondary,
                lineHeight = 26.sp,
                modifier = Modifier.widthIn(max = 460.dp),
                textAlign = if (centered) androidx.compose.ui.text.style.TextAlign.Center
                else androidx.compose.ui.text.style.TextAlign.Start,
            )
        }

        Spacer(Modifier.height(20.dp))

        Staggered(3) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("Live sync")
                Pill("Private rooms")
                Pill("Any screen")
            }
        }
    }
}

@Composable
private fun Pill(text: String) {
    val colors = ChessKTheme.colors
    val shape = RoundedCornerShape(50)
    Text(
        text = text,
        style = ChessKTheme.typography.captionSemiBold,
        color = colors.textPrimary,
        modifier = Modifier
            .background(colors.surface, shape)
            .border(1.dp, colors.surfaceStroke, shape)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    )
}

@Composable
private fun PlayPanel(
    onCreateRoom: (Int) -> Unit,
    onJoinRoom: (String) -> Unit,
    onLoginClick: () -> Unit,
    userName: String?,
    onLogout: () -> Unit,
    isBusy: Boolean,
    error: String?,
    modifier: Modifier = Modifier,
) {
    val colors = ChessKTheme.colors
    var tab by remember { mutableIntStateOf(0) }
    var minutes by remember { mutableIntStateOf(10) }
    val codeState = rememberTextFieldState()

    Staggered(index = 4, modifier = modifier) {
        GlassCard(modifier = Modifier.fillMaxWidth(), glow = colors.accentAlt) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Segmented(
                    options = listOf("Create room", "Join room"),
                    selected = tab,
                    onSelect = { tab = it },
                    modifier = Modifier.fillMaxWidth()
                )

                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { dir * it / 8 }) togetherWith
                                (fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { -dir * it / 8 }) using
                                SizeTransform(clip = false)
                    },
                    label = "playTab"
                ) { current ->
                    if (current == 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                "Time control",
                                style = ChessKTheme.typography.captionSemiBold,
                                color = colors.textSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                timeControls.forEach { m ->
                                    TimeChip(
                                        label = "$m min",
                                        selected = m == minutes,
                                        onClick = { minutes = m },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            AppButton(
                                label = if (isBusy) "Creating…" else "Create room",
                                onClick = { onCreateRoom(minutes) },
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            AppTextField(
                                state = codeState,
                                placeholderText = "Room code",
                                modifier = Modifier.testTag("room-code"),
                            )
                            AppButton(
                                label = if (isBusy) "Joining…" else "Join room",
                                onClick = { onJoinRoom(codeState.text.toString().trim()) },
                                enabled = codeState.text.isNotBlank() && !isBusy,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = error != null) {
                    Text(
                        error.orEmpty(),
                        style = ChessKTheme.typography.caption,
                        color = colors.danger,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (userName != null) "Playing as $userName · " else "Already a player? ",
                        style = ChessKTheme.typography.caption,
                        color = colors.textSecondary
                    )
                    Text(
                        if (userName != null) "Log out" else "Log in",
                        style = ChessKTheme.typography.captionBold,
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = if (userName != null) onLogout else onLoginClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ChessKTheme.colors
    val shape = RoundedCornerShape(50)

    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .background(colors.surface, shape)
            .border(1.dp, colors.surfaceStroke, shape)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / options.size
        val offset by animateDpAsState(
            targetValue = segmentWidth * selected,
            animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow),
            label = "segmentOffset"
        )

        Box(
            Modifier
                .offset(x = offset)
                .width(segmentWidth)
                .height(44.dp)
                .background(colors.accent, shape)
        )

        Row {
            options.forEachIndexed { index, label ->
                val textColor by animateColorAsState(
                    if (index == selected) colors.textOnAccent else colors.textSecondary,
                    tween(250),
                    label = "segmentText"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(shape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = ChessKTheme.typography.bodyBold, color = textColor, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun TimeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ChessKTheme.colors
    val shape = RoundedCornerShape(16.dp)
    val scale by animateFloatAsState(
        if (selected) 1.06f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "chipScale"
    )
    val bg by animateColorAsState(if (selected) colors.accentAlt else colors.surface, tween(250), label = "chipBg")
    val stroke by animateColorAsState(if (selected) colors.accent else colors.surfaceStroke, tween(250), label = "chipStroke")

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(bg, shape)
            .border(BorderStroke(if (selected) 2.dp else 1.dp, stroke), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = ChessKTheme.typography.bodyBold,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) androidx.compose.ui.graphics.Color.White else colors.textPrimary,
            maxLines = 1
        )
    }
}
