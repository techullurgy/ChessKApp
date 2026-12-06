package com.techullurgy.chessk

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.events.client_to_server.*
import com.techullurgy.chessk.common.events.server_to_client.*
import com.techullurgy.chessk.common.models.GameRoomShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.requests.CreateRoomRequest
import com.techullurgy.chessk.common.requests.JoinRoomRequest
import com.techullurgy.chessk.common.requests.RegisterRequest
import com.techullurgy.chessk.common.responses.AuthResponse
import kotlinx.serialization.encodeToString
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.WebSocket
import java.util.concurrent.CompletionStage
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.test.*

/** Plays whole games through real websockets: the client only ever sends [CellTap] and [Resign]. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WebsocketGameplayIntegrationTest {
    @LocalServerPort
    private var port: Int = 0
    private val http = HttpClient.newHttpClient()

    private fun post(path: String, body: String, token: String? = null): HttpResponse<String> = http.send(
        HttpRequest.newBuilder(URI("http://localhost:$port$path")).header("Content-Type", "application/json")
            .apply { token?.let { header("Authorization", "Bearer $it") } }
            .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
        HttpResponse.BodyHandlers.ofString()
    )

    private inner class Player(val name: String) {
        val auth: AuthResponse = baseEventJson.decodeFromString(
            post("/auth/register", baseEventJson.encodeToString(RegisterRequest(name, "secret1"))).body()
        )
        val inbox = LinkedBlockingQueue<ServerToClientBaseEvent>()
        val seen = mutableListOf<ServerToClientBaseEvent>()
        lateinit var socket: WebSocket

        fun connect() {
            socket = http.newWebSocketBuilder().buildAsync(URI("ws://localhost:$port/game?token=${auth.token}"), object : WebSocket.Listener {
                private val buffer = StringBuilder()
                override fun onText(webSocket: WebSocket, data: CharSequence, last: Boolean): CompletionStage<*>? {
                    buffer.append(data)
                    if (last) { inbox.add(baseEventJson.decodeFromString<ServerToClientBaseEvent>(buffer.toString())); buffer.setLength(0) }
                    webSocket.request(1); return null
                }
            }).get(5, TimeUnit.SECONDS)
        }

        fun send(event: ClientToServerBaseEvent) {
            socket.sendText(baseEventJson.encodeToString<ClientToServerBaseEvent>(event), true).get(5, TimeUnit.SECONDS)
        }

        /** Waits for the first not-yet-consumed event matching [predicate]. */
        inline fun <reified T : ServerToClientBaseEvent> await(crossinline predicate: (T) -> Boolean = { true }): T {
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
            while (System.nanoTime() < deadline) {
                val event = inbox.poll(100, TimeUnit.MILLISECONDS) ?: continue
                seen += event
                if (event is T && predicate(event)) return event
            }
            fail("$name never received a ${T::class.simpleName}; saw ${seen.map { it::class.simpleName }}")
        }
    }

    private fun sq(file: Char, rank: Int) = (rank - 1) * 8 + (file - 'a')

    private class Game(val roomId: String, val white: Any, val black: Any)

    /** Creates a room, has both players join and connect, and waits until the game has started. */
    private fun startGame(): Triple<String, Player, Player> {
        val unique = System.nanoTime().toString().takeLast(8)
        val alice = Player("a$unique"); val bob = Player("b$unique")
        val room = baseEventJson.decodeFromString<GameRoomShared>(
            post("/rooms/create", baseEventJson.encodeToString(CreateRoomRequest("r", "d", 10)), alice.auth.token).body()
        )
        post("/rooms/join", baseEventJson.encodeToString(JoinRoomRequest(room.roomId, PieceColorShared.White)), alice.auth.token)
        post("/rooms/join", baseEventJson.encodeToString(JoinRoomRequest(room.roomId, PieceColorShared.White)), bob.auth.token)
        alice.connect(); bob.connect()
        alice.send(EnterRoomHandshake(room.roomId)); bob.send(EnterRoomHandshake(room.roomId))
        alice.await<GameStarted> { it.members.size == 2 }
        bob.await<GameStarted> { it.members.size == 2 }
        return Triple(room.roomId, alice, bob)
    }

    private fun Player.tap(roomId: String, file: Char, rank: Int) = send(CellTap(roomId, sq(file, rank)))

    private fun move(roomId: String, mover: Player, other: Player, from: String, to: String): OngoingGameUpdate {
        mover.tap(roomId, from[0], from[1].digitToInt())
        mover.await<SelectionResult> { it.selectedIndex == sq(from[0], from[1].digitToInt()) }
        mover.tap(roomId, to[0], to[1].digitToInt())
        val moved = mover.await<GameUpdate> { it.lastMove?.to == sq(to[0], to[1].digitToInt()) }
        other.await<GameUpdate> { it.lastMove?.to == sq(to[0], to[1].digitToInt()) }
        return moved as? OngoingGameUpdate ?: error("game ended unexpectedly: $moved")
    }

    @Test
    fun aSelectionIsPrivateAndAMoveIsBroadcast() {
        val (room, alice, bob) = startGame()
        val moved = move(room, alice, bob, "e2", "e4")
        assertEquals(PieceColorShared.Black, moved.currentTurn)
        // Bob never saw Alice's selection highlights.
        assertTrue(bob.seen.none { it is SelectionResult }, "selection results are private: ${bob.seen}")
    }

    @Test
    fun foolsMateOverRealWebsocketsEndsTheGameForBoth() {
        val (room, alice, bob) = startGame()
        move(room, alice, bob, "f2", "f3")
        move(room, bob, alice, "e7", "e5")
        move(room, alice, bob, "g2", "g4")

        bob.tap(room, 'd', 8); bob.await<SelectionResult> { it.selectedIndex == sq('d', 8) }
        bob.tap(room, 'h', 4)

        for (p in listOf(alice, bob)) {
            val over = p.await<GameCompletedUpdate>()
            assertEquals(GameCompletion.WON, over.completion)
            assertEquals(PieceColorShared.Black, over.by)
        }
    }

    @Test
    fun resigningEndsTheGameInFavourOfTheOpponent() {
        val (room, alice, bob) = startGame()
        alice.send(Resign(room))
        for (p in listOf(alice, bob)) {
            assertEquals(PieceColorShared.Black, p.await<GameCompletedUpdate>().by)
        }
    }

    @Test
    fun theOutOfTurnPlayersTapsDoNothing() {
        val (room, alice, bob) = startGame()
        bob.tap(room, 'e', 7)
        // Alice then plays normally; if Bob's tap had selected anything it would have disturbed this.
        val moved = move(room, alice, bob, "d2", "d4")
        assertEquals(PieceColorShared.Black, moved.currentTurn)
        assertTrue(bob.seen.none { it is SelectionResult })
    }

    @Test
    fun garbageOnTheSocketDoesNotKillTheConnection() {
        val (room, alice, bob) = startGame()
        alice.socket.sendText("this is not json", true).get(5, TimeUnit.SECONDS)
        alice.socket.sendText("""{"type":"NOPE"}""", true).get(5, TimeUnit.SECONDS)
        val moved = move(room, alice, bob, "e2", "e4")
        assertEquals(PieceColorShared.Black, moved.currentTurn)
    }

    @Test
    fun reconnectingGetsTheCurrentPosition() {
        val (room, alice, bob) = startGame()
        move(room, alice, bob, "e2", "e4")
        bob.socket.sendClose(1000, "bye").get(5, TimeUnit.SECONDS)

        bob.connect()
        bob.send(EnterRoomHandshake(room))
        val state = bob.await<GameUpdate> { it.lastMove != null }
        assertEquals(PieceColorShared.Black, state.currentTurn)
        assertNotNull(state.board[sq('e', 4)])
    }
}
