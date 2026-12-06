package com.techullurgy.chesskapp.screens.game_screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.techullurgy.chesskapp.screens.game_screen.components.GameAction
import com.techullurgy.chesskapp.screens.game_screen.components.LocalGameAction
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.components.AppButton
import com.techullurgy.chesskapp.components.AppButtonStyle
import com.techullurgy.chesskapp.screens.game_screen.adaptive.LocalCellClick
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import chesskapp.shared.generated.resources.Res
import chesskapp.shared.generated.resources.ic_white_knight
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.DesktopGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.LocalDeviceType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.PhoneLandscapeGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.PhonePortraitGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.TabletLandscapeGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.TabletPortraitGameScreen
import com.techullurgy.chesskapp.screens.game_screen.models.GameState
import org.jetbrains.compose.resources.painterResource

@Composable
fun GameScreen(
    roomId: String,
    onExit: () -> Unit = {},
    viewModel: GameViewModel = viewModel(key = roomId) { GameViewModel(roomId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val deviceType = LocalDeviceType.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        AnimatedContent(
            targetState = state::class,
            transitionSpec = {
                (fadeIn(tween(450)) + scaleIn(tween(450), initialScale = 0.96f)) togetherWith fadeOut(tween(250))
            },
            label = "gameLoadSwitch"
        ) { _ ->
            when (val current = state) {
                GameState.Loading -> ConnectingIndicator()
                is GameState.Waiting -> WaitingForOpponent(current.roomCode, onExit)
                is GameState.Failed -> ConnectionProblem(current.message, onExit)
                is GameState.Data -> CompositionLocalProvider(
                    LocalCellClick provides viewModel::onCellClick,
                    LocalGameAction provides if (current.result == null) {
                        GameAction("Resign", confirm = true, onClick = viewModel::resign)
                    } else {
                        GameAction("Leave", confirm = false, onClick = onExit)
                    },
                ) {
                    when (deviceType) {
                        DeviceConfigurationType.PhonePortrait -> PhonePortraitGameScreen(current)
                        DeviceConfigurationType.PhoneLandscape -> PhoneLandscapeGameScreen(current)
                        DeviceConfigurationType.TabletPortrait -> TabletPortraitGameScreen(current)
                        DeviceConfigurationType.TabletLandscape -> TabletLandscapeGameScreen(current)
                        DeviceConfigurationType.Desktop -> DesktopGameScreen(current)
                    }
                }
            }
        }
    }
}

@Composable
private fun WaitingForOpponent(roomCode: String, onExit: () -> Unit) {
    val colors = ChessKTheme.colors
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            ConnectingIndicator(label = null)
            Spacer(Modifier.height(8.dp))
            Text("Share this room code", style = ChessKTheme.typography.bodySemiBold, color = colors.textSecondary)
            Spacer(Modifier.height(8.dp))
            Text(roomCode, style = ChessKTheme.typography.bodyBold, color = colors.accent, fontSize = 44.sp, letterSpacing = 8.sp)
            Spacer(Modifier.height(8.dp))
            Text("The game starts as soon as your opponent joins.", style = ChessKTheme.typography.caption, color = colors.textSecondary)
            Spacer(Modifier.height(24.dp))
            AppButton(label = "Leave room", onClick = onExit, style = AppButtonStyle.Secondary)
        }
    }
}

@Composable
private fun ConnectionProblem(message: String, onExit: () -> Unit) {
    val colors = ChessKTheme.colors
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Text(message, style = ChessKTheme.typography.bodySemiBold, color = colors.danger)
            Spacer(Modifier.height(20.dp))
            AppButton(label = "Back to start", onClick = onExit)
        }
    }
}

@Composable
private fun ConnectingIndicator(label: String? = "Setting up the board…") {
    val colors = ChessKTheme.colors
    val t by rememberInfiniteTransition(label = "connecting").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "connectingT"
    )
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(Res.drawable.ic_white_knight),
                contentDescription = null,
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer { translationY = t * 14.dp.toPx(); rotationZ = t * 8f }
            )
            if (label != null) {
                Spacer(Modifier.height(16.dp))
                Text(label, style = ChessKTheme.typography.bodySemiBold, color = colors.textSecondary)
            }
        }
    }
}
