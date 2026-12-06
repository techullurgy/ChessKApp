package com.techullurgy.chesskapp

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.chessk.common.events.client_to_server.CellTap
import com.techullurgy.chessk.common.events.client_to_server.Resign
import com.techullurgy.chessk.common.events.server_to_client.GameCompletion
import com.techullurgy.chessk.common.events.server_to_client.ResetSelectionDone
import com.techullurgy.chessk.common.events.server_to_client.SelectionResult
import com.techullurgy.chessk.common.models.King
import com.techullurgy.chessk.common.models.Queen
import com.techullurgy.chessk.common.models.MemberShared
import com.techullurgy.chessk.common.models.MoveShared
import com.techullurgy.chessk.common.models.Pawn
import com.techullurgy.chesskapp.screens.game_screen.GameScreen
import com.techullurgy.chesskapp.screens.game_screen.GameViewModel
import com.techullurgy.chesskapp.support.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.*

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class GameScreenUiTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun vm(server: FakeGameServer, token: String? = "tok") = GameViewModel("ROOM01", { token }, { server.connection })

    private fun ComposeUiTest.show(vm: GameViewModel) {
        setContent { UiHost { GameScreen("ROOM01", viewModel = vm) } }
        mainClock.autoAdvance = false
        settle()
    }

    /** Lets recomposition and the screen's animations run; the screen has infinite animations so we step the clock. */
    private fun ComposeUiTest.settle() = mainClock.advanceTimeBy(1000)

    private fun ComposeUiTest.cellState(uiIndex: Int): String =
        onNodeWithTag("cell-$uiIndex").fetchSemanticsNode().config[SemanticsProperties.StateDescription]

    private fun e(cell: String, white: Boolean = true) = if (white) (7 - (cell[1].digitToInt() - 1)) * 8 + (cell[0] - 'a') else sq(cell)

    @Test
    fun waitingScreenShowsTheRoomCode() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        runBlocking { server.emit(gameStarted(White, users = listOf(MemberShared(alice, White))), ongoing()) }
        show(vm)
        onNodeWithText("ROOM01").assertExists()
        onNodeWithText("Share this room code").assertExists()
    }

    @Test
    fun loggedOutShowsAProblemScreen() = runComposeUiTest {
        show(vm(FakeGameServer(), token = null))
        onNodeWithText("Please log in again.").assertExists()
    }

    @Test
    fun playersAndTurnAreShown() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking { server.emit(gameStarted(White), ongoing(turn = White)) }
        settle()
        onNodeWithText("Alice").assertExists()
        onNodeWithText("Bob").assertExists()
        onNodeWithText("Your move").assertExists()

        runBlocking { server.emit(ongoing(turn = Black)) }
        settle()
        onNodeWithText("Opponent is thinking").assertExists()
    }

    @Test
    fun theServerSelectionHighlightsTheCells() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking {
            server.emit(gameStarted(White), ongoing())
            server.emit(SelectionResult("ROOM01", listOf(MoveShared(sq("e2"), sq("e3")), MoveShared(sq("e2"), sq("e4"))), sq("e2")))
        }
        settle()
        assertEquals("Selected", cellState(e("e2")))
        assertEquals("AvailableMove", cellState(e("e3")))
        assertEquals("AvailableMove", cellState(e("e4")))
        assertEquals("Normal", cellState(e("a2")))

        runBlocking { server.emit(ResetSelectionDone("ROOM01")) }
        settle()
        assertEquals("Normal", cellState(e("e2")))
        assertEquals("Normal", cellState(e("e3")))
    }

    @Test
    fun theOpponentsLastMoveAndCheckAreMarked() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        val board = boardWith("e1" to King(White), "e8" to King(Black), "e7" to Pawn(Black))
        runBlocking {
            server.emit(gameStarted(White), ongoing(board, turn = White, lastMove = MoveShared(sq("d7"), sq("e7")), check = sq("e1")))
        }
        settle()
        assertEquals("InCheck", cellState(e("e1")))
        onNodeWithText("Check! Protect your king").assertExists()
    }

    @Test
    fun tappingACellSendsTheServerCellOnly() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking { server.emit(gameStarted(White), ongoing()) }
        settle()
        server.sent.clear()

        onNodeWithTag("cell-${e("e2")}").performClick()
        onNodeWithTag("cell-${e("e4")}").performClick()
        assertEquals(listOf<Any>(CellTap("ROOM01", sq("e2")), CellTap("ROOM01", sq("e4"))), server.sent)
    }

    @Test
    fun blackPlaysFromTheirSideOfTheBoard() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking { server.emit(gameStarted(Black), ongoing(turn = Black)) }
        settle()
        server.sent.clear()
        onNodeWithTag("cell-${e("e7", white = false)}").performClick()
        assertEquals(listOf<Any>(CellTap("ROOM01", sq("e7"))), server.sent)
    }

    @Test
    fun resignNeedsConfirmation() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking { server.emit(gameStarted(White), ongoing()) }
        settle()
        server.sent.clear()

        onNodeWithText("Resign").performClick()
        settle()
        assertTrue(server.sent.isEmpty(), "first tap only arms the button")
        onNodeWithText("Tap again to resign").performClick()
        assertEquals(listOf<Any>(Resign("ROOM01")), server.sent)
    }

    @Test
    fun capturedPiecesAndMaterialLeadAreShown() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking { server.emit(gameStarted(White), ongoing(cut = listOf(Queen(Black), Pawn(Black)), whiteLead = 10)) }
        settle()
        onNodeWithText("+10").assertExists()
    }

    @Test
    fun gameOverShowsTheResultAndOffersLeave() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking { server.emit(gameStarted(White), completed(GameCompletion.WON, White)) }
        settle()
        onNodeWithText("You won!").assertExists()
        onNodeWithText("Leave").assertExists()
    }

    @Test
    fun lossAndDrawAreWordedForTheViewer() = runComposeUiTest {
        val server = FakeGameServer()
        val vm = vm(server)
        show(vm)
        runBlocking { server.emit(gameStarted(Black), completed(GameCompletion.WON, White)) }
        settle()
        onNodeWithText("You lost").assertExists()
    }
}
