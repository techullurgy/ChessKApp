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

    /** Squares a piece has left or been captured on; used to know whether a king/rook may still castle. */
    private val touchedSquares = mutableSetOf<Int>()

    val canMakeMove: Boolean get() = selectedIndexForMove != NO_SELECTION

    /** The currently selected cell, if any. */
    val selectedIndex: Int? get() = selectedIndexForMove.takeIf { it != NO_SELECTION }

    /** Colour of the piece on [index], or null for an empty/invalid cell. */
    fun colorAt(index: Int): PieceColorShared? = _boardState.value.board.getOrNull(index)?.pieceColor

    /** Legal destinations for the piece on [index] right now (includes castling and en passant). */
    fun legalMovesFrom(index: Int): List<Int> = legalMoves(_boardState.value.board, index, _boardState.value.lastMove)

    val isStarted: Boolean get() = isGameStarted.value

    val isOver: Boolean get() = _boardState.value !is OngoingBoardState

    /** Plays the selected piece to [to]. Returns false (and changes nothing) if that isn't a legal move. */
    fun move(to: Int): Boolean {
        val current = _boardState.value
        val from = selectedIndexForMove
        if (from == NO_SELECTION || current !is OngoingBoardState) return false
        val piece = current.board.getOrNull(from) ?: return false
        if (piece.pieceColor != currentPlayerColor) return false
        if (to !in legalMoves(current.board, from, current.lastMove)) return false

        val enPassantVictim = if (piece is GamePawn && to.column != from.column && current.board[to] == null) {
            from.row rowAndColumn to.column
        } else null
        val captured = current.board[to] ?: enPassantVictim?.let { current.board[it] }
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
            enPassantVictim?.let { this[it] = null }
            if (piece is GameKing && kotlin.math.abs(to - from) == 2) {
                // Castling: bring the rook across the king.
                val kingside = to > from
                val rookFrom = if (kingside) from + 3 else from - 4
                val rookTo = if (kingside) from + 1 else from - 1
                (this[rookFrom] as? GameRook)?.let { this[rookTo] = it.copy(index = rookTo); this[rookFrom] = null }
            }
        }
        touchedSquares += from
        touchedSquares += to

        val mover = currentPlayerColor
        val opponent = mover.opposite()
        val lastMove = MoveShared(from, to)
        val kingInCheckPosition = kingInCheckIndex(newBoard, opponent)
        val opponentHasMoves = hasLegalMove(newBoard, opponent, lastMove)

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
        return legalMoves(_boardState.value.board, index, _boardState.value.lastMove)
    }

    fun resetSelection() {
        selectedIndexForMove = NO_SELECTION
    }

    fun start() {
        isGameStarted.value = true
    }

    fun resign(color: PieceColorShared) {
        val current = _boardState.value
        if (current !is OngoingBoardState) return
        _boardState.value = GameCompletedBoardState(
            roomId = current.roomId,
            board = current.board,
            cutPieces = current.cutPieces,
            currentTurn = current.currentTurn,
            kingInCheckIndex = current.kingInCheckIndex,
            lastMove = current.lastMove,
            completion = GameCompletion.WON,
            by = color.opposite()
        )
    }

    fun timeoutBy(timeoutPlayerColor: PieceColorShared) {
        if (isOver) return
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

    /** Regular legal moves plus castling and en passant, which depend on game history. */
    private fun legalMoves(board: Board, index: Int, lastMove: MoveShared?): List<Int> {
        val piece = board.getOrNull(index) ?: return emptyList()
        val moves = piece.getAvailableIndices(board).toMutableList()
        when (piece) {
            is GameKing -> moves += castlingMoves(board, piece)
            is GamePawn -> enPassantMove(board, piece, lastMove)?.let { moves += it }
            else -> {}
        }
        return moves
    }

    private fun castlingMoves(board: Board, king: GameKing): List<Int> {
        val home = if (king.color == PieceColorShared.White) 4 else 60
        if (king.index != home || home in touchedSquares) return emptyList()
        if (kingInCheckIndex(board, king.color) != null) return emptyList()

        fun canCastle(rookIndex: Int, between: List<Int>, kingPath: List<Int>): Boolean {
            val rook = board[rookIndex] as? GameRook ?: return false
            if (rook.color != king.color || rookIndex in touchedSquares) return false
            if (between.any { board[it] != null }) return false
            return kingPath.none { step ->
                val moved = board.toMutableList().apply { this[home] = null; this[step] = king.copy(index = step) }
                kingInCheckIndex(moved, king.color) != null
            }
        }

        return buildList {
            if (canCastle(home + 3, listOf(home + 1, home + 2), listOf(home + 1, home + 2))) add(home + 2)
            if (canCastle(home - 4, listOf(home - 1, home - 2, home - 3), listOf(home - 1, home - 2))) add(home - 2)
        }
    }

    private fun enPassantMove(board: Board, pawn: GamePawn, lastMove: MoveShared?): Int? {
        lastMove ?: return null
        val enemy = board.getOrNull(lastMove.to) as? GamePawn ?: return null
        if (enemy.color == pawn.color || kotlin.math.abs(lastMove.to.row - lastMove.from.row) != 2) return null
        if (lastMove.to.row != pawn.index.row || kotlin.math.abs(lastMove.to.column - pawn.index.column) != 1) return null

        val direction = if (pawn.color == PieceColorShared.White) 1 else -1
        val target = (pawn.index.row + direction) rowAndColumn lastMove.to.column
        if (board[target] != null) return null

        // The capture must not leave our own king attacked.
        val after = board.toMutableList().apply {
            this[pawn.index] = null
            this[lastMove.to] = null
            this[target] = pawn.copy(index = target)
        }
        return target.takeIf { kingInCheckIndex(after, pawn.color) == null }
    }

    private fun GamePiece.indexOnBoard(board: Board): Int = board.indexOfFirst { it === this }

    /** Index of [color]'s king if it is attacked on [board], else null. */
    private fun kingInCheckIndex(board: Board, color: PieceColorShared): Int? {
        val king = board.filterIsInstance<GameKing>().firstOrNull { it.color == color } ?: return null
        return king.index.takeIf {
            board.filterNotNull().any { piece -> piece.pieceColor != color && king.index in piece.attackedIndices(board) }
        }
    }

    private fun hasLegalMove(board: Board, color: PieceColorShared, lastMove: MoveShared?): Boolean =
        board.filterNotNull().filter { it.pieceColor == color }.any { legalMoves(board, it.indexOnBoard(board), lastMove).isNotEmpty() }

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