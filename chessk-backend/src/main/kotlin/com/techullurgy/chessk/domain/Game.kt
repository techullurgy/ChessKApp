package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.events.server_to_client.GameCompletion
import com.techullurgy.chessk.common.models.MoveShared
import com.techullurgy.chessk.common.models.PieceColorShared
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*

typealias Board = List<GamePiece?>
typealias CutPieces = List<GamePiece>

class Game(
    roomId: String,
    private val scope: CoroutineScope
) {

    private val isGameStarted = MutableStateFlow(false)

    private val _boardState = MutableStateFlow<BoardState>(OngoingBoardState(roomId = roomId))

    val boardState = combine(
        _boardState.map { it.encode() },
        isGameStarted
    ) { boardState, isGameStarted ->
        if(boardState is OngoingEncodedBoardState) {
            boardState.copy(gameStarted = isGameStarted)
        } else boardState
    }
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = _boardState.value.encode()
        )

    var currentPlayerColor: PieceColorShared = PieceColorShared.White
        private set

    private var selectedIndexForMove: Int = NO_SELECTION

    val canMakeMove: Boolean get() = selectedIndexForMove != NO_SELECTION

    val isStarted: Boolean get() = isGameStarted.value

    fun move(to: Int) {
        val newCutPieces: CutPieces = if(_boardState.value.board[to] != null) {
            _boardState.value.cutPieces.toMutableList().apply {
                add(_boardState.value.board[to]!!)
            }.toList()
        } else _boardState.value.cutPieces

        val newPiece = when(val currentPiece = _boardState.value.board[selectedIndexForMove]!!) {
            is GameBishop -> currentPiece.copy(index = to)
            is GameKing -> currentPiece.copy(index = to)
            is GameKnight -> currentPiece.copy(index = to)
            is GamePawn -> currentPiece.copy(index = to, isFirstMoveDone = true)
            is GameQueen -> currentPiece.copy(index = to)
            is GameRook -> currentPiece.copy(index = to)
        }

        val oppositeColor = currentPlayerColor.opposite()
        val kingInCheckPosition = checkForOppositeKingInCheck(oppositeColor)
        val lastMove = MoveShared(selectedIndexForMove, to)

        val newBoard = _boardState.value.board.toMutableList().apply {
            this[selectedIndexForMove] = null
            this[to] = newPiece
        }

        if (checkForOppositeKingCheckMate(oppositeColor)) {
            _boardState.value = GameCompletedBoardState(
                roomId = _boardState.value.roomId,
                completion = GameCompletion.WON,
                by = currentPlayerColor,
                currentTurn = currentPlayerColor,
                board = newBoard,
                cutPieces = newCutPieces,
                kingInCheckIndex = kingInCheckPosition,
                lastMove = lastMove,
            )
            return
        }

        changeTurnAndReset()

        _boardState.value = (_boardState.value as OngoingBoardState).copy(
            board = newBoard,
            cutPieces = newCutPieces,
            kingInCheckIndex = kingInCheckPosition,
            currentTurn = currentPlayerColor,
            lastMove = lastMove,
        )
    }

    fun cellSelectedForMove(index: Int): List<Int> {
        selectedIndexForMove = index
        return _boardState.value.board[selectedIndexForMove]!!.getAvailableIndices(_boardState.value.board)
    }

    fun resetSelection() {
        selectedIndexForMove = NO_SELECTION
    }

    fun start() {
        isGameStarted.value = true
    }

    fun timeoutBy(timeoutPlayerColor: PieceColorShared) {
        _boardState.value = GameCompletedBoardState(
            roomId = _boardState.value.roomId,
            board = _boardState.value.board,
            cutPieces = _boardState.value.cutPieces,
            currentTurn = _boardState.value.currentTurn,
            kingInCheckIndex = _boardState.value.kingInCheckIndex,
            lastMove = _boardState.value.lastMove,
            completion = GameCompletion.WON,
            by = timeoutPlayerColor.opposite()
        )
    }

    private fun checkForOppositeKingInCheck(oppositeColor: PieceColorShared): Int? {
        val oppositeGameKingPosition = _boardState.value.board.filterIsInstance<GameKing>()
            .first { it.color == oppositeColor }.index

        _boardState.value.board.filterNotNull().filter { it.pieceColor != oppositeColor }
            .forEach {
                if (it.getAvailableIndices(_boardState.value.board)
                        .contains(oppositeGameKingPosition)
                ) return oppositeGameKingPosition
            }

        return null
    }

    private fun checkForOppositeKingCheckMate(oppositeColor: PieceColorShared): Boolean {
        _boardState.value.board.filterNotNull().filter { it.pieceColor == oppositeColor }
            .forEach {
                if(it.getAvailableIndices(_boardState.value.board).isNotEmpty()) return false
            }

        return true
    }

    private fun changeTurnAndReset() {
        currentPlayerColor = currentPlayerColor.opposite()
        selectedIndexForMove = NO_SELECTION
    }
}

private fun PieceColorShared.opposite() = if (this == PieceColorShared.White) PieceColorShared.Black else PieceColorShared.White

private const val NO_SELECTION = -1