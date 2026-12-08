package com.techullurgy.chessk.common

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.events.client_to_server.*
import com.techullurgy.chessk.common.events.server_to_client.*
import com.techullurgy.chessk.common.models.*
import com.techullurgy.chessk.common.requests.*
import com.techullurgy.chessk.common.responses.AuthResponse
import kotlinx.serialization.encodeToString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProtocolTest {
    private val white = PieceColorShared.White
    private val black = PieceColorShared.Black
    private val alice = UserShared("u1", "Alice", "memo_1")

    private inline fun <reified T> roundTrip(value: T): T =
        baseEventJson.decodeFromString<T>(baseEventJson.encodeToString(value))

    @Test
    fun everyClientEventSurvivesAWireRoundTrip() {
        val events: List<ClientToServerBaseEvent> = listOf(
            EnterRoomHandshake("ABC234"),
            CellTap("ABC234", 12),
            CellSelection("ABC234", white, 12),
            PieceMove("ABC234", white, 12, 28),
            ResetSelection("ABC234"),
            Resign("ABC234"),
            Disconnected("ABC234"),
        )
        events.forEach { assertEquals(it, roundTrip<ClientToServerBaseEvent>(it), "$it") }
    }

    @Test
    fun everyServerEventSurvivesAWireRoundTrip() {
        val board = List(64) { if (it == 4) King(white) else if (it == 60) King(black) else null }
        val events: List<ServerToClientBaseEvent> = listOf(
            GameStarted("R", listOf(MemberShared(alice, white)), white),
            OngoingGameUpdate("R", board, white, MoveShared(12, 28), listOf(Pawn(black), Pawn(black)), null, 2, true),
            GameCompletedUpdate("R", board, black, null, emptyList(), 4, 0, GameCompletion.WON, white),
            GameCompletedUpdate("R", board, black, null, emptyList(), null, 0, GameCompletion.TIED, null),
            SelectionResult("R", listOf(MoveShared(12, 20), MoveShared(12, 28)), 12),
            SelectionResult("R", null, 12),
            ResetSelectionDone("R"),
            TimerUpdate("R", 179, 180),
        )
        events.forEach { assertEquals(it, roundTrip<ServerToClientBaseEvent>(it), "$it") }
    }

    @Test
    fun capturedPiecesKeepDuplicatesOnTheWire() {
        val update = OngoingGameUpdate("R", List(64) { null }, white, null, listOf(Pawn(black), Pawn(black), Pawn(black)), null, 3, true)
        assertEquals(3, roundTrip<ServerToClientBaseEvent>(update).let { (it as GameUpdate).cutPieces.size })
    }

    @Test
    fun theWireFormatIsStable() {
        assertEquals("""{"type":"TYPE_CELL_TAP","roomId":"R","index":12}""", baseEventJson.encodeToString<ClientToServerBaseEvent>(CellTap("R", 12)))
        assertEquals("""{"type":"TYPE_RESIGN","roomId":"R"}""", baseEventJson.encodeToString<ClientToServerBaseEvent>(Resign("R")))
        assertTrue(baseEventJson.encodeToString<ServerToClientBaseEvent>(TimerUpdate("R", 1, 2)).contains("TYPE_TIMER_UPDATE"))
    }

    @Test
    fun unknownOrMalformedMessagesAreRejected() {
        assertFailsWith<IllegalArgumentException> { baseEventJson.decodeFromString<ClientToServerBaseEvent>("not json") }
        assertFailsWith<IllegalArgumentException> { baseEventJson.decodeFromString<ClientToServerBaseEvent>("""{"type":"NOPE"}""") }
    }

    @Test
    fun everyPieceRoundTripsThroughItsEncoding() {
        for (color in listOf(white, black)) {
            for (piece in listOf(King(color), Queen(color), Rook(color), Bishop(color), Knight(color), Pawn(color))) {
                assertEquals(piece, PieceShared.decodeFromString(piece.toString()), "$piece")
            }
        }
    }

    @Test
    fun invalidPieceEncodingsDecodeToNull() {
        listOf("", "W", "WK", "W:", "X:K", "W:Z", "W-K", "W:KK").forEach {
            assertNull(PieceShared.decodeFromString(it), "'$it'")
        }
    }

    @Test
    fun requestsAndResponsesRoundTrip() {
        assertEquals(CreateRoomRequest("n", "d", 5), roundTrip(CreateRoomRequest("n", "d", 5)))
        assertEquals(JoinRoomRequest("R", black), roundTrip(JoinRoomRequest("R", black)))
        assertEquals(RegisterRequest("alice", "secret1", "memo_2"), roundTrip(RegisterRequest("alice", "secret1", "memo_2")))
        assertEquals(AuthResponse("tok", alice), roundTrip(AuthResponse("tok", alice)))
    }

    @Test
    fun createRoomDefaultsToTenMinutes() {
        assertEquals(10, baseEventJson.decodeFromString<CreateRoomRequest>("""{"name":"n","description":"d"}""").timeControlMinutes)
    }
}
