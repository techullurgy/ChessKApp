package com.techullurgy.chessk.unittests

import com.techullurgy.chessk.common.events.client_to_server.CellSelection
import com.techullurgy.chessk.common.events.client_to_server.PieceMove
import com.techullurgy.chessk.common.events.server_to_client.GameUpdate
import com.techullurgy.chessk.common.events.server_to_client.OngoingGameUpdate
import com.techullurgy.chessk.common.events.server_to_client.SelectionResult
import com.techullurgy.chessk.common.events.server_to_client.TimerUpdate
import com.techullurgy.chessk.common.models.MoveShared
import com.techullurgy.chessk.common.models.Pawn
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.domain.*
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.invocation
import de.infix.testBalloon.framework.core.testSuite
import io.mockk.*
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import org.junit.jupiter.api.Assertions.assertTrue
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.assertFalse
import kotlin.time.Duration.Companion.seconds

val RoomTest by testSuite {

    testSuite("Test, Can Start Game inside the room?") {
        testFixture { RoomTestCommonFixture() } asContextForEach {
            test("If no Players are joined into the room. Then, canStart = false") {
                assertFalse(room.canStart)
            }
            test("If one Player is joined into the room. Then, canStart = false") {
                room.addPlayer(player = player1)
                assertFalse(room.canStart)
            }
            test("If two Player are joined into the room. Then, canStart = true") {
                room.addPlayer(player = player1)
                room.addPlayer(player = player2)
                assertTrue(room.canStart)
            }
        }
    }

    testSuite("Start the game", testConfig = TestConfig.invocation(TestConfig.Invocation.Concurrent)) {
        testFixture {
            RoomTestCommonFixture()
                .also {
                    with(it) {
                        room.addPlayer(player = player1)
                        room.addPlayer(player = player2)

                        room.startGame()
                    }
                }
        } asContextForEach {
            test("Initial Events") {
                scheduler.runCurrent()

                coVerify(exactly = 1) { player1.sendEvent(match { it is TimerUpdate }) }
                coVerify(exactly = 1) { player2.sendEvent(match { it is TimerUpdate }) }

                coVerify(exactly = 2) { player1.sendEvent(match { it is GameUpdate }) }
                coVerify(exactly = 2) { player2.sendEvent(match { it is GameUpdate }) }
            }

            test("After 5.seconds events") {
                scheduler.advanceTimeBy(5.seconds)

                coVerify(exactly = 5) { player1.sendEvent(match { it is TimerUpdate }) }
                coVerify(exactly = 5) { player2.sendEvent(match { it is TimerUpdate }) }

                coVerify(exactly = 2) { player1.sendEvent(match { it is GameUpdate }) } // gameStarted = false
                coVerify(exactly = 2) { player2.sendEvent(match { it is GameUpdate }) } // gameStarted = true
            }

            test("Make a first selection, after 10.seconds") {
                scheduler.advanceTimeBy(10.seconds)

                room.cellSelectedForMove(
                    // Pawn
                    CellSelection(
                        roomId = room.id,
                        color = player1.colorAssigned,
                        selectedIndex = 1 rowAndColumn 3
                    )
                )

                scheduler.runCurrent()

                coVerify(exactly = 1) {
                    player1.sendEvent(
                        match<SelectionResult> {
                            it.roomId == room.id
                                    && it.selectedIndex == (1 rowAndColumn 3)
                                    && it.availableMoves!!.size == 2
                                    && it.availableMoves!![0].let { it.to.row == 2 && it.to.column == 3 }
                                    && it.availableMoves!![1].let { it.to.row == 3 && it.to.column == 3 }
                        }
                    )
                }

                coVerify(exactly = 0) {
                    player2.sendEvent(any<SelectionResult>())
                }
            }

            test("Make 2 selections, in 10.seconds interval") {
                scheduler.advanceTimeBy(10.seconds)

                room.cellSelectedForMove(
                    // Pawn
                    CellSelection(
                        roomId = room.id,
                        color = player1.colorAssigned,
                        selectedIndex = 1 rowAndColumn 3
                    )
                )

                scheduler.advanceTimeBy(10.seconds)

                room.cellSelectedForMove(
                    // Pawn
                    CellSelection(
                        roomId = room.id,
                        color = player1.colorAssigned,
                        selectedIndex = 1 rowAndColumn 4
                    )
                )

                scheduler.runCurrent()

                coVerify(exactly = 1) {
                    player1.sendEvent(
                        match<SelectionResult> {
                            it.roomId == room.id
                                    && it.selectedIndex == (1 rowAndColumn 4)
                                    && it.availableMoves!!.size == 2
                                    && it.availableMoves!![0].let { it.to.row == 2 && it.to.column == 4 }
                                    && it.availableMoves!![1].let { it.to.row == 3 && it.to.column == 4 }
                        }
                    )
                }

                coVerify(exactly = 0) {
                    player2.sendEvent(any<SelectionResult>())
                }
            }
        }
    }

    testSuite("Game Flow", testConfig = TestConfig.invocation(TestConfig.Invocation.Sequential)) {
        testFixture {
            RoomTestCommonFixture()
                .also {
                    with(it) {
                        room.addPlayer(player = player1)
                        room.addPlayer(player = player2)

                        room.startGame()
                    }
                }
        } asContextForAll {

            test("Player 1 waits for 10.seconds") {
                scheduler.advanceTimeBy(10.seconds)

                val inactiveTime = 1800L
                val activeTimeStart = 1799L

                verifyPlayerTimes(
                    active = player1,
                    inactive = player2,
                    activeTimeStart = activeTimeStart,
                    inactiveTime = inactiveTime,
                    count = 10
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 1 makes the selection of Pawn (1,3)") {

                cellSelectedForMove(
                    color = player1.colorAssigned,
                    selectedIndex = 1 to 3
                )

                verifySelectionResults(
                    active = player1,
                    inactive = player2,
                    expectedSelection = SelectionResult(
                        roomId = room.id,
                        availableMoves = listOf(
                            MoveShared(1 rowAndColumn 3, 2 rowAndColumn 3),
                            MoveShared(1 rowAndColumn 3, 3 rowAndColumn 3),
                        ),
                        selectedIndex = 1 rowAndColumn 3,
                    )
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 1 Makes a Pawn Move from (1,3) to (3,3)") {
                movePiece(
                    color = player1.colorAssigned,
                    from = 1 to 3,
                    to = 3 to 3
                )

                val expectedColor = player1.colorAssigned

                verifyOngoingGameUpdate(player1, player2) {
                    it.board[3 rowAndColumn 3] is Pawn
                            && (it.board[3 rowAndColumn 3] as Pawn).color == expectedColor
                            && it.board[1 rowAndColumn 3] == null
                }

                clearMocks(player1, player2, answers = false)
            }

            test("Timer is moved to Player 2") {
                scheduler.advanceTimeBy(10.seconds)

                val inactiveTime = 1789L
                val activeTimeStart = 1798L

                verifyPlayerTimes(
                    active = player2,
                    inactive = player1,
                    activeTimeStart = activeTimeStart,
                    inactiveTime = inactiveTime,
                    count = 9
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 2 waits for 10.seconds") {
                scheduler.advanceTimeBy(10.seconds)

                val inactiveTime = 1789L
                val activeTimeStart = 1789L

                verifyPlayerTimes(
                    active = player2,
                    inactive = player1,
                    activeTimeStart = activeTimeStart,
                    inactiveTime = inactiveTime,
                    count = 10
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 2 makes the selection of Pawn (6,2)") {
                cellSelectedForMove(
                    color = player2.colorAssigned,
                    selectedIndex = 6 to 2
                )

                verifySelectionResults(
                    active = player2,
                    inactive = player1,
                    expectedSelection = SelectionResult(
                        roomId = room.id,
                        availableMoves = listOf(
                            MoveShared(6 rowAndColumn 2, 5 rowAndColumn 2),
                            MoveShared(6 rowAndColumn 2, 4 rowAndColumn 2),
                        ),
                        selectedIndex = 6 rowAndColumn 2,
                    )
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 2 Makes a Pawn Move from (6,2) to (5,2)") {
                movePiece(
                    color = player2.colorAssigned,
                    from = 6 to 2,
                    to = 5 to 2
                )

                val expectedColor = player2.colorAssigned

                verifyOngoingGameUpdate(player2, player1) {
                    it.board[5 rowAndColumn 2] is Pawn
                            && (it.board[5 rowAndColumn 2] as Pawn).color == expectedColor
                            && it.board[6 rowAndColumn 2] == null
                }

                clearMocks(player1, player2, answers = false)
            }

            test("Timer is moved to Player 1") {
                scheduler.advanceTimeBy(10.seconds)

                val inactiveTime = 1779L
                val activeTimeStart = 1787L

                verifyPlayerTimes(
                    active = player1,
                    inactive = player2,
                    activeTimeStart = activeTimeStart,
                    inactiveTime = inactiveTime,
                    count = 9
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 1 waits for 10.seconds") {
                scheduler.advanceTimeBy(10.seconds)

                val blackTime = 1779L
                val whiteTimeStart = 1778L

                verifyPlayerTimes(
                    active = player1,
                    inactive = player2,
                    activeTimeStart = whiteTimeStart,
                    inactiveTime = blackTime,
                    count = 10
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 1 makes the selection of Pawn (1,6)") {
                cellSelectedForMove(
                    color = player1.colorAssigned,
                    selectedIndex = 1 to 6
                )

                verifySelectionResults(
                    active = player1,
                    inactive = player2,
                    expectedSelection = SelectionResult(
                        roomId = room.id,
                        availableMoves = listOf(
                            MoveShared(1 rowAndColumn 6, 2 rowAndColumn 6),
                            MoveShared(1 rowAndColumn 6, 3 rowAndColumn 6),
                        ),
                        selectedIndex = 1 rowAndColumn 6,
                    )
                )

                clearMocks(player1, player2, answers = false)
            }

            test("Player 1 Makes a Pawn Move from (1,6) to (3,6)") {
                movePiece(
                    color = player1.colorAssigned,
                    from = 1 to 6,
                    to = 3 to 6
                )

                val expectedColor = player1.colorAssigned

                verifyOngoingGameUpdate(player1, player2) {
                    it.board[3 rowAndColumn 6] is Pawn
                            && (it.board[3 rowAndColumn 6] as Pawn).color == expectedColor
                            && it.board[1 rowAndColumn 6] == null
                }

                clearMocks(player1, player2, answers = false)
            }
        }
    }
}

private fun verifyPlayerTimes(
    active: Player,
    inactive: Player,
    activeTimeStart: Long,
    inactiveTime: Long,
    count: Int
) {
    val activeColor = active.colorAssigned
    val inactiveColor = inactive.colorAssigned

    coVerify(exactly = count) {
        active.sendEvent(
            match<TimerUpdate> {
                when(inactiveColor) {
                    PieceColorShared.White -> it.whiteTime == inactiveTime
                    PieceColorShared.Black -> it.blackTime == inactiveTime
                }
            }
        )

        inactive.sendEvent(
            match<TimerUpdate> {
                when(inactiveColor) {
                    PieceColorShared.White -> it.whiteTime == inactiveTime
                    PieceColorShared.Black -> it.blackTime == inactiveTime
                }
            }
        )
    }

    verifyTime(active, activeTimeStart to (activeTimeStart - count + 1)) {
        when(activeColor) {
            PieceColorShared.White -> it.whiteTime
            PieceColorShared.Black -> it.blackTime
        }
    }
    verifyTime(inactive, activeTimeStart to (activeTimeStart - count + 1)) {
        when(activeColor) {
            PieceColorShared.White -> it.whiteTime
            PieceColorShared.Black -> it.blackTime
        }
    }
}

private fun verifyTime(player: Player, time: Pair<Long, Long>, timeProvider: (TimerUpdate) -> Long) {
    coVerify(ordering = Ordering.ORDERED) {
        val (start, end) = time
        for (expectedTime in start downTo end) {
            player.sendEvent(match<TimerUpdate> { timeProvider(it) == expectedTime })
        }
    }
}

private fun verifySelectionResults(
    active: Player,
    inactive: Player,
    expectedSelection: SelectionResult,
) {
    coVerify(exactly = 1) {
        active.sendEvent(
            match<SelectionResult> { it == expectedSelection }
        )
    }
    coVerify(inverse = true) {
        inactive.sendEvent(
            match { it is SelectionResult }
        )
    }
}

private fun verifyOngoingGameUpdate(
    active: Player,
    inactive: Player,
    verify: (OngoingGameUpdate) -> Boolean
) {
    coVerify(exactly = 1) {
        active.sendEvent(
            match<OngoingGameUpdate> { verify(it) }
        )
    }

    coVerify(exactly = 1) {
        inactive.sendEvent(
            match<OngoingGameUpdate> { verify(it) }
        )
    }
}

private class RoomTestCommonFixture(
    val scheduler: TestCoroutineScheduler = TestCoroutineScheduler(),
    private val createdBy: UserShared = UserShared("u123", displayName = "u1", ""),
    private val otherUser: UserShared = UserShared("u456", displayName = "u2", ""),
    val room: Room = Room(
        id = "123",
        name = "test",
        "Description",
        createdBy = createdBy,
        coroutineDispatcher = StandardTestDispatcher(scheduler),
    ),
    private val notifier: MessageNotifier = mockk<MessageNotifier> {
        coEvery { sendMessage(any(), any()) } returns true
    },
    val player1: Player = spyk(Player(createdBy, PieceColorShared.White).apply { messageNotifier = AtomicReference(notifier) }),
    val player2: Player = spyk(Player(otherUser, PieceColorShared.Black).apply { messageNotifier = AtomicReference(notifier) })
): AutoCloseable {

    fun cellSelectedForMove(
        color: PieceColorShared,
        selectedIndex: Pair<Int, Int>,
    ) {
        room.cellSelectedForMove(
            CellSelection(
                roomId = room.id,
                color = color,
                selectedIndex = selectedIndex.first rowAndColumn selectedIndex.second
            )
        )

        scheduler.runCurrent()
    }

    fun movePiece(
        color: PieceColorShared,
        from: Pair<Int, Int>,
        to: Pair<Int, Int>
    ) {
        room.movePiece(
            PieceMove(
                roomId = room.id,
                color = color,
                from = from.first rowAndColumn from.second,
                to = to.first rowAndColumn to.second
            )
        )

        scheduler.runCurrent()
    }

    override fun close() {
        //room.invalidateRoom()
        scheduler.cancel()
    }
}