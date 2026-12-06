package com.techullurgy.chessk.unittests

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.events.server_to_client.*
import com.techullurgy.chessk.common.models.*
import com.techullurgy.chessk.domain.MessageNotifier
import com.techullurgy.chessk.domain.Player
import com.techullurgy.chessk.domain.Room
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.*
import kotlin.time.Duration.Companion.minutes

/** Records everything the room sends, per client. */
private class RecordingNotifier : MessageNotifier {
    val sent = CopyOnWriteArrayList<Pair<String, ServerToClientBaseEvent>>()
    override fun observe(): Flow<Pair<String, String>> = emptyFlow()
    override suspend fun sendMessage(client: String, message: String): Boolean {
        sent += client to baseEventJson.decodeFromString<ServerToClientBaseEvent>(message)
        return true
    }
    fun to(client: String) = sent.filter { it.first == client }.map { it.second }
    inline fun <reified T : ServerToClientBaseEvent> last(client: String): T? = to(client).filterIsInstance<T>().lastOrNull()
    fun clear() = sent.clear()
}

/**
 * The room is the single owner of game logic: clients only say "I tapped cell N". These tests drive the room
 * exactly the way the websocket handler does and check what each player is sent.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomServerAuthoritativeTest {
    private val scheduler = TestCoroutineScheduler()
    private val notifier = RecordingNotifier()
    private val alice = UserShared("alice", "Alice", "")
    private val bob = UserShared("bob", "Bob", "")
    private var room: Room = newRoom(30)

    private fun newRoom(minutes: Int) = Room(
        id = "ROOM01", name = "t", description = "d", createdBy = alice,
        coroutineDispatcher = StandardTestDispatcher(scheduler), timeControlMinutes = minutes,
    )

    private fun start(minutes: Int = 30) {
        room = newRoom(minutes)
        room.addPlayer(Player(alice, PieceColorShared.White, minutes.minutes).apply { messageNotifier = AtomicReference(notifier) })
        room.addPlayer(Player(bob, PieceColorShared.Black, minutes.minutes).apply { messageNotifier = AtomicReference(notifier) })
        room.playerEntered("alice")
        room.playerEntered("bob")
        scheduler.runCurrent()
    }

    @AfterEach
    fun tearDown() = room.invalidateRoom()

    private fun sq(file: Char, rank: Int) = (rank - 1) * 8 + (file - 'a')
    private fun tap(client: String, file: Char, rank: Int) { room.cellTapped(client, sq(file, rank)); scheduler.runCurrent() }
    private fun play(client: String, from: String, to: String) {
        tap(client, from[0], from[1].digitToInt()); tap(client, to[0], to[1].digitToInt())
    }
    private fun lastUpdate(client: String = "alice") = notifier.last<GameUpdate>(client)

    @Test
    fun bothPlayersAreToldTheGameStartedWithTheirOwnColour() {
        start()
        val a = notifier.last<GameStarted>("alice")!!
        val b = notifier.last<GameStarted>("bob")!!
        assertEquals(PieceColorShared.White, a.assignedColor)
        assertEquals(PieceColorShared.Black, b.assignedColor)
        assertEquals(2, a.members.size)
        assertIs<OngoingGameUpdate>(lastUpdate("alice"))
    }

    @Test
    fun aFirstPlayerAloneGetsAWaitingStateNotAGame() {
        room.addPlayer(Player(alice, PieceColorShared.White).apply { messageNotifier = AtomicReference(notifier) })
        room.playerEntered("alice")
        scheduler.runCurrent()
        assertEquals(1, notifier.last<GameStarted>("alice")!!.members.size)
        assertEquals(false, (lastUpdate("alice") as OngoingGameUpdate).gameStarted)
    }

    @Test
    fun tappingYourPieceSelectsItAndOnlyYouAreTold() {
        start(); notifier.clear()
        tap("alice", 'e', 2)

        val selection = notifier.last<SelectionResult>("alice")!!
        assertEquals(sq('e', 2), selection.selectedIndex)
        assertEquals(setOf(sq('e', 3), sq('e', 4)), selection.availableMoves!!.map { it.to }.toSet())
        assertNull(notifier.last<SelectionResult>("bob"))
    }

    @Test
    fun tappingAHighlightedCellPlaysTheMoveAndPassesTheTurn() {
        start()
        tap("alice", 'e', 2); notifier.clear()
        tap("alice", 'e', 4)

        for (client in listOf("alice", "bob")) {
            val update = assertIs<OngoingGameUpdate>(lastUpdate(client))
            assertEquals(PieceColorShared.Black, update.currentTurn)
            assertEquals(MoveShared(sq('e', 2), sq('e', 4)), update.lastMove)
            assertEquals(Pawn(PieceColorShared.White), update.board[sq('e', 4)])
            assertNull(update.board[sq('e', 2)])
        }
        // The mover's selection is cleared; the opponent is not bothered with it.
        assertNotNull(notifier.last<ResetSelectionDone>("alice"))
        assertNull(notifier.last<ResetSelectionDone>("bob"))
    }

    @Test
    fun tapsFromThePlayerWhoseTurnItIsNotAreIgnored() {
        start(); notifier.clear()
        tap("bob", 'e', 7)
        assertTrue(notifier.sent.isEmpty(), "black cannot act on white's turn: ${notifier.sent}")
    }

    @Test
    fun tapsFromStrangersAreIgnored() {
        start(); notifier.clear()
        tap("mallory", 'e', 2)
        assertTrue(notifier.sent.isEmpty())
    }

    @Test
    fun tappingAnotherOwnPieceMovesTheSelection() {
        start()
        tap("alice", 'e', 2); tap("alice", 'g', 1)
        val selection = notifier.last<SelectionResult>("alice")!!
        assertEquals(sq('g', 1), selection.selectedIndex)
        assertEquals(setOf(sq('f', 3), sq('h', 3)), selection.availableMoves!!.map { it.to }.toSet())
    }

    @Test
    fun tappingTheSelectedPieceAgainOrAnUnrelatedCellClearsTheSelection() {
        start()
        tap("alice", 'e', 2); notifier.clear()
        tap("alice", 'e', 2)
        assertNotNull(notifier.last<ResetSelectionDone>("alice"))

        tap("alice", 'e', 2); notifier.clear()
        tap("alice", 'a', 6) // empty, not a legal target
        assertNotNull(notifier.last<ResetSelectionDone>("alice"))
        assertNull(notifier.last<GameUpdate>("alice"), "clearing a selection does not touch the board")
    }

    @Test
    fun tappingAnEmptyCellWithNothingSelectedDoesNothing() {
        start(); notifier.clear()
        tap("alice", 'a', 5)
        assertTrue(notifier.sent.isEmpty())
    }

    @Test
    fun foolsMateIsDeclaredByTheServerToBothPlayers() {
        start()
        play("alice", "f2", "f3"); play("bob", "e7", "e5")
        play("alice", "g2", "g4"); play("bob", "d8", "h4")

        for (client in listOf("alice", "bob")) {
            val over = assertIs<GameCompletedUpdate>(lastUpdate(client))
            assertEquals(GameCompletion.WON, over.completion)
            assertEquals(PieceColorShared.Black, over.by)
            assertEquals(sq('e', 1), over.kingInCheckIndex)
        }
        // Nothing more is accepted once the game is over.
        notifier.clear(); tap("alice", 'a', 2); tap("alice", 'a', 3)
        assertTrue(notifier.to("alice").none { it is GameUpdate })
    }

    @Test
    fun capturedPiecesKeepDuplicatesAndTheServerComputesMaterial() {
        start()
        play("alice", "e2", "e4"); play("bob", "d7", "d5")
        play("alice", "e4", "d5"); play("bob", "c7", "c6")
        play("alice", "d5", "c6") // white has now taken two black pawns

        val update = lastUpdate()!!
        assertEquals(listOf(Pawn(PieceColorShared.Black), Pawn(PieceColorShared.Black)), update.cutPieces)
        assertEquals(2, update.whiteMaterialLead)
    }

    @Test
    fun capturedPiecesAreSortedMostValuableFirstAndLeadCanBeNegative() {
        start()
        // 1.e4 d5 2.exd5 Qxd5 3.Nc3 Qxg2?  (black wins a pawn back, then more)
        play("alice", "e2", "e4"); play("bob", "d7", "d5")
        play("alice", "e4", "d5"); play("bob", "d8", "d5")   // black queen takes pawn: white lost a pawn
        play("alice", "b1", "c3"); play("bob", "d5", "g2")   // black queen takes a second pawn
        play("alice", "h2", "h3"); play("bob", "g2", "h1")   // black queen takes the rook h1

        val update = lastUpdate()!!
        assertEquals(
            // most valuable first; equal values keep capture order
            listOf(Rook(PieceColorShared.White), Pawn(PieceColorShared.Black), Pawn(PieceColorShared.White), Pawn(PieceColorShared.White)),
            update.cutPieces
        )
        assertEquals(1 - (5 + 1 + 1), update.whiteMaterialLead)
    }

    @Test
    fun resigningEndsTheGameForBothPlayers() {
        start()
        room.resign("bob"); scheduler.runCurrent()
        for (client in listOf("alice", "bob")) {
            val over = assertIs<GameCompletedUpdate>(lastUpdate(client))
            assertEquals(PieceColorShared.White, over.by)
        }
    }

    @Test
    fun theClockUsesTheRoomsTimeControlAndOnlyTheMovingSideLosesTime() {
        start(minutes = 3)
        scheduler.advanceTimeBy(5_000); scheduler.runCurrent()
        val timer = notifier.last<TimerUpdate>("alice")!!
        assertEquals(3 * 60, timer.blackTime, "black is idle")
        assertTrue(timer.whiteTime in 3 * 60 - 6..3 * 60 - 4, "white is on the clock: ${timer.whiteTime}")
    }

    @Test
    fun runningOutOfTimeLosesTheGame() {
        start(minutes = 1)
        scheduler.advanceTimeBy(61_000); scheduler.runCurrent()
        val over = assertIs<GameCompletedUpdate>(lastUpdate("bob"))
        assertEquals(PieceColorShared.Black, over.by)
    }

    @Test
    fun aMoveHandsTheClockToTheOtherPlayer() {
        start(minutes = 3)
        play("alice", "e2", "e4")
        val afterMove = notifier.last<TimerUpdate>("bob")!!
        scheduler.advanceTimeBy(4_000); scheduler.runCurrent()
        val later = notifier.last<TimerUpdate>("bob")!!
        assertEquals(afterMove.whiteTime, later.whiteTime, "white's clock stopped when it moved")
        assertTrue(later.blackTime < afterMove.blackTime, "black's clock is now running")
    }
}
