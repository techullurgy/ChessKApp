package com.techullurgy.chesskapp.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.techullurgy.chesskapp.components.AppBackground
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.core.theme.DarkChessKColors
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.auth_screen.LoginScreen
import com.techullurgy.chesskapp.screens.auth_screen.RegisterContent
import com.techullurgy.chesskapp.screens.auth_screen.RegisterUiState
import com.techullurgy.chesskapp.screens.game_screen.adaptive.DesktopGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.PhoneLandscapeGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.PhonePortraitGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.ProvideDeviceType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.TabletLandscapeGameScreen
import com.techullurgy.chesskapp.screens.game_screen.adaptive.TabletPortraitGameScreen
import com.techullurgy.chesskapp.screens.game_screen.models.GameState
import com.techullurgy.chesskapp.screens.game_screen.models.Initial
import com.techullurgy.chesskapp.screens.game_screen.models.UiBoard
import com.techullurgy.chesskapp.screens.game_screen.models.UiParticipant
import com.techullurgy.chesskapp.screens.game_screen.models.UiPiece
import com.techullurgy.chesskapp.screens.game_screen.models.UiPieceColor
import com.techullurgy.chesskapp.screens.game_screen.models.UiTurn
import com.techullurgy.chesskapp.screens.start_screen.StartScreen
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Previews for every screen at each device class. The theme and device class are provided
 * directly (no media queries, no ViewModels) so they render deterministically offscreen,
 * e.g. with `android preview render`.
 */
@Composable
private fun PreviewHost(device: DeviceConfigurationType, content: @Composable () -> Unit) {
    val theme = remember { ChessKTheme(colors = DarkChessKColors) }
    ProvideDeviceType(device) {
        CompositionLocalProvider(ChessKTheme.LocalChessKTheme provides theme) {
            AppBackground {
                Box(Modifier.fillMaxSize()) { content() }
            }
        }
    }
}

private fun sampleGame(
    turn: UiTurn = UiTurn.YourTurn(
        lastOpponentMove = 52 to 36,
        selectedIndex = 11,
        availableMoves = listOf(19, 27)
    ),
) = GameState.Data(
    you = UiParticipant("Irsath", UiPieceColor.White),
    other = UiParticipant("Riyas", UiPieceColor.Black),
    board = UiBoard.Initial.copy(
        cutPieces = listOf(
            UiPiece.Sepoy(UiPieceColor.Black), UiPiece.Sepoy(UiPieceColor.Black), UiPiece.Knight(UiPieceColor.Black),
            UiPiece.Sepoy(UiPieceColor.White), UiPiece.Bishop(UiPieceColor.White),
        )
    ),
    assignedColor = UiPieceColor.White,
    turn = turn,
    kingCheckIndices = emptyList(),
    yourTime = 10.minutes.inWholeMilliseconds,
    opponentTime = (0.minutes + 24.seconds).inWholeMilliseconds
)

// ---- Start ----

@Preview(name = "Start - phone portrait", widthDp = 393, heightDp = 852)
@Composable
internal fun StartPhonePortraitPreview() = PreviewHost(DeviceConfigurationType.PhonePortrait) { StartScreen() }

@Preview(name = "Start - desktop", widthDp = 1440, heightDp = 900)
@Composable
internal fun StartDesktopPreview() = PreviewHost(DeviceConfigurationType.Desktop) { StartScreen() }

// ---- Login ----

@Preview(name = "Login - phone portrait", widthDp = 393, heightDp = 852)
@Composable
internal fun LoginPhonePortraitPreview() = PreviewHost(DeviceConfigurationType.PhonePortrait) { LoginScreen() }

@Preview(name = "Login - desktop", widthDp = 1440, heightDp = 900)
@Composable
internal fun LoginDesktopPreview() = PreviewHost(DeviceConfigurationType.Desktop) { LoginScreen() }

// ---- Register ----

@Preview(name = "Register - phone portrait", widthDp = 393, heightDp = 852)
@Composable
internal fun RegisterPhonePortraitPreview() = PreviewHost(DeviceConfigurationType.PhonePortrait) {
    RegisterContent(RegisterUiState(), onAvatarChanged = {}, onRegistered = {}, onLoginClick = {})
}

@Preview(name = "Register - tablet portrait", widthDp = 768, heightDp = 1024)
@Composable
internal fun RegisterTabletPortraitPreview() = PreviewHost(DeviceConfigurationType.TabletPortrait) {
    RegisterContent(RegisterUiState(), onAvatarChanged = {}, onRegistered = {}, onLoginClick = {})
}

// ---- Game ----

@Preview(name = "Game - phone portrait", widthDp = 393, heightDp = 852)
@Composable
internal fun GamePhonePortraitPreview() = PreviewHost(DeviceConfigurationType.PhonePortrait) {
    PhonePortraitGameScreen(sampleGame())
}

@Preview(name = "Game - phone landscape", widthDp = 852, heightDp = 393)
@Composable
internal fun GamePhoneLandscapePreview() = PreviewHost(DeviceConfigurationType.PhoneLandscape) {
    PhoneLandscapeGameScreen(sampleGame())
}

@Preview(name = "Game - tablet portrait", widthDp = 768, heightDp = 1024)
@Composable
internal fun GameTabletPortraitPreview() = PreviewHost(DeviceConfigurationType.TabletPortrait) {
    TabletPortraitGameScreen(sampleGame())
}

@Preview(name = "Game - tablet landscape", widthDp = 1180, heightDp = 820)
@Composable
internal fun GameTabletLandscapePreview() = PreviewHost(DeviceConfigurationType.TabletLandscape) {
    TabletLandscapeGameScreen(sampleGame())
}

@Preview(name = "Game - desktop (opponent's turn)", widthDp = 1440, heightDp = 900)
@Composable
internal fun GameDesktopPreview() = PreviewHost(DeviceConfigurationType.Desktop) {
    DesktopGameScreen(sampleGame(turn = UiTurn.OpponentTurn))
}
