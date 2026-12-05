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
fun GameScreen() {
    val viewModel = viewModel { GameViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val deviceType = LocalDeviceType.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        AnimatedContent(
            targetState = state is GameState.Loading,
            transitionSpec = {
                (fadeIn(tween(450)) + scaleIn(tween(450), initialScale = 0.96f)) togetherWith fadeOut(tween(250))
            },
            label = "gameLoadSwitch"
        ) { loading ->
            if (loading) {
                ConnectingIndicator()
            } else {
                val data = state as? GameState.Data ?: return@AnimatedContent
                when (deviceType) {
                    DeviceConfigurationType.PhonePortrait -> PhonePortraitGameScreen(data)
                    DeviceConfigurationType.PhoneLandscape -> PhoneLandscapeGameScreen(data)
                    DeviceConfigurationType.TabletPortrait -> TabletPortraitGameScreen(data)
                    DeviceConfigurationType.TabletLandscape -> TabletLandscapeGameScreen(data)
                    DeviceConfigurationType.Desktop -> DesktopGameScreen(data)
                }
            }
        }
    }
}

@Composable
private fun ConnectingIndicator() {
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
            Spacer(Modifier.height(16.dp))
            Text("Setting up the board…", style = ChessKTheme.typography.bodySemiBold, color = colors.textSecondary)
        }
    }
}
