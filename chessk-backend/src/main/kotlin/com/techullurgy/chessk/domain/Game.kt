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
    private val scope: CoroutineScope,
    startingBoard: Board? = null,
) {

    private val isGameStarted = MutableStateFlow(false)

    private val _boardState = MutableStateFlow<BoardState>(
        if (startingBoard != null) OngoingBoardState(roomId = roomId, board = startingBoard) else OngoingBoardState(roomId = roomId)
    )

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

    /** Plays the selected piece to [to]. Returns false (and changes nothing) if that isn't a legal move. */
    fun move(to: Int): Boolean {
        val current = _boardState.value
        val from = selectedIndexForMove
        if (from == NO_SELECTION || current !is OngoingBoardState) return false
        val piece = current.board.getOrNull(from) ?: return false
        if (piece.pieceColor != currentPlayerColor) return false
        if (to !in piece.getAvailableIndices(current.board)) return false

        val captured = current.board[to]
        val newCutPieces: CutPieces = if (captured != null) current.cutPieces + captured else current.cutPieces

        val promotionRow = if (piece.pieceColor == PieceColorShared.White) 7 else 0
        val newPiece: GamePiece = when (piece) {
            is GameBishop -> piece.copy(index = to)
            is GameKing -> piece.copy(index = to)
            is GameKnight -> piece.copy(index = to)
            // Pawns that reach the far rank are promoted to a queen.
            is GamePawn -> if (to.row == promotionRow) GameQueen(to, piece.color) else piece.copy(index = to, isFirstMoveDone = true)
            is GameQueen -> piece.copy(index = to)
            is GameRook -> piece.copy(index = to)
        }

        val newBoard = current.board.toMutableList().apply {
            this[from] = null
            this[to] = newPiece
        }

        val mover = currentPlayerColor
        val opponent = mover.opposite()
        val lastMove = MoveShared(from, to)
        val kingInCheckPosition = kingInCheckIndex(newBoard, opponent)
        val opponentHasMoves = hasLegalMove(newBoard, opponent)

        if (!opponentHasMoves || isInsufficientMaterial(newBoard)) {
            val checkmate = !opponentHasMoves && kingInCheckPosition != null
            _boardState.value = GameCompletedBoardState(
                roomId = current.roomId,
                completion = if (checkmate) GameCompletion.WON else GameCompletion.TIED,
                by = if (checkmate) mover else null,
                currentTurn = mover,
                board = newBoard,
                cutPieces = newCutPieces,
                kingInCheckIndex = kingInCheckPosition,
                lastMove = lastMove,
            )
            return true
        }

        changeTurnAndReset()

        _boardState.value = current.copy(
            board = newBoard,
            cutPieces = newCutPieces,
            kingInCheckIndex = kingInCheckPosition,
            currentTurn = currentPlayerColor,
            lastMove = lastMove,
        )
        return true
    }

    fun cellSelectedForMove(index: Int): List<Int> {
        val piece = _boardState.value.board.getOrNull(index)
        if (piece == null || piece.pieceColor != currentPlayerColor) {
            selectedIndexForMove = NO_SELECTION
            return emptyList()
        }
        selectedIndexForMove = index
        return piece.getAvailableIndices(_boardState.value.board)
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

    /** Index of [color]'s king if it is attacked on [board], else null. */
    private fun kingInCheckIndex(board: Board, color: PieceColorShared): Int? {
        val king = board.filterIsInstance<GameKing>().firstOrNull { it.color == color } ?: return null
        return king.index.takeIf {
            board.filterNotNull().any { piece -> piece.pieceColor != color && king.index in piece.attackedIndices(board) }
        }
    }

    private fun hasLegalMove(board: Board, color: PieceColorShared): Boolean =
        board.filterNotNull().filter { it.pieceColor == color }.any { it.getAvailableIndices(board).isNotEmpty() }

    /** King vs king, or king plus a single minor piece vs king: neither side can mate. */
    private fun isInsufficientMaterial(board: Board): Boolean {
        val others = board.filterNotNull().filter { it !is GameKing }
        return others.isEmpty() || (others.size == 1 && (others.single() is GameBishop || others.single() is GameKnight))
    }

    private fun changeTurnAndReset() {
        currentPlayerColor = currentPlayerColor.opposite()
        selectedIndexForMove = NO_SELECTION
    }
}

private fun PieceColorShared.opposite() = if (this == PieceColorShared.White) PieceColorShared.Black else PieceColorShared.White

private const val NO_SELECTION = -1