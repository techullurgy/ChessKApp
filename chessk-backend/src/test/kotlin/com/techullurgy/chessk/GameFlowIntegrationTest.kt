package com.techullurgy.chessk

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.events.client_to_server.ClientToServerBaseEvent
import com.techullurgy.chessk.common.events.client_to_server.EnterRoomHandshake
import com.techullurgy.chessk.common.events.server_to_client.GameStarted
import com.techullurgy.chessk.common.events.server_to_client.ServerToClientBaseEvent
import com.techullurgy.chessk.common.models.GameRoomShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.requests.CreateRoomRequest
import com.techullurgy.chessk.common.requests.JoinRoomRequest
import com.techullurgy.chessk.common.requests.LoginRequest
import com.techullurgy.chessk.common.requests.RegisterRequest
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chessk.common.responses.JoinRoomResponse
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
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GameFlowIntegrationTest {
    @LocalServerPort
    private var port: Int = 0

    private val http = HttpClient.newHttpClient()

    private fun post(path: String, body: String, token: String? = null): HttpResponse<String> =
        http.send(
            HttpRequest.newBuilder(URI("http://localhost:$port$path"))
                .header("Content-Type", "application/json")
                .apply { token?.let { header("Authorization", "Bearer $it") } }
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build(),
            HttpResponse.BodyHandlers.ofString()
        )

    private fun register(name: String) =
        baseEventJson.decodeFromString<AuthResponse>(
            post("/auth/register", baseEventJson.encodeToString(RegisterRequest(name, "secret1"))).also { assertEquals(200, it.statusCode()) }.body()
        )

    @Test
    fun authIsRequiredAndValidated() {
        assertEquals(401, post("/rooms/create", baseEventJson.encodeToString(CreateRoomRequest("r", "d"))).statusCode())
        register("dupuser")
        assertEquals(409, post("/auth/register", baseEventJson.encodeToString(RegisterRequest("DupUser", "secret1"))).statusCode())
        assertEquals(400, post("/auth/register", baseEventJson.encodeToString(RegisterRequest("x", "secret1"))).statusCode())
        assertEquals(401, post("/auth/login", baseEventJson.encodeToString(LoginRequest("dupuser", "wrong!!"))).statusCode())
        assertEquals(200, post("/auth/login", baseEventJson.encodeToString(LoginRequest("dupuser", "secret1"))).statusCode())
    }

    @Test
    fun twoPlayersCreateJoinAndGameStarts() {
        val alice = register("alice_w")
        val bob = register("bob_b")

        val room = baseEventJson.decodeFromString<GameRoomShared>(
            post("/rooms/create", baseEventJson.encodeToString(CreateRoomRequest("room", "desc", 5)), alice.token).body()
        )
        assertEquals(6, room.roomId.length)

        val aliceJoin = baseEventJson.decodeFromString<JoinRoomResponse>(
            post("/rooms/join", baseEventJson.encodeToString(JoinRoomRequest(room.roomId, PieceColorShared.White)), alice.token).body()
        )
        val bobJoin = baseEventJson.decodeFromString<JoinRoomResponse>(
            post("/rooms/join", baseEventJson.encodeToString(JoinRoomRequest(room.roomId.lowercase(), PieceColorShared.White)), bob.token).body()
        )
        assertEquals(PieceColorShared.White, aliceJoin.assignedColor)
        assertEquals(PieceColorShared.Black, bobJoin.assignedColor)
        assertEquals(404, post("/rooms/join", baseEventJson.encodeToString(JoinRoomRequest("NOPE12", PieceColorShared.White)), alice.token).statusCode())

        val aliceMessages = connect(alice.token)
        val bobMessages = connect(bob.token)
        val handshake = baseEventJson.encodeToString<ClientToServerBaseEvent>(EnterRoomHandshake(room.roomId))
        aliceMessages.socket.sendText(handshake, true).get(5, TimeUnit.SECONDS)
        bobMessages.socket.sendText(handshake, true).get(5, TimeUnit.SECONDS)

        for ((messages, color) in listOf(aliceMessages to PieceColorShared.White, bobMessages to PieceColorShared.Black)) {
            val started = generateSequence { messages.queue.poll(5, TimeUnit.SECONDS) }
                .take(20)
                .map { baseEventJson.decodeFromString<ServerToClientBaseEvent>(it) }
                .filterIsInstance<GameStarted>()
                .firstOrNull()
            assertNotNull(started, "no GameStarted for $color")
            assertEquals(color, started.assignedColor)
            assertTrue(started.members.size == 2)
        }
    }

    private class Connection(val socket: WebSocket, val queue: LinkedBlockingQueue<String>)

    private fun connect(token: String): Connection {
        val queue = LinkedBlockingQueue<String>()
        val socket = http.newWebSocketBuilder()
            .buildAsync(URI("ws://localhost:$port/game?token=$token"), object : WebSocket.Listener {
                private val buffer = StringBuilder()
                override fun onText(webSocket: WebSocket, data: CharSequence, last: Boolean): CompletionStage<*>? {
                    buffer.append(data)
                    if (last) { queue.add(buffer.toString()); buffer.setLength(0) }
                    webSocket.request(1)
                    return null
                }
            }).get(5, TimeUnit.SECONDS)
        return Connection(socket, queue)
    }
}
