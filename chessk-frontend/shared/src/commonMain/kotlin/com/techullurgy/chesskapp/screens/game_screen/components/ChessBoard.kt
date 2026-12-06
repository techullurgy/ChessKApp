package com.techullurgy.chesskapp.screens.game_screen.components

import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.screens.game_screen.models.UiBoard
import com.techullurgy.chesskapp.screens.game_screen.models.UiTurn

internal const val BOARD_SIZE_COUNT = 8 // 8x8

@OptIn(ExperimentalGridApi::class)
@Composable
fun ChessBoard(
    board: UiBoard,
    turn: UiTurn,
    kingCheckIndices: List<Int>,
    modifier: Modifier = Modifier,
    /** The latest move as (from, to) board indices; the moved piece slides between them. */
    lastMove: Pair<Int, Int>? = null,
    onCellClick: ((index: Int) -> Unit)? = null,
) {
    val colors = ChessKTheme.colors
    val frameShape = RoundedCornerShape(18.dp)

    Grid(
        config = {
            repeat(BOARD_SIZE_COUNT) { row(1f / BOARD_SIZE_COUNT) }
            repeat(BOARD_SIZE_COUNT) { column(1f / BOARD_SIZE_COUNT) }
        },
        modifier = modifier
            .shadow(28.dp, frameShape, ambientColor = colors.accentAlt, spotColor = colors.accentAlt)
            .clip(frameShape)
            .border(2.dp, colors.boardBorderColor, frameShape)
    ) {
        (0 until BOARD_SIZE_COUNT * BOARD_SIZE_COUNT).forEach { index ->
            val row = index / BOARD_SIZE_COUNT
            val col = index % BOARD_SIZE_COUNT
            val isDark = (row + col) % 2 == 0

            BoardCell(
                cellColor = if (isDark) colors.boardBlackColor else colors.boardWhiteColor,
                piece = board.pieces[row][col],
                modifier = Modifier.testTag("cell-$index"),
                cellState = provideCellState(index, turn, kingCheckIndices),
                slideFrom = lastMove?.takeIf { it.second == index }?.let { (from, to) ->
                    (from % BOARD_SIZE_COUNT - to % BOARD_SIZE_COUNT) to (from / BOARD_SIZE_COUNT - to / BOARD_SIZE_COUNT)
                },
                onClick = onCellClick?.let { click -> { click(index) } }
            )
        }
    }
}

private fun provideCellState(
    index: Int,
    turn: UiTurn,
    kingCheckIndices: List<Int>,
): CellState {
    if (kingCheckIndices.contains(index)) return CellState.InCheck

    if (turn is UiTurn.YourTurn) {
        if (turn.selectedIndex == index) return CellState.Selected
        if (turn.availableMoves.contains(index)) return CellState.AvailableMove
        val last = turn.lastOpponentMove
        if (last != null && (last.first == index || last.second == index)) return CellState.LastMove
    }

    return CellState.Normal
}
