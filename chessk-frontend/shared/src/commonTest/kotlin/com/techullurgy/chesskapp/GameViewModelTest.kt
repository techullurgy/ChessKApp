package com.techullurgy.chesskapp

import com.techullurgy.chessk.common.events.client_to_server.CellTap
import com.techullurgy.chessk.common.events.client_to_server.EnterRoomHandshake
import com.techullurgy.chessk.common.events.client_to_server.Resign
import com.techullurgy.chessk.common.events.server_to_client.*
import com.techullurgy.chessk.common.models.*
import com.techullurgy.chesskapp.core.data.remote.GameConnection
import com.techullurgy.chesskapp.screens.game_screen.GameViewModel
import com.techullurgy.chesskapp.screens.game_screen.models.*
import com.techullurgy.chesskapp.support.*
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.*

/**
 * The view model is a mirror of the room: every behaviour here is "the server said X, so the UI state is Y", or
 * "the player tapped Z, so the client forwarded exactly this to the server".
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun vm(server: FakeGameServer, token: String? = "tok", connected: MutableList<String> = mutableListOf()) =
        GameViewModel(
            roomId = "ROOM01",
            tokenProvider = { token },
            connect = { connected += it; server.connection },
        )

    private val GameViewModel.data get() = state.value as GameState.Data

    // ---- connecting ----

    @Test
    fun withoutALoginItFailsInsteadOfConnecting() = runTest {
        val server = FakeGameServer()
        val connected = mutableListOf<String>()
        val vm = vm(server, token = null, connected = connected)
        assertEquals(GameState.Failed("Please log in again."), vm.state.value)
        assertTrue(connected.isEmpty())
    }

    @Test
    fun itConnectsWithTheTokenAndEntersTheRoom() = runTest {
        val server = FakeGameServer()
        val connected = mutableListOf<String>()
        val vm = vm(server, connected = connected)
        assertEquals(listOf("tok"), connected)
        assertEquals(listOf<Any>(EnterRoomHandshake("ROOM01")), server.sent)
        assertEquals(GameState.Loading, vm.state.value)
    }

    @Test
    fun aLoneFirstPlayerIsWaitingWithTheRoomCode() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White, users = listOf(MemberShared(alice, White))), ongoing())
        assertEquals(GameState.Waiting("ROOM01"), vm.state.value)
    }

    @Test
    fun theGameAppearsOnceBothPlayersAreSeated() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White, users = listOf(MemberShared(alice, White))), ongoing())
        assertIs<GameState.Waiting>(vm.state.value)

        server.emit(gameStarted(White), ongoing())
        val data = vm.data
        assertEquals("Alice", data.you.name)
        assertEquals("Bob", data.other.name)
        assertEquals(UiPieceColor.White, data.assignedColor)
    }

    @Test
    fun aClosedConnectionIsReported() = runTest {
        val closed: GameConnection = mock {
            every { events() } returns emptyFlow()
            everySuspend { send(any()) } returns true
        }
        val vm = GameViewModel("ROOM01", { "tok" }, { closed })
        assertEquals(GameState.Failed("The connection to the server was closed."), vm.state.value)
    }

    @Test
    fun aBrokenConnectionIsReported() = runTest {
        val broken: GameConnection = mock {
            every { events() } returns flow { throw IllegalStateException("boom") }
            everySuspend { send(any()) } returns true
        }
        val vm = GameViewModel("ROOM01", { "tok" }, { broken })
        assertEquals(GameState.Failed("Couldn't connect to the game server."), vm.state.value)
    }

    // ---- the board ----

    @Test
    fun whiteSeesTheirOwnPiecesAtTheBottom() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White), ongoing())
        val pieces = vm.data.board.pieces
        assertEquals(UiPiece.King(UiPieceColor.White), pieces[7][4], "white king e1 is drawn on the bottom row")
        assertEquals(UiPiece.King(UiPieceColor.Black), pieces[0][4])
        assertEquals(UiPiece.Sepoy(UiPieceColor.White), pieces[6][0])
    }

    @Test
    fun blackSeesTheirOwnPiecesAtTheBottomToo() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(Black), ongoing())
        val pieces = vm.data.board.pieces
        assertEquals(UiPiece.King(UiPieceColor.Black), pieces[7][4], "black's back rank is drawn at the bottom")
        assertEquals(UiPiece.King(UiPieceColor.White), pieces[0][4])
    }

    @Test
    fun theBoardTracksEveryServerUpdate() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        val moved = startingBoard().toMutableList().also { it[sq("e4")] = it[sq("e2")]; it[sq("e2")] = null }
        server.emit(gameStarted(White), ongoing())
        assertNull(vm.data.board.pieces[4][4])

        server.emit(ongoing(moved, turn = Black, lastMove = MoveShared(sq("e2"), sq("e4"))))
        assertEquals(UiPiece.Sepoy(UiPieceColor.White), vm.data.board.pieces[4][4], "e4 is drawn on row 4 for white")
        assertNull(vm.data.board.pieces[6][4])
    }

    // ---- turns, selection, last move ----

    @Test
    fun itIsMyTurnExactlyWhenTheServerSaysSo() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White), ongoing(turn = White))
        assertIs<UiTurn.YourTurn>(vm.data.turn)
        server.emit(ongoing(turn = Black))
        assertEquals(UiTurn.OpponentTurn, vm.data.turn)

        val blackServer = FakeGameServer()
        val blackVm = vm(blackServer)
        blackServer.emit(gameStarted(Black), ongoing(turn = White))
        assertEquals(UiTurn.OpponentTurn, blackVm.data.turn)
    }

    @Test
    fun theServersSelectionIsShownAndClearedOnRequest() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White), ongoing())
        server.emit(SelectionResult("ROOM01", listOf(MoveShared(sq("e2"), sq("e3")), MoveShared(sq("e2"), sq("e4"))), sq("e2")))

        val turn = vm.data.turn as UiTurn.YourTurn
        assertEquals(6 * 8 + 4, turn.selectedIndex, "e2 for white is row 6, col 4")
        assertEquals(setOf(5 * 8 + 4, 4 * 8 + 4), turn.availableMoves.toSet())

        server.emit(ResetSelectionDone("ROOM01"))
        val cleared = vm.data.turn as UiTurn.YourTurn
        assertNull(cleared.selectedIndex)
        assertTrue(cleared.availableMoves.isEmpty())
    }

    @Test
    fun theOpponentsLastMoveIsHighlightedWhenItsMyTurn() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White), ongoing(turn = White, lastMove = MoveShared(sq("e7"), sq("e5"))))
        assertEquals((1 * 8 + 4) to (3 * 8 + 4), (vm.data.turn as UiTurn.YourTurn).lastOpponentMove)
        assertEquals((1 * 8 + 4) to (3 * 8 + 4), vm.data.lastMove)
    }

    @Test
    fun aCheckMarkerOnlyAppearsOnAKing() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        val board = boardWith("e1" to King(White), "e8" to King(Black), "a2" to Pawn(White))
        server.emit(gameStarted(White), ongoing(board, check = sq("e1")))
        assertEquals(listOf(7 * 8 + 4), vm.data.kingCheckIndices)

        server.emit(ongoing(board, check = sq("a2")))
        assertTrue(vm.data.kingCheckIndices.isEmpty(), "a stale index that is not a king is dropped, never a crash")
    }

    // ---- clocks, captures, results ----

    @Test
    fun clocksAreShownPerPlayerInMilliseconds() = runTest {
        val server = FakeGameServer()
        val white = vm(server)
        server.emit(gameStarted(White), ongoing(), TimerUpdate("ROOM01", whiteTime = 90, blackTime = 45))
        assertEquals(90_000, white.data.yourTime)
        assertEquals(45_000, white.data.opponentTime)

        val blackServer = FakeGameServer()
        val black = vm(blackServer)
        blackServer.emit(gameStarted(Black), ongoing(), TimerUpdate("ROOM01", whiteTime = 90, blackTime = 45))
        assertEquals(45_000, black.data.yourTime)
        assertEquals(90_000, black.data.opponentTime)
    }

    @Test
    fun capturedPiecesAndMaterialComeStraightFromTheServer() = runTest {
        val server = FakeGameServer()
        val white = vm(server)
        val cut = listOf(Queen(White), Pawn(Black), Pawn(Black))
        server.emit(gameStarted(White), ongoing(cut = cut, whiteLead = -7))

        assertEquals(3, white.data.board.cutPieces.size, "duplicates are kept")
        assertEquals(2, white.data.capturedByYou.size, "two black pawns taken by white")
        assertEquals(1, white.data.capturedByOpponent.size, "white's queen was taken")
        assertEquals(-7, white.data.materialLead)
    }

    @Test
    fun blacksMaterialLeadIsTheMirrorOfWhites() = runTest {
        val server = FakeGameServer()
        val black = vm(server)
        server.emit(gameStarted(Black), ongoing(cut = listOf(Queen(White)), whiteLead = -9))
        assertEquals(9, black.data.materialLead)
        assertEquals(1, black.data.capturedByYou.size)
    }

    @Test
    fun resultsAreWordedFromMyPointOfView() = runTest {
        val white = FakeGameServer().let { s -> vm(s).also { s.emit(gameStarted(White), completed(GameCompletion.WON, White)) } }
        assertEquals("You won!", white.data.result)
        assertEquals(UiTurn.OpponentTurn, white.data.turn, "no moves once the game is over")

        val loser = FakeGameServer().let { s -> vm(s).also { s.emit(gameStarted(Black), completed(GameCompletion.WON, White)) } }
        assertEquals("You lost", loser.data.result)

        val draw = FakeGameServer().let { s -> vm(s).also { s.emit(gameStarted(White), completed(GameCompletion.TIED, null)) } }
        assertEquals("It's a draw", draw.data.result)
    }

    // ---- what the client sends ----

    @Test
    fun aTapIsForwardedAsAServerCellNotInterpreted() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White), ongoing())
        server.sent.clear()

        vm.onCellClick(6 * 8 + 4) // the cell drawn on row 6, col 4 is e2 for white
        assertEquals(listOf<Any>(CellTap("ROOM01", sq("e2"))), server.sent)
    }

    @Test
    fun blackTapsAreNotMirrored() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(Black), ongoing())
        server.sent.clear()
        vm.onCellClick(6 * 8 + 4)
        assertEquals(listOf<Any>(CellTap("ROOM01", sq("e7"))), server.sent)
    }

    @Test
    fun everyTapGoesToTheServerEvenWhenItLooksPointless() = runTest {
        // The client has no opinion on legality: the server alone decides, so an out-of-turn tap is still sent.
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White), ongoing(turn = Black))
        server.sent.clear()
        vm.onCellClick(0)
        vm.onCellClick(63)
        assertEquals(2, server.sent.size)
    }

    @Test
    fun resigningSendsResign() = runTest {
        val server = FakeGameServer()
        val vm = vm(server)
        server.emit(gameStarted(White), ongoing())
        server.sent.clear()
        vm.resign()
        assertEquals(listOf<Any>(Resign("ROOM01")), server.sent)
    }

    @Test
    fun connectionIsOpenedExactlyOnce() = runTest {
        val server = FakeGameServer()
        vm(server)
        verify(exactly(1)) { server.connection.events() }
    }
}
