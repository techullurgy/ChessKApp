package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.events.server_to_client.GameCompletion
import com.techullurgy.chessk.common.models.MoveShared
import com.techullurgy.chessk.common.models.PieceColorShared

sealed interface BoardState {
    val roomId: String
    val board: Board
    val cutPieces: CutPieces
    val currentTurn: PieceColorShared
    val kingInCheckIndex: Int?
    val lastMove: MoveShared?
}

data class OngoingBoardState(
    override val roomId: String,
    override val board: Board = initialBoard(),
    override val cutPieces: CutPieces = emptyList(),
    override val currentTurn: PieceColorShared = PieceColorShared.White,
    override val kingInCheckIndex: Int? = null,
    override val lastMove: MoveShared? = null,
    val gameStarted: Boolean = false,
): BoardState

data class GameCompletedBoardState(
    override val roomId: String,
    override val board: Board,
    override val cutPieces: CutPieces,
    override val currentTurn: PieceColorShared,
    override val kingInCheckIndex: Int?,
    override val lastMove: MoveShared?,
    val completion: GameCompletion,
    val by: PieceColorShared?
): BoardState

private fun initialBoard(): Board = List(8 * 8) {
    when(it.row) {
        0 -> {
            when(it.column) {
                0, 7 -> GameRook(it, PieceColorShared.White)
                1, 6 -> GameKnight(it, PieceColorShared.White)
                2, 5 -> GameBishop(it, PieceColorShared.White)
                3 -> GameQueen(it, PieceColorShared.White)
                4 -> GameKing(it, PieceColorShared.White)
                else -> null
            }
        }
        1 -> {
            GamePawn(it, PieceColorShared.White)
        }
        6 -> {
            GamePawn(it, PieceColorShared.Black)
        }
        7 -> {
            when(it.column) {
                0, 7 -> GameRook(it, PieceColorShared.Black)
                1, 6 -> GameKnight(it, PieceColorShared.Black)
                2, 5 -> GameBishop(it, PieceColorShared.Black)
                3 -> GameQueen(it, PieceColorShared.Black)
                4 -> GameKing(it, PieceColorShared.Black)
                else -> null
            }
        }
        else -> null
    }
}

internal fun BoardState.encode() = when(this) {
    is GameCompletedBoardState -> GameCompletedEncodedBoardState(
        roomId = roomId,
        board = board.map { it?.toSharedPiece() },
        cutPieces = cutPieces.sortedByDescending { it.pointValue }.map { it.toSharedPiece() },
        whiteMaterialLead = cutPieces.whiteMaterialLead(),
        currentTurn = currentTurn,
        kingInCheckIndex = kingInCheckIndex,
        lastMove = lastMove,
        completion = completion,
        by = by
    )
    is OngoingBoardState -> OngoingEncodedBoardState(
        roomId = roomId,
        board = board.map { it?.toSharedPiece() },
        cutPieces = cutPieces.sortedByDescending { it.pointValue }.map { it.toSharedPiece() },
        whiteMaterialLead = cutPieces.whiteMaterialLead(),
        currentTurn = currentTurn,
        kingInCheckIndex = kingInCheckIndex,
        lastMove = lastMove,
        gameStarted = gameStarted
    )
}

/** Points white is ahead by: value of black pieces it has captured minus value of white pieces black has captured. */
internal fun CutPieces.whiteMaterialLead(): Int =
    sumOf { if (it.pieceColor == PieceColorShared.Black) it.pointValue else -it.pointValue }
