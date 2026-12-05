package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.events.server_to_client.GameCompletedUpdate
import com.techullurgy.chessk.common.events.server_to_client.GameCompletion
import com.techullurgy.chessk.common.events.server_to_client.OngoingGameUpdate
import com.techullurgy.chessk.common.models.MoveShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.PieceShared


sealed interface EncodedBoardState {
    val roomId: String
    val board: List<PieceShared?>
    val cutPieces: Set<PieceShared>?
    val currentTurn: PieceColorShared
    val kingInCheckIndex: Int?
    val lastMove: MoveShared?
}

data class OngoingEncodedBoardState(
    override val roomId: String,
    override val board: List<PieceShared?>,
    override val cutPieces: Set<PieceShared>?,
    override val currentTurn: PieceColorShared,
    override val kingInCheckIndex: Int?,
    override val lastMove: MoveShared?,
    val gameStarted: Boolean = false,
): EncodedBoardState

data class GameCompletedEncodedBoardState(
    override val roomId: String,
    override val board: List<PieceShared?>,
    override val cutPieces: Set<PieceShared>?,
    override val currentTurn: PieceColorShared,
    override val kingInCheckIndex: Int?,
    override val lastMove: MoveShared?,
    val completion: GameCompletion,
    val by: PieceColorShared?
): EncodedBoardState

fun EncodedBoardState.toGameUpdate() = when(this) {
    is GameCompletedEncodedBoardState -> GameCompletedUpdate(
        roomId = roomId,
        board = board,
        currentTurn = currentTurn,
        lastMove = lastMove,
        cutPieces = cutPieces,
        kingInCheckIndex = kingInCheckIndex,
        completion = completion,
        by = by
    )
    is OngoingEncodedBoardState -> OngoingGameUpdate(
        roomId = roomId,
        board = board,
        currentTurn = currentTurn,
        lastMove = lastMove,
        cutPieces = cutPieces,
        kingInCheckIndex = kingInCheckIndex,
        gameStarted = gameStarted
    )
}