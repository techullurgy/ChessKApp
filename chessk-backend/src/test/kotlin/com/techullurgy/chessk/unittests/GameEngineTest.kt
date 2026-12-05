package com.techullurgy.chessk.unittests

import com.techullurgy.chessk.common.events.server_to_client.GameCompletion
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.domain.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameEngineTest {
    private val job = Job()
    private val scope = CoroutineScope(job + Dispatchers.Unconfined)

    @AfterEach
    fun tearDown() = job.cancel()

    /** The board state flow only updates while subscribed (as it is in a real room), so subscribe. */
    private fun newGame(startingBoard: Board? = null): Game =
        Game("r", scope, startingBoard).also { game -> scope.launch { game.boardState.collect { } } }

    private fun sq(file: Char, rank: Int) = (rank - 1) * 8 + (file - 'a')

    private fun Game.play(from: Int, to: Int): Boolean {
        cellSelectedForMove(from)
        return move(to)
    }

    private fun board(vararg pieces: GamePiece): Board =
        MutableList<GamePiece?>(64) { null }.apply { pieces.forEach { this[it.indexOf()] = it } }

    private fun GamePiece.indexOf(): Int = when (this) {
        is GameKing -> index; is GameQueen -> index; is GameRook -> index
        is GameBishop -> index; is GameKnight -> index; is GamePawn -> index
    }

    private fun Game.state() = boardState.value

    @Test
    fun foolsMateIsCheckmateForBlack() {
        val game = newGame()
        assertTrue(game.play(sq('f', 2), sq('f', 3)))
        assertTrue(game.play(sq('e', 7), sq('e', 5)))
        assertTrue(game.play(sq('g', 2), sq('g', 4)))
        assertTrue(game.play(sq('d', 8), sq('h', 4)))

        val state = game.state()
        assertIs<GameCompletedEncodedBoardState>(state)
        assertEquals(GameCompletion.WON, state.completion)
        assertEquals(PieceColorShared.Black, state.by)
        assertEquals(sq('e', 1), state.kingInCheckIndex)
    }

    @Test
    fun checkIsReportedOnTheBoardAfterTheMove() {
        val game = newGame()
        game.play(sq('e', 2), sq('e', 4))
        game.play(sq('f', 7), sq('f', 6))
        game.play(sq('d', 1), sq('h', 5)) // Qh5+ along h5-e8
        val state = game.state()
        assertIs<OngoingEncodedBoardState>(state)
        assertEquals(sq('e', 8), state.kingInCheckIndex)
        assertEquals(PieceColorShared.Black, state.currentTurn)
    }

    @Test
    fun stalemateIsADrawNotAWin() {
        val game = newGame(
            board(
                GameKing(sq('b', 6), PieceColorShared.White),
                GameQueen(sq('d', 7), PieceColorShared.White),
                GameKing(sq('a', 8), PieceColorShared.Black),
            )
        )
        assertTrue(game.play(sq('d', 7), sq('c', 7)))
        val state = game.state()
        assertIs<GameCompletedEncodedBoardState>(state)
        assertEquals(GameCompletion.TIED, state.completion)
        assertNull(state.by)
    }

    @Test
    fun kingVersusKingIsADraw() {
        val game = newGame(
            board(
                GameKing(sq('e', 1), PieceColorShared.White),
                GameRook(sq('e', 2), PieceColorShared.Black), // undefended, adjacent to the white king
                GameKing(sq('e', 8), PieceColorShared.Black),
            )
        )
        // Capturing the rook leaves only the two kings, which can never mate.
        assertTrue(game.play(sq('e', 1), sq('e', 2)))
        val state = game.state()
        assertIs<GameCompletedEncodedBoardState>(state)
        assertEquals(GameCompletion.TIED, state.completion)
    }

    @Test
    fun pawnPromotesToQueen() {
        val game = newGame(
            board(
                GameKing(sq('e', 1), PieceColorShared.White),
                GamePawn(sq('a', 7), PieceColorShared.White, isFirstMoveDone = true),
                GameKing(sq('h', 8), PieceColorShared.Black),
            )
        )
        assertTrue(game.play(sq('a', 7), sq('a', 8)))
        val promoted = game.state().board[sq('a', 8)]
        assertEquals(com.techullurgy.chessk.common.models.Queen(PieceColorShared.White), promoted)
    }

    @Test
    fun illegalMovesAreRejectedAndChangeNothing() {
        val game = newGame()
        game.cellSelectedForMove(sq('e', 2))
        assertFalse(game.move(sq('e', 5)), "pawn cannot advance three squares")
        assertEquals(PieceColorShared.White, game.currentPlayerColor)
        assertFalse(game.play(sq('e', 7), sq('e', 5)), "black cannot move on white's turn")
        assertTrue(game.cellSelectedForMove(sq('e', 4)).isEmpty(), "empty cell has no moves")
    }

    @Test
    fun pawnCannotJumpOverOrCaptureStraightAhead() {
        val game = newGame(
            board(
                GameKing(sq('e', 1), PieceColorShared.White),
                GamePawn(sq('d', 2), PieceColorShared.White),
                GameKnight(sq('d', 3), PieceColorShared.Black),
                GameKing(sq('e', 8), PieceColorShared.Black),
            )
        )
        assertTrue(game.cellSelectedForMove(sq('d', 2)).isEmpty())
    }

    @Test
    fun pinnedPieceCannotExposeItsKing() {
        val game = newGame(
            board(
                GameKing(sq('e', 1), PieceColorShared.White),
                GameKnight(sq('e', 2), PieceColorShared.White),
                GameRook(sq('e', 8), PieceColorShared.Black),
                GameKing(sq('a', 8), PieceColorShared.Black),
            )
        )
        assertTrue(game.cellSelectedForMove(sq('e', 2)).isEmpty())
    }
}
