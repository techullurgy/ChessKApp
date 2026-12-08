package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.models.Bishop
import com.techullurgy.chessk.common.models.King
import com.techullurgy.chessk.common.models.Knight
import com.techullurgy.chessk.common.models.Pawn
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.PieceShared
import com.techullurgy.chessk.common.models.Queen
import com.techullurgy.chessk.common.models.Rook

sealed class GamePiece(
    val pieceColor: PieceColorShared,
    private val pieceIndex: Int
) {
    protected abstract fun getAvailableMovesAt(board: List<GamePiece?>): List<Int>

    protected fun getVerticalMoves(index: Int, board: List<GamePiece?>): List<Int> {
        val indices = mutableListOf<Int>()
        val currentRow = index.row
        val currentColumn = index.column

        var tempRow = currentRow + 1
        while((tempRow in 0..7)) {
            if(board.canPlace(tempRow, currentColumn, pieceColor)) {
                indices.add(tempRow rowAndColumn currentColumn)
                if(!board.isEmptyCell(tempRow, currentColumn)) break
            } else {
                break
            }
            tempRow++
        }
        tempRow = currentRow - 1
        while((tempRow in 0..7)) {
            if(board.canPlace(tempRow, currentColumn, pieceColor)) {
                indices.add(tempRow rowAndColumn currentColumn)
                if(!board.isEmptyCell(tempRow, currentColumn)) break
            } else {
                break
            }
            tempRow--
        }
        return indices
    }

    protected fun getHorizontalMoves(index: Int, board: List<GamePiece?>): List<Int> {
        val indices = mutableListOf<Int>()
        val currentRow = index.row
        val currentColumn = index.column

        var tempColumn = currentColumn + 1
        while((tempColumn in 0..7)) {
            if(board.canPlace(currentRow, tempColumn, pieceColor)) {
                indices.add(currentRow rowAndColumn tempColumn)
                if(!board.isEmptyCell(currentRow, tempColumn)) break
            } else {
                break
            }
            tempColumn++
        }
        tempColumn = currentColumn - 1
        while((tempColumn in 0..7)) {
            if(board.canPlace(currentRow, tempColumn, pieceColor)) {
                indices.add(currentRow rowAndColumn tempColumn)
                if(!board.isEmptyCell(currentRow, tempColumn)) break
            } else {
                break
            }
            tempColumn--
        }
        return indices
    }

    protected fun getDiagonalMoves(index: Int, board: List<GamePiece?>): List<Int> {
        val indices = mutableListOf<Int>()

        val currentRow = index.row
        val currentColumn = index.column

        var tempRow = currentRow-1
        var tempColumn = currentColumn+1

        while(tempRow in 0..7 && tempColumn in 0..7) {
            if(board.canPlace(tempRow, tempColumn, pieceColor)) {
                indices.add(tempRow rowAndColumn tempColumn)
                if(!board.isEmptyCell(tempRow, tempColumn)) break
            } else {
                break
            }
            tempRow--
            tempColumn++
        }

        tempRow = currentRow+1
        tempColumn = currentColumn-1

        while(tempRow in 0..7 && tempColumn in 0..7) {
            if(board.canPlace(tempRow, tempColumn, pieceColor)) {
                indices.add(tempRow rowAndColumn tempColumn)
                if(!board.isEmptyCell(tempRow, tempColumn)) break
            } else {
                break
            }
            tempRow++
            tempColumn--
        }

        return indices
    }

    protected fun getAntiDiagonalMoves(index: Int, board: List<GamePiece?>): List<Int> {
        val indices = mutableListOf<Int>()

        val currentRow = index.row
        val currentColumn = index.column

        var tempRow = currentRow-1
        var tempColumn = currentColumn-1

        while(tempRow in 0..7 && tempColumn in 0..7) {
            if(board.canPlace(tempRow, tempColumn, pieceColor)) {
                indices.add(tempRow rowAndColumn tempColumn)
                if(!board.isEmptyCell(tempRow, tempColumn)) break
            } else {
                break
            }
            tempRow--
            tempColumn--
        }

        tempRow = currentRow+1
        tempColumn = currentColumn+1

        while(tempRow in 0..7 && tempColumn in 0..7) {
            if(board.canPlace(tempRow, tempColumn, pieceColor)) {
                indices.add(tempRow rowAndColumn tempColumn)
                if(!board.isEmptyCell(tempRow, tempColumn)) break
            } else {
                break
            }
            tempRow++
            tempColumn++
        }

        return indices
    }

    protected fun getLMoves(index: Int, board: List<GamePiece?>): List<Int> {
        val indices = mutableListOf<Int>()

        val currentRow = index.row
        val currentColumn = index.column

        var tempRow = currentRow-2
        var tempColumn = currentColumn-1
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        tempRow = currentRow-2
        tempColumn = currentColumn+1
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        tempRow = currentRow+2
        tempColumn = currentColumn-1
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        tempRow = currentRow+2
        tempColumn = currentColumn+1
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        tempRow = currentRow-1
        tempColumn = currentColumn-2
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        tempRow = currentRow-1
        tempColumn = currentColumn+2
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        tempRow = currentRow+1
        tempColumn = currentColumn-2
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        tempRow = currentRow+1
        tempColumn = currentColumn+2
        if(tempRow in 0..7 && tempColumn in 0..7 && board.canPlace(tempRow, tempColumn, pieceColor)) {
            indices.add(tempRow rowAndColumn tempColumn)
        }

        return indices
    }

    /** Cells this piece attacks, ignoring whether moving there would expose its own king. */
    fun attackedIndices(board: List<GamePiece?>): List<Int> = getAvailableMovesAt(board)

    fun getAvailableIndices(board: List<GamePiece?>): List<Int> {
        return getAvailableMovesAt(board).filter {
            val piece = this
            val newBoard = board.toMutableList().apply {
                this[pieceIndex] = null
                this[it] = changeIndex(piece, it)
            }
            !isKingInCheck(newBoard)
        }
    }

    private fun isKingInCheck(board: List<GamePiece?>): Boolean {
        val gameKingPosition =
            board.filterIsInstance<GameKing>().first { it.color == pieceColor }.index
        board.filterNotNull().filter { it.pieceColor != pieceColor }.forEach {
            if (it.getAvailableMovesAt(board).contains(gameKingPosition)) return true
        }
        return false
    }

    companion object {
        protected fun changeIndex(gamePiece: GamePiece?, index: Int): GamePiece? {
            return when (gamePiece) {
                is GameBishop -> gamePiece.copy(index = index)
                is GameKing -> gamePiece.copy(index = index)
                is GameKnight -> gamePiece.copy(index = index)
                is GamePawn -> gamePiece.copy(index = index)
                is GameQueen -> gamePiece.copy(index = index)
                is GameRook -> gamePiece.copy(index = index)
                else -> gamePiece
            }
        }
    }

    /** Conventional material value used for captured-piece ordering and the material lead. */
    val pointValue: Int
        get() = when (this) {
            is GamePawn -> 1
            is GameKnight, is GameBishop -> 3
            is GameRook -> 5
            is GameQueen -> 9
            is GameKing -> 0
        }

    fun toSharedPiece(): PieceShared = when (this) {
        is GameBishop -> Bishop(pieceColor)
        is GameKing -> King(pieceColor)
        is GameKnight -> Knight(pieceColor)
        is GamePawn -> Pawn(pieceColor)
        is GameQueen -> Queen(pieceColor)
        is GameRook -> Rook(pieceColor)
    }
}

data class GamePawn(
    val index: Int,
    val color: PieceColorShared,
    val isFirstMoveDone: Boolean = false,
) : GamePiece(color, index) {
    private val direction: Int
        get() = if (pieceColor == PieceColorShared.White) 1 else -1

    override fun getAvailableMovesAt(board: List<GamePiece?>): List<Int> {
        val result = mutableListOf<Int>()

        val currentRow = index.row
        val currentColumn = index.column

        val nextRow = currentRow + direction
        if (nextRow !in 0..7) return result

        listOf(currentColumn - 1, currentColumn + 1)
            .filter { it in 0..7 }
            // Diagonal steps are only possible onto an opposing piece.
            .filter { !board.isEmptyCell(nextRow, it) && board.canPlace(nextRow, it, pieceColor) }
            .forEach { result.add(nextRow rowAndColumn it) }

        if (board.isEmptyCell(nextRow, currentColumn)) {
            result.add(nextRow rowAndColumn currentColumn)

            val twoStepRow = currentRow + 2 * direction
            if (!isFirstMoveDone && twoStepRow in 0..7 && board.isEmptyCell(twoStepRow, currentColumn)) {
                result.add(twoStepRow rowAndColumn currentColumn)
            }
        }

        return result
    }
}

data class GameKing(
    val index: Int,
    val color: PieceColorShared,
) : GamePiece(color, index) {
    override fun getAvailableMovesAt(board: List<GamePiece?>): List<Int> {
        val result = mutableListOf<Int>()

        val currentRow = index.row
        val currentColumn = index.column

        for (row in currentRow-1..currentRow+1) {
            if(row in 0..7) {
                for(column in currentColumn-1..currentColumn+1) {
                    if(column in 0..7) {
                        val i = row rowAndColumn column
                        // Either no piece OR Opposite color
                        if(board.canPlace(row, column, pieceColor)) {
                            result.add(i)
                        }
                    }
                }
            }
        }

        return result
    }
}

data class GameQueen(
    val index: Int,
    val color: PieceColorShared,
) : GamePiece(color, index) {
    override fun getAvailableMovesAt(board: List<GamePiece?>): List<Int> {
        return getVerticalMoves(index, board) + getHorizontalMoves(index, board) + getDiagonalMoves(index, board) + getAntiDiagonalMoves(index, board)
    }
}

data class GameBishop(
    val index: Int,
    val color: PieceColorShared,
) : GamePiece(color, index) {
    override fun getAvailableMovesAt(board: List<GamePiece?>): List<Int> {
        return getDiagonalMoves(index, board) + getAntiDiagonalMoves(index, board)
    }
}

data class GameKnight(
    val index: Int,
    val color: PieceColorShared,
) : GamePiece(color, index) {
    override fun getAvailableMovesAt(board: List<GamePiece?>): List<Int> {
        return getLMoves(index, board)
    }
}

data class GameRook(
    val index: Int,
    val color: PieceColorShared,
) : GamePiece(color, index) {
    override fun getAvailableMovesAt(board: List<GamePiece?>): List<Int> {
        return getVerticalMoves(index, board) + getHorizontalMoves(index, board)
    }
}