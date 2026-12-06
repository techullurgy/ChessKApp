package com.techullurgy.chesskapp.support

import com.techullurgy.chessk.common.events.client_to_server.ClientToServerBaseEvent
import com.techullurgy.chessk.common.events.server_to_client.*
import com.techullurgy.chessk.common.models.*
import com.techullurgy.chesskapp.core.data.remote.GameConnection
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

val White = PieceColorShared.White
val Black = PieceColorShared.Black
val alice = UserShared("alice-id", "Alice", "")
val bob = UserShared("bob-id", "Bob", "")

/** Server cell index from algebraic notation, e.g. `sq("e2") == 12`. Index 0 is a1 (white's back rank). */
fun sq(cell: String): Int = (cell[1].digitToInt() - 1) * 8 + (cell[0] - 'a')

/** The standard starting position as the server sends it. */
fun startingBoard(): List<PieceShared?> = List(64) { i ->
    val row = i / 8
    val col = i % 8
    fun back(color: PieceColorShared): PieceShared = when (col) {
        0, 7 -> Rook(color)
        1, 6 -> Knight(color)
        2, 5 -> Bishop(color)
        3 -> Queen(color)
        else -> King(color)
    }
    when (row) {
        0 -> back(White)
        1 -> Pawn(White)
        6 -> Pawn(Black)
        7 -> back(Black)
        else -> null
    }
}

fun boardWith(vararg pieces: Pair<String, PieceShared>): List<PieceShared?> =
    MutableList<PieceShared?>(64) { null }.also { b -> pieces.forEach { (cell, piece) -> b[sq(cell)] = piece } }

fun members() = listOf(MemberShared(alice, White), MemberShared(bob, Black))

fun gameStarted(me: PieceColorShared, users: List<MemberShared> = members(), roomId: String = "ROOM01") =
    GameStarted(roomId, users, me)

fun ongoing(
    board: List<PieceShared?> = startingBoard(),
    turn: PieceColorShared = White,
    lastMove: MoveShared? = null,
    cut: List<PieceShared> = emptyList(),
    check: Int? = null,
    whiteLead: Int = 0,
    roomId: String = "ROOM01",
) = OngoingGameUpdate(roomId, board, turn, lastMove, cut, check, whiteLead, gameStarted = true)

fun completed(
    completion: GameCompletion,
    by: PieceColorShared?,
    board: List<PieceShared?> = startingBoard(),
    check: Int? = null,
    roomId: String = "ROOM01",
) = GameCompletedUpdate(roomId, board, White, null, emptyList(), check, 0, completion, by)

/**
 * A scripted stand-in for the game server's websocket. Push what the server would send through [emit]; read what the
 * client sent from [sent]. The [connection] is a Mokkery mock of the external [GameConnection] surface.
 */
class FakeGameServer {
    private val flow = MutableSharedFlow<ServerToClientBaseEvent>(extraBufferCapacity = 256)
    val events: SharedFlow<ServerToClientBaseEvent> = flow.asSharedFlow()
    val sent = mutableListOf<ClientToServerBaseEvent>()

    val connection: GameConnection = mock<GameConnection> {
        every { events() } returns events
        everySuspend { send(any()) } calls { call ->
            sent += call.args[0] as ClientToServerBaseEvent
            true
        }
    }

    suspend fun emit(vararg events: ServerToClientBaseEvent) = events.forEach { flow.emit(it) }
}
