package com.techullurgy.chesskapp.screens.game_screen.models

import com.techullurgy.chesskapp.screens.game_screen.components.BOARD_SIZE_COUNT

sealed interface GameState {
    data object Loading: GameState

    /** Seated and connected, waiting for the opponent to join with [roomCode]. */
    data class Waiting(val roomCode: String): GameState

    data class Failed(val message: String): GameState

    data class Data(
        val you: UiParticipant,
        val other: UiParticipant,
        val board: UiBoard,
        val assignedColor: UiPieceColor,
        val turn: UiTurn,
        val kingCheckIndices: List<Int>,
        val yourTime: Long,
        val opponentTime: Long,
        /** Set once the game is over, e.g. "You won on time". */
        val result: String? = null,
        /** The latest move as (from, to) board indices, if any. */
        val lastMove: Pair<Int, Int>? = null,
        /** Your material lead in points as computed by the server (negative when behind). */
        val materialLead: Int = 0,
    ): GameState {
        val isYourTurn = turn is UiTurn.YourTurn

        /** Opposing pieces you have taken, in the order the server sent them (most valuable first). */
        val capturedByYou: List<UiPiece> = board.cutPieces.filter { it.color != assignedColor }

        /** Your pieces the opponent has taken, in the server's order. */
        val capturedByOpponent: List<UiPiece> = board.cutPieces.filter { it.color == assignedColor }

        val isMovedByYou = if(isYourTurn) {
            (turn as UiTurn.YourTurn).movedIndex != null
        } else false

        init {
            check(
                kingCheckIndices.all { board.pieces[it/BOARD_SIZE_COUNT][it%BOARD_SIZE_COUNT] is UiPiece.King }
            ) {
                "King Check Indices Failed (IllegalState)"
            }
        }
    }
}