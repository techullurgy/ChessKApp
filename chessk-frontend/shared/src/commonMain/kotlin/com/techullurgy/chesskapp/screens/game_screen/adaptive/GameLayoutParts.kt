package com.techullurgy.chesskapp.screens.game_screen.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.utils.SquareModifier
import com.techullurgy.chesskapp.screens.game_screen.components.CapturedPieces
import com.techullurgy.chesskapp.screens.game_screen.components.ChessBoard
import com.techullurgy.chesskapp.screens.game_screen.components.GameTopBar
import com.techullurgy.chesskapp.screens.game_screen.components.PlayerCard
import com.techullurgy.chesskapp.screens.game_screen.components.TurnBanner
import com.techullurgy.chesskapp.screens.game_screen.models.GameState

/** Supplied by the game screen so every adaptive layout can forward taps without threading a parameter through each. */
internal val LocalCellClick = staticCompositionLocalOf<((index: Int) -> Unit)?> { null }

@Composable
internal fun GameBoard(state: GameState.Data, modifier: Modifier = Modifier) {
    ChessBoard(
        board = state.board,
        turn = state.turn,
        kingCheckIndices = state.kingCheckIndices,
        lastMove = state.lastMove,
        onCellClick = LocalCellClick.current,
        modifier = modifier.then(SquareModifier())
    )
}

@Composable
internal fun OpponentCard(state: GameState.Data, avatarSize: Dp = 56.dp, modifier: Modifier = Modifier) {
    PlayerCard(
        participant = state.other,
        timeMillis = state.opponentTime,
        isActive = !state.isYourTurn,
        isYou = false,
        avatarSize = avatarSize,
        modifier = modifier
    )
}

@Composable
internal fun YourCard(state: GameState.Data, avatarSize: Dp = 56.dp, modifier: Modifier = Modifier) {
    PlayerCard(
        participant = state.you,
        timeMillis = state.yourTime,
        isActive = state.isYourTurn,
        isYou = true,
        avatarSize = avatarSize,
        modifier = modifier
    )
}

/** Vertical info rail used by landscape / large layouts: opponent on top, you at the bottom. */
@Composable
internal fun GameSidePanel(
    state: GameState.Data,
    modifier: Modifier = Modifier,
    showCaptured: Boolean = true,
    compact: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp)) {
            GameTopBar(compact = compact)
            OpponentCard(state, avatarSize = if (compact) 44.dp else 56.dp)
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TurnBanner(state)
            if (showCaptured) CapturedPieces(state.board.cutPieces)
        }

        Column {
            YourCard(state, avatarSize = if (compact) 44.dp else 56.dp)
            Spacer(Modifier.height(4.dp))
        }
    }
}
